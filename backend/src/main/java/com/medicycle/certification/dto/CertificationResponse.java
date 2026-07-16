package com.medicycle.certification.dto;

import com.medicycle.certification.entity.Certification;

public class CertificationResponse {
    private final Long certificationId;
    private final String status;

    public CertificationResponse(Long certificationId, String status) {
        this.certificationId = certificationId;
        this.status = status;
    }

    public static CertificationResponse from(Certification cert) {
        return new CertificationResponse(
                cert.getCertificationId(),
                cert.getStatus()
        );
    }

    public Long getCertificationId() { return certificationId; }
    public String getStatus() { return status; }
}
