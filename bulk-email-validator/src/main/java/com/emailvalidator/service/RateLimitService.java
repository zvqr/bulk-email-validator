package com.emailvalidator.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class RateLimitService {

    private final Map<String, AtomicInteger> dailyCounts = new ConcurrentHashMap<>();
    private final Map<String, String> apiKeyTiers = new ConcurrentHashMap<>();

    // Free tier: 1000 requests per day
    private static final int FREE_TIER_LIMIT = 1000;
    private static final int PRO_TIER_LIMIT = 50000;
    private static final int BUSINESS_TIER_LIMIT = 250000;

    public RateLimitService() {
        // Initialize with some demo API keys
        apiKeyTiers.put("free_demo_key", "FREE");
        apiKeyTiers.put("pro_demo_key", "PRO");
        apiKeyTiers.put("business_demo_key", "BUSINESS");
    }

    public boolean canMakeRequest(String apiKey, int requestCost) {
        String dailyKey = getDailyKey(apiKey);
        int limit = getLimitForTier(apiKey);

        AtomicInteger count = dailyCounts.computeIfAbsent(dailyKey, k -> new AtomicInteger(0));
        return count.addAndGet(requestCost) <= limit;
    }

    public int getRemainingRequests(String apiKey) {
        String dailyKey = getDailyKey(apiKey);
        int limit = getLimitForTier(apiKey);
        AtomicInteger count = dailyCounts.get(dailyKey);

        if (count == null) {
            return limit;
        }
        return Math.max(0, limit - count.get());
    }

    private String getDailyKey(String apiKey) {
        return apiKey + "_" + java.time.LocalDate.now().toString();
    }

    private int getLimitForTier(String apiKey) {
        String tier = apiKeyTiers.getOrDefault(apiKey, "FREE");
        switch (tier) {
            case "PRO": return PRO_TIER_LIMIT;
            case "BUSINESS": return BUSINESS_TIER_LIMIT;
            default: return FREE_TIER_LIMIT;
        }
    }

    // Reset at midnight (you can call this from a scheduled task)
    public void resetDailyCounts() {
        dailyCounts.clear();
    }
}
