package com.ftr.ledger.exception;

import java.util.UUID;

public class IncomeNotFoundException extends RuntimeException {
    
    public IncomeNotFoundException(UUID incomeId) {
        super("Income not found with id: " + incomeId);
    }
}
