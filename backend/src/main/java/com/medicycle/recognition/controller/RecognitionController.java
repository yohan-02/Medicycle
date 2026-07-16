package com.medicycle.recognition.controller;

import com.medicycle.common.ApiResponse;
import com.medicycle.recognition.dto.RecognitionResponse;
import com.medicycle.recognition.dto.UpdateFormRequest;
import com.medicycle.recognition.service.RecognitionService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/recognition")
public class RecognitionController {

    private final RecognitionService service;

    public RecognitionController(RecognitionService service) {
        this.service = service;
    }

    @PostMapping
    public ApiResponse<RecognitionResponse> recognize(
            @RequestParam MultipartFile image,
            @RequestParam String deviceId) {
        return ApiResponse.success(service.recognize(image, deviceId));
    }

    @PatchMapping("/{logId}")
    public ApiResponse<RecognitionResponse> updateForm(
            @PathVariable Long logId,
            @RequestBody UpdateFormRequest request) {
        return ApiResponse.success(service.updateForm(logId, request));
    }
}
