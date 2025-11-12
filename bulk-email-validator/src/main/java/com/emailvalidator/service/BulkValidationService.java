package com.emailvalidator.service;

import com.emailvalidator.model.BulkValidationResponse;
import com.emailvalidator.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.*;

@Service
public class BulkValidationService {

    private final EmailValidationService emailValidationService;
    private final Map<String, BulkValidationResponse> jobs = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newFixedThreadPool(5);

    public BulkValidationService(EmailValidationService emailValidationService) {
        this.emailValidationService = emailValidationService;
    }

    public String processBulkValidation(List<String> emails) {
        String jobId = UUID.randomUUID().toString();

        BulkValidationResponse response = new BulkValidationResponse();
        response.setJobId(jobId);
        response.setStatus("PROCESSING");
        response.setTotalEmails(emails.size());
        response.setProcessedEmails(0);
        response.setResults(new HashMap<>());
        response.setInvalidEmails(new ArrayList<>());

        jobs.put(jobId, response);

        // Process in background
        executor.submit(() -> processEmails(jobId, emails));

        return jobId;
    }

    private void processEmails(String jobId, List<String> emails) {
        BulkValidationResponse response = jobs.get(jobId);
        if (response == null) return;
        Map<String, ValidationResult> results = new HashMap<>();
        List<ValidationResult> invalidEmails = new ArrayList<>();

        for (String email : emails) {
            ValidationResult result = emailValidationService.validateEmail(email);
            results.put(email, result);

            if (!result.isValid()) {
                invalidEmails.add(result);
            }

            response.setProcessedEmails(response.getProcessedEmails() + 1);

            // Small delay to prevent overwhelming the system
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        response.setResults(results);
        response.setInvalidEmails(invalidEmails);
        response.setStatus("COMPLETED");
    }

    public BulkValidationResponse getJobStatus(String jobId) {
        return jobs.get(jobId);
    }

    public void cleanupOldJobs() {
        // Remove jobs older than 24 hours
        // Implementation for later
    }
}
