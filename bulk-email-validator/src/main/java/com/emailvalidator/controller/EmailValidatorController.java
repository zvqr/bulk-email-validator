package com.emailvalidator.controller;

import com.emailvalidator.model.BulkValidationResponse;
import com.emailvalidator.model.ValidationRequest;
import com.emailvalidator.model.ValidationResult;
import com.emailvalidator.service.BulkValidationService;
import com.emailvalidator.service.EmailValidationService;
import com.emailvalidator.service.RateLimitService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class EmailValidatorController {

    private final EmailValidationService emailValidationService;
    private final BulkValidationService bulkValidationService;
    private final RateLimitService rateLimitService;

    public EmailValidatorController(EmailValidationService emailValidationService,
                                    BulkValidationService bulkValidationService,
                                    RateLimitService rateLimitService) {
        this.emailValidationService = emailValidationService;
        this.bulkValidationService = bulkValidationService;
        this.rateLimitService = rateLimitService;
    }

    @PostMapping("/validate")
    public ResponseEntity<?> validateEmail(
            @RequestHeader("X-API-Key") String apiKey,
            @RequestBody ValidationRequest request) {

        // Rate limiting
        if (!rateLimitService.canMakeRequest(apiKey, 1)) {
            return ResponseEntity.status(429)
                    .body(Map.of("error", "Rate limit exceeded",
                                 "remaining", rateLimitService.getRemainingRequests(apiKey)));
        }

        if (request.getEmail() != null) {
            ValidationResult result = emailValidationService.validateEmail(request.getEmail());
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Email is required"));
        }
    }

    @PostMapping("/bulk/validate")
    public ResponseEntity<?> bulkValidate(
            @RequestHeader("X-API-Key") String apiKey,
            @RequestBody ValidationRequest request) {

        List<String> emails = request.getEmails();
        if (emails == null || emails.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Emails list is required"));
        }

        // Rate limiting for bulk - cost = number of emails
        int cost = Math.max(1, emails.size() / 10); // Bulk discount
        if (!rateLimitService.canMakeRequest(apiKey, cost)) {
            return ResponseEntity.status(429)
                    .body(Map.of("error", "Rate limit exceeded",
                                 "remaining", rateLimitService.getRemainingRequests(apiKey)));
        }

        String jobId = bulkValidationService.processBulkValidation(emails);
        return ResponseEntity.accepted().body(Map.of(
                "jobId", jobId,
                "status", "PROCESSING",
                "message", "Bulk validation started"
        ));
    }

    @GetMapping("/bulk/status/{jobId}")
    public ResponseEntity<BulkValidationResponse> getBulkStatus(
            @RequestHeader("X-API-Key") String apiKey,
            @PathVariable String jobId) {

        BulkValidationResponse response = bulkValidationService.getJobStatus(jobId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }

    @GetMapping("/usage")
    public ResponseEntity<?> getUsage(@RequestHeader("X-API-Key") String apiKey) {
        return ResponseEntity.ok(Map.of(
                "remaining", rateLimitService.getRemainingRequests(apiKey),
                "apiKey", apiKey
        ));
    }
}
