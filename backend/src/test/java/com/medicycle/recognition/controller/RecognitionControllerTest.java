package com.medicycle.recognition.controller;

import com.medicycle.recognition.dto.RecognitionResponse;
import com.medicycle.recognition.service.RecognitionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(RecognitionController.class)
class RecognitionControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    RecognitionService recognitionService;

    @Test
    void 이미지_인식_요청_성공() throws Exception {
        RecognitionResponse mockResponse = new RecognitionResponse(1L, "pill", 0.95, false, null, null);
        when(recognitionService.recognize(any(), anyString())).thenReturn(mockResponse);

        MockMultipartFile file = new MockMultipartFile(
                "image", "test.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image".getBytes());

        mockMvc.perform(multipart("/api/recognition")
                        .file(file)
                        .param("deviceId", "device-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.form").value("pill"))
                .andExpect(jsonPath("$.data.logId").value(1));
    }

    @Test
    void 약품_형태_수정_성공() throws Exception {
        RecognitionResponse mockResponse = new RecognitionResponse(1L, "liquid", 0.95, false, null, null);
        when(recognitionService.updateForm(any(), any())).thenReturn(mockResponse);

        mockMvc.perform(patch("/api/recognition/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"manualType\":\"일반약\",\"manualForm\":\"liquid\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.form").value("liquid"));
    }
}
