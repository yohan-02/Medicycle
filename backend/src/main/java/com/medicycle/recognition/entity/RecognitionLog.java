package com.medicycle.recognition.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "recognition_logs")
public class RecognitionLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private Long logId;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MedicineForm form;

    @Column
    private Double confidence;

    @Column(nullable = false)
    private boolean matched;

    @Column(name = "medication_id")
    private Long medicationId;

    @Column(name = "medication_name", length = 200)
    private String medicationName;

    @Column(name = "photo_path", length = 500)
    private String photoPath;

    @Column(name = "manual_type", length = 20)
    private String manualType;

    @Enumerated(EnumType.STRING)
    @Column(name = "manual_form", length = 20)
    private MedicineForm manualForm;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected RecognitionLog() {}

    private RecognitionLog(Builder builder) {
        this.deviceId = builder.deviceId;
        this.form = builder.form;
        this.confidence = builder.confidence;
        this.matched = builder.matched;
        this.medicationId = builder.medicationId;
        this.medicationName = builder.medicationName;
        this.photoPath = builder.photoPath;
    }

    @PrePersist
    public void prePersist() { this.createdAt = LocalDateTime.now(); }

    public void updateManual(String manualType, MedicineForm manualForm) {
        this.manualType = manualType;
        this.manualForm = manualForm;
        this.form = manualForm;
    }

    public Long getLogId() { return logId; }
    public String getDeviceId() { return deviceId; }
    public MedicineForm getForm() { return form; }
    public Double getConfidence() { return confidence; }
    public boolean isMatched() { return matched; }
    public Long getMedicationId() { return medicationId; }
    public String getMedicationName() { return medicationName; }
    public String getPhotoPath() { return photoPath; }
    public String getManualType() { return manualType; }
    public MedicineForm getManualForm() { return manualForm; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private String deviceId;
        private MedicineForm form = MedicineForm.UNKNOWN;
        private Double confidence;
        private boolean matched = false;
        private Long medicationId;
        private String medicationName;
        private String photoPath;

        public Builder deviceId(String deviceId) { this.deviceId = deviceId; return this; }
        public Builder form(MedicineForm form) { this.form = form; return this; }
        public Builder confidence(Double confidence) { this.confidence = confidence; return this; }
        public Builder matched(boolean matched) { this.matched = matched; return this; }
        public Builder medicationId(Long medicationId) { this.medicationId = medicationId; return this; }
        public Builder medicationName(String medicationName) { this.medicationName = medicationName; return this; }
        public Builder photoPath(String photoPath) { this.photoPath = photoPath; return this; }
        public RecognitionLog build() { return new RecognitionLog(this); }
    }
}
