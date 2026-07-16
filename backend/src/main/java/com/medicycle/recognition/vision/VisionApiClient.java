package com.medicycle.recognition.vision;

import org.springframework.web.multipart.MultipartFile;

public interface VisionApiClient {
    VisionApiResult analyze(MultipartFile image);
}
