package com.ftr.ledger.validation;

import com.ftr.ledger.enums.IncomeFrequency;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IncomeFrequencyValidator implements ConstraintValidator<ValidIncomeFrequency, String> {

    @Override
    public boolean isValid(String frequency, ConstraintValidatorContext context) {
        if (frequency == null || frequency.trim().isEmpty()) {
            return true;
        }
        
        return IncomeFrequency.isValid(frequency);
    }
}
