package com.medicycle.certification.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "certifications")
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "certification_id")
    private Long certificationId;

    @Column(name = "point_id", nullable = false)
    private Long pointId;

    @Column(name = "log_id")
    private Long logId;

    @Column(name = "device_id", nullable = false, length = 100)
    private String deviceId;

    @Column(name = "photo_path", nullable = false, length = 500)
    private String photoPath;

    @Column(nullable = false, length = 20)
    private String status = "대기";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    protected Certification() {
    }

    private Certification(Builder builder) {
        this.pointId = builder.pointId;
        this.logId = builder.logId;
        this.deviceId = builder.deviceId;
        this.photoPath = builder.photoPath;
        this.status = "대기";
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public Long getCertificationId() { return certificationId; }
    public Long getPointId() { return pointId; }
    public Long getLogId() { return logId; }
    public String getDeviceId() { return deviceId; }
    public String getPhotoPath() { return photoPath; }
    public String getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long pointId;
        private Long logId;
        private String deviceId;
        private String photoPath;

        public Builder pointId(Long pointId) { this.pointId = pointId; return this; }
        public Builder logId(Long logId) { this.logId = logId; return this; }
        public Builder deviceId(String deviceId) { this.deviceId = deviceId; return this; }
        public Builder photoPath(String photoPath) { this.photoPath = photoPath; return this; }
        public Certification build() { return new Certification(this); }
    }
}

