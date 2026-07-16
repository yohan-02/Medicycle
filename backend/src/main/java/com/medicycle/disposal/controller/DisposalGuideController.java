package com.medicycle.disposal.controller;

import com.medicycle.common.ApiResponse;
import com.medicycle.disposal.dto.DisposalGuideResponse;
import com.medicycle.disposal.service.DisposalGuideService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/disposal-guide")
public class DisposalGuideController {

    private final DisposalGuideService service;

    public DisposalGuideController(DisposalGuideService service) {
        this.service = service;
    }

    @GetMapping
    public ApiResponse<DisposalGuideResponse> getGuide(@RequestParam String form) {
        return ApiResponse.success(service.getGuide(form));
    }
}
