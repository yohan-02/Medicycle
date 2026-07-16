package com.medicycle.recognition.vision;

public class VisionApiResult {
    private final String detectedForm;
    private final double confidence;

    public VisionApiResult(String detectedForm, double confidence) {
        this.detectedForm = detectedForm;
        this.confidence = confidence;
    }

    public String getDetectedForm() { return detectedForm; }
    public double getConfidence() { return confidence; }
}
