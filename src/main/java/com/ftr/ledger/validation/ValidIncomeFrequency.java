package com.ftr.ledger.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = IncomeFrequencyValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIncomeFrequency {
    String message() default "Invalid frequency. Valid values are: weekly, biweekly, semimonthly, monthly, ondemand";
    
    Class<?>[] groups() default {};
    
    Class<? extends Payload>[] payload() default {};
}
