package com.emailvalidator.model;

import java.util.List;

public class ValidationRequest {
    private String email;
    private List<String> emails; // For bulk requests
    private boolean quickCheck = true;

    public ValidationRequest() {}

    public ValidationRequest(String email) {
        this.email = email;
    }

    public ValidationRequest(List<String> emails) {
        this.emails = emails;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<String> getEmails() {
        return emails;
    }

    public void setEmails(List<String> emails) {
        this.emails = emails;
    }

    public boolean isQuickCheck() {
        return quickCheck;
    }

    public void setQuickCheck(boolean quickCheck) {
        this.quickCheck = quickCheck;
    }
}
