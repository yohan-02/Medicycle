package com.medicycle.disposal.service;

import com.medicycle.common.ErrorCode;
import com.medicycle.disposal.dto.DisposalGuideResponse;
import com.medicycle.disposal.repository.DisposalGuideRepository;
import com.medicycle.exception.CustomException;
import com.medicycle.recognition.entity.MedicineForm;
import org.springframework.stereotype.Service;

@Service
public class DisposalGuideService {

    private final DisposalGuideRepository repository;

    public DisposalGuideService(DisposalGuideRepository repository) {
        this.repository = repository;
    }

    public DisposalGuideResponse getGuide(String form) {
        MedicineForm medicineForm = MedicineForm.fromApiValue(form);
        return repository.findByForm(medicineForm)
                .map(DisposalGuideResponse::from)
                .orElseThrow(() -> new CustomException(ErrorCode.GUIDE_NOT_FOUND));
    }
}
