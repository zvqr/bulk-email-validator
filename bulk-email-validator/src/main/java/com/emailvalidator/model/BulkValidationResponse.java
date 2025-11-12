package com.emailvalidator.model;

import java.util.List;
import java.util.Map;

public class BulkValidationResponse {
    private String jobId;
    private String status; // PROCESSING, COMPLETED, FAILED
    private int totalEmails;
    private int processedEmails;
    private Map<String, ValidationResult> results;
    private List<ValidationResult> invalidEmails;

    public BulkValidationResponse() {
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalEmails() {
        return totalEmails;
    }

    public void setTotalEmails(int totalEmails) {
        this.totalEmails = totalEmails;
    }

    public int getProcessedEmails() {
        return processedEmails;
    }

    public void setProcessedEmails(int processedEmails) {
        this.processedEmails = processedEmails;
    }

    public Map<String, ValidationResult> getResults() {
        return results;
    }

    public void setResults(Map<String, ValidationResult> results) {
        this.results = results;
    }

    public List<ValidationResult> getInvalidEmails() {
        return invalidEmails;
    }

    public void setInvalidEmails(List<ValidationResult> invalidEmails) {
        this.invalidEmails = invalidEmails;
    }
}
