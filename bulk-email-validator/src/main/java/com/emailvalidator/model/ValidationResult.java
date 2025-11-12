package com.emailvalidator.model;

public class ValidationResult {
    private String email;
    private boolean valid;
    private String reason;
    private QualityScore quality; // HIGH, MEDIUM, LOW

    public enum QualityScore {
        HIGH, MEDIUM, LOW, INVALID
    }

    public ValidationResult() {
    }

    // constructors
    public ValidationResult(String email, boolean valid, String reason, QualityScore quality) {
        this.email = email;
        this.valid = valid;
        this.reason = reason;
        this.quality = quality;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public QualityScore getQuality() {
        return quality;
    }

    public void setQuality(QualityScore quality) {
        this.quality = quality;
    }
}
