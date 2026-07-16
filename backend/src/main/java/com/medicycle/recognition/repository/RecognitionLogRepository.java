package com.medicycle.recognition.repository;

import com.medicycle.recognition.entity.RecognitionLog;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecognitionLogRepository extends JpaRepository<RecognitionLog, Long> {}
