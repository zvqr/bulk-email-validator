package com.emailvalidator.service;

import com.emailvalidator.model.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class EmailValidationService {

    private final Set<String> disposableDomains;
    private final Set<String> freeEmailDomains;

    public EmailValidationService() {
        this.disposableDomains = loadDisposableDomains();
        this.freeEmailDomains = loadFreeEmailDomains();
    }

    public ValidationResult validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return new ValidationResult(email, false, "Email is empty", ValidationResult.QualityScore.INVALID);
        }

        email = email.toLowerCase().trim();

        // 1. Syntax Validation
        if (!isValidSyntax(email)) {
            return new ValidationResult(email, false, "Invalid email syntax", ValidationResult.QualityScore.INVALID);
        }

        String domain = extractDomain(email);

        // 2. Disposable Email Check
        if (isDisposableEmail(domain)) {
            return new ValidationResult(email, false, "Disposable email domain", ValidationResult.QualityScore.LOW);
        }

        // 3. Free Email Check (not invalid, but lower quality)
        if (isFreeEmail(domain)) {
            return new ValidationResult(email, true, "Free email provider", ValidationResult.QualityScore.MEDIUM);
        }

        // 4. Domain MX Record Check (async for bulk, sync for single)
        if (!hasValidMXRecords(domain)) {
            return new ValidationResult(email, false, "Domain has no mail server", ValidationResult.QualityScore.INVALID);
        }

        return new ValidationResult(email, true, "Valid email", ValidationResult.QualityScore.HIGH);
    }

    private boolean isValidSyntax(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(regex);
    }

    private String extractDomain(String email) {
        return email.substring(email.indexOf('@') + 1);
    }

    private boolean isDisposableEmail(String domain) {
        return disposableDomains.contains(domain);
    }

    private boolean isFreeEmail(String domain) {
        return freeEmailDomains.contains(domain);
    }

    private boolean hasValidMXRecords(String domain) {
        try {
            javax.naming.directory.DirContext ctx = new javax.naming.directory.InitialDirContext();
            javax.naming.directory.Attributes attributes = ctx.getAttributes("dns:/" + domain, new String[]{"MX"});
            return attributes.get("MX") != null;
        } catch (Exception e) {
            return false;
        }
    }

    private Set<String> loadDisposableDomains() {
        Set<String> domains = ConcurrentHashMap.newKeySet();
        // Load from classpath resource
        try (var stream = getClass().getResourceAsStream("/disposable_domains.txt")) {
            if (stream != null) {
                new java.util.Scanner(stream).useDelimiter("\\n").forEachRemaining(line -> {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                        domains.add(trimmed.toLowerCase());
                    }
                });
            }
        } catch (Exception e) {
            // Fallback to common disposable domains
            domains.addAll(Set.of("tempmail.com", "throwaway.com", "guerrillamail.com", "mailinator.com"));
        }
        return domains;
    }

    private Set<String> loadFreeEmailDomains() {
        Set<String> set = ConcurrentHashMap.newKeySet();
        set.addAll(Set.of(
                "gmail.com", "googlemail.com", "yahoo.com", "ymail.com",
                "hotmail.com", "outlook.com", "live.com", "msn.com",
                "aol.com", "protonmail.com", "protonmail.ch", "icloud.com",
                "me.com", "mac.com", "zoho.com", "yandex.com", "mail.com",
                "gmx.com", "gmx.net", "gmx.de", "web.de", "t-online.de",
                "qq.com", "163.com", "126.com", "sina.com", "naver.com",
                "daum.net", "hanmail.net", "seznam.cz", "libero.it"
        ));
        return set;
    }
}
