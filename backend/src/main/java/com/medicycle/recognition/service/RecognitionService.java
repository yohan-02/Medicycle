package com.medicycle.recognition.service;

import com.medicycle.common.ErrorCode;
import com.medicycle.exception.CustomException;
import com.medicycle.recognition.dto.RecognitionResponse;
import com.medicycle.recognition.dto.UpdateFormRequest;
import com.medicycle.recognition.entity.MedicineForm;
import com.medicycle.recognition.entity.RecognitionLog;
import com.medicycle.recognition.repository.RecognitionLogRepository;
import com.medicycle.recognition.vision.VisionApiClient;
import com.medicycle.recognition.vision.VisionApiResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class RecognitionService {

    private final VisionApiClient visionApiClient;
    private final ImageStorageService imageStorageService;
    private final RecognitionLogRepository repository;

    public RecognitionService(VisionApiClient visionApiClient,
                              ImageStorageService imageStorageService,
                              RecognitionLogRepository repository) {
        this.visionApiClient = visionApiClient;
        this.imageStorageService = imageStorageService;
        this.repository = repository;
    }

    @Transactional
    public RecognitionResponse recognize(MultipartFile image, String deviceId) {
        VisionApiResult result = visionApiClient.analyze(image);
        String photoPath = imageStorageService.store(image);

        RecognitionLog log = RecognitionLog.builder()
                .deviceId(deviceId)
                .form(MedicineForm.fromApiValue(result.getDetectedForm()))
                .confidence(result.getConfidence())
                .matched(false)
                .photoPath(photoPath)
                .build();

        return RecognitionResponse.from(repository.save(log));
    }

    @Transactional
    public RecognitionResponse updateForm(Long logId, UpdateFormRequest request) {
        RecognitionLog log = repository.findById(logId)
                .orElseThrow(() -> new CustomException(ErrorCode.LOG_NOT_FOUND));
        MedicineForm form = MedicineForm.fromApiValue(request.getManualForm());
        log.updateManual(request.getManualType(), form);
        return RecognitionResponse.from(log);
    }
}
