package com.ftr.ledger.enums;

import java.util.Set;

public class IncomeFrequency {
    
    private static final Set<String> VALID_FREQUENCIES = Set.of(
        "weekly",
        "monthly", 
        "biweekly",
        "semimonthly",
        "ondemand"
    );

    public static boolean isValid(String frequency) {
        if (frequency == null || frequency.trim().isEmpty()) {
            return false;
        }
        
        String normalized = frequency.trim().toLowerCase();
        return VALID_FREQUENCIES.contains(normalized);
    }
}
