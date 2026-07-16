package com.medicycle.recognition.entity;

public enum MedicineForm {
    PILL, POWDER, LIQUID, OINTMENT, UNKNOWN;

    public String toApiValue() {
        return name().toLowerCase();
    }

    public static MedicineForm fromApiValue(String value) {
        try {
            return MedicineForm.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}
