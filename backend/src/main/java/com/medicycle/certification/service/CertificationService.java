package com.medicycle.certification.service;

import com.medicycle.certification.dto.CertificationResponse;
import com.medicycle.certification.entity.Certification;
import com.medicycle.certification.repository.CertificationRepository;
import com.medicycle.collectionpoint.repository.CollectionPointRepository;
import com.medicycle.common.ErrorCode;
import com.medicycle.exception.CustomException;
import com.medicycle.recognition.repository.RecognitionLogRepository;
import com.medicycle.recognition.service.ImageStorageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CertificationService {

    private final CertificationRepository repository;
    private final CollectionPointRepository collectionPointRepository;
    private final RecognitionLogRepository recognitionLogRepository;
    private final ImageStorageService imageStorageService;

    public CertificationService(
            CertificationRepository repository,
            CollectionPointRepository collectionPointRepository,
            RecognitionLogRepository recognitionLogRepository,
            ImageStorageService imageStorageService
    ) {
        this.repository = repository;
        this.collectionPointRepository = collectionPointRepository;
        this.recognitionLogRepository = recognitionLogRepository;
        this.imageStorageService = imageStorageService;
    }

    @Transactional
    public CertificationResponse submit(Long pointId, Long logId, String deviceId, MultipartFile photo) {
        if (!collectionPointRepository.existsById(pointId)) {
            throw new CustomException(ErrorCode.COLLECTION_POINT_NOT_FOUND);
        }
        if (logId != null && !recognitionLogRepository.existsById(logId)) {
            throw new CustomException(ErrorCode.LOG_NOT_FOUND);
        }

        String photoPath = imageStorageService.store(photo);
        Certification cert = Certification.builder()
                .pointId(pointId)
                .logId(logId)
                .deviceId(deviceId)
                .photoPath(photoPath)
                .build();
        return CertificationResponse.from(repository.save(cert));
    }
}

