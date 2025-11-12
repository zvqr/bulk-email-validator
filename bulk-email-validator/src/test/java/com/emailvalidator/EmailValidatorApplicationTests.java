package com.emailvalidator;

import com.emailvalidator.model.ValidationResult;
import com.emailvalidator.service.EmailValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestConfig.class) // Use our test configuration
class EmailValidatorApplicationTests {

    @Autowired
    private EmailValidationService emailValidationService;

    @Test
    void contextLoads() {
        // Basic context loading test
        assertNotNull(emailValidationService);
    }

    @Test
    void testValidEmail() {
        ValidationResult result = emailValidationService.validateEmail("test@google.com");
        assertTrue(result.isValid());
        assertEquals("Valid email", result.getReason());
        assertEquals(ValidationResult.QualityScore.HIGH, result.getQuality());
    }

    @Test
    void testFreeEmail() {
        ValidationResult result = emailValidationService.validateEmail("test@gmail.com");
        assertTrue(result.isValid());
        assertEquals("Free email provider", result.getReason());
        assertEquals(ValidationResult.QualityScore.MEDIUM, result.getQuality());
    }

    @Test
    void testInvalidSyntax() {
        ValidationResult result = emailValidationService.validateEmail("invalid-email");
        assertFalse(result.isValid());
        assertEquals("Invalid email syntax", result.getReason());
        assertEquals(ValidationResult.QualityScore.INVALID, result.getQuality());
    }

    @Test
    void testDisposableEmail() {
        ValidationResult result = emailValidationService.validateEmail("test@mailinator.com");
        assertFalse(result.isValid());
        assertEquals("Disposable email domain", result.getReason());
        assertEquals(ValidationResult.QualityScore.LOW, result.getQuality());
    }
}