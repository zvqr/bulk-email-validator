package com.emailvalidator;

import com.emailvalidator.model.ValidationResult;
import com.emailvalidator.service.EmailValidationService;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@Configuration
public class TestConfig {

    @Bean
    @Primary
    public EmailValidationService testEmailValidationService() {
        EmailValidationService mockService = Mockito.mock(EmailValidationService.class);

        // Mock responses for different test cases
        when(mockService.validateEmail("test@google.com"))
                .thenReturn(new ValidationResult("test@google.com", true, "Valid email", ValidationResult.QualityScore.HIGH));

        when(mockService.validateEmail("test@gmail.com"))
                .thenReturn(new ValidationResult("test@gmail.com", true, "Free email provider", ValidationResult.QualityScore.MEDIUM));

        when(mockService.validateEmail("invalid-email"))
                .thenReturn(new ValidationResult("invalid-email", false, "Invalid email syntax", ValidationResult.QualityScore.INVALID));

        when(mockService.validateEmail("test@mailinator.com"))
                .thenReturn(new ValidationResult("test@mailinator.com", false, "Disposable email domain", ValidationResult.QualityScore.LOW));

        return mockService;
    }
}