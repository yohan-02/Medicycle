package com.medicycle.recognition.vision;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@Profile("test")
public class StubVisionApiClient implements VisionApiClient {

    @Override
    public VisionApiResult analyze(MultipartFile image) {
        return new VisionApiResult("pill", 0.95);
    }
}
