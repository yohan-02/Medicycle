package com.medicycle.certification.controller;

import com.medicycle.certification.dto.CertificationResponse;
import com.medicycle.certification.service.CertificationService;
import com.medicycle.common.ApiResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/certifications")
public class CertificationController {

    private final CertificationService service;

    public CertificationController(CertificationService service) {
        this.service = service;
    }

    @PostMapping
    public ApiResponse<CertificationResponse> submit(
            @RequestParam Long pointId,
            @RequestParam(required = false) Long logId,
            @RequestParam String deviceId,
            @RequestParam MultipartFile photo
    ) {
        Long normalizedLogId = logId != null && logId > 0 ? logId : null;
        return ApiResponse.success(service.submit(pointId, normalizedLogId, deviceId, photo));
    }
}

