package com.medicycle.disposal.controller;

import com.medicycle.disposal.service.DisposalGuideService;
import com.medicycle.disposal.dto.DisposalGuideResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(DisposalGuideController.class)
class DisposalGuideControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockBean
    DisposalGuideService disposalGuideService;

    @Test
    void 폐기_가이드_조회_성공() throws Exception {
        DisposalGuideResponse mockResponse = new DisposalGuideResponse(
                "일반약", "pill",
                List.of("포장에서 알약만 분리한다.", "가까운 수거함에 배출한다."),
                List.of("변기에 버리지 마세요.")
        );
        when(disposalGuideService.getGuide(anyString())).thenReturn(mockResponse);

        mockMvc.perform(get("/api/disposal-guide").param("form", "pill"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.form").value("pill"));
    }
}
