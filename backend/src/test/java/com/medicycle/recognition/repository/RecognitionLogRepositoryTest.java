package com.medicycle.recognition.repository;

import com.medicycle.recognition.entity.MedicineForm;
import com.medicycle.recognition.entity.RecognitionLog;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class RecognitionLogRepositoryTest {

    @Autowired
    RecognitionLogRepository repository;

    @Test
    void 인식_로그_저장_및_조회() {
        RecognitionLog log = RecognitionLog.builder()
                .deviceId("device-001")
                .form(MedicineForm.PILL)
                .confidence(0.87)
                .matched(false)
                .build();

        RecognitionLog saved = repository.save(log);

        assertThat(saved.getLogId()).isNotNull();
        assertThat(repository.findById(saved.getLogId())).isPresent();
    }
}
