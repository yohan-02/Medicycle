package com.medicycle.disposal.repository;

import com.medicycle.disposal.entity.DisposalGuide;
import com.medicycle.recognition.entity.MedicineForm;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DisposalGuideRepository extends JpaRepository<DisposalGuide, Long> {
    Optional<DisposalGuide> findByForm(MedicineForm form);
}
