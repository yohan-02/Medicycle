package com.medicycle.certification.controller;

import com.medicycle.certification.dto.CertificationResponse;
import com.medicycle.certification.service.CertificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CertificationController.class)
class CertificationControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    CertificationService certificationService;

    @Test
    void 폐기_인증_제출_성공() throws Exception {
        CertificationResponse mockResponse = new CertificationResponse(1L, 10L, 5L, "device-001", "대기");
        when(certificationService.submit(anyLong(), anyLong(), anyString(), any())).thenReturn(mockResponse);

        MockMultipartFile photo = new MockMultipartFile(
                "photo", "proof.jpg", MediaType.IMAGE_JPEG_VALUE, "fake-image".getBytes());

        mockMvc.perform(multipart("/api/certifications")
                        .file(photo)
                        .param("pointId", "10")
                        .param("logId", "5")
                        .param("deviceId", "device-001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.certificationId").value(1))
                .andExpect(jsonPath("$.data.status").value("대기"));
    }
}
