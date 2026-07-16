package com.medicycle.recognition.dto;

import com.medicycle.recognition.entity.RecognitionLog;

public class RecognitionResponse {
    private final Long logId;
    private final String form;
    private final double confidence;
    private final boolean matched;
    private final Long medicationId;
    private final String medicationName;

    public RecognitionResponse(Long logId, String form, double confidence, boolean matched,
                               Long medicationId, String medicationName) {
        this.logId = logId;
        this.form = form;
        this.confidence = confidence;
        this.matched = matched;
        this.medicationId = medicationId;
        this.medicationName = medicationName;
    }

    public static RecognitionResponse from(RecognitionLog log) {
        return new RecognitionResponse(
                log.getLogId(),
                log.getForm().toApiValue(),
                log.getConfidence(),
                log.isMatched(),
                log.getMedicationId(),
                log.getMedicationName()
        );
    }

    public Long getLogId() { return logId; }
    public String getForm() { return form; }
    public double getConfidence() { return confidence; }
    public boolean isMatched() { return matched; }
    public Long getMedicationId() { return medicationId; }
    public String getMedicationName() { return medicationName; }
}
