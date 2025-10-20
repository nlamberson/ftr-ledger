package com.ftr.ledger.service;

import com.ftr.ledger.config.UserPrincipal;
import com.ftr.ledger.dto.IncomeRequest;
import com.ftr.ledger.dto.IncomePatchRequest;
import com.ftr.ledger.dto.IncomesDto;
import com.ftr.ledger.entities.Incomes;
import com.ftr.ledger.exception.IncomeNotFoundException;
import com.ftr.ledger.repositories.IncomesRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.access.AccessDeniedException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Service
public class IncomesService {

    private static final Logger LOGGER = LogManager.getLogger(IncomesService.class);

    private final IncomesRepository incomeRepository;

    public IncomesService(IncomesRepository incomesRepository) {
        this.incomeRepository = incomesRepository;
    }

    public IncomesDto createIncome(IncomeRequest request, UserPrincipal userPrincipal) {
        Incomes income = new Incomes();
        
        income.setUserId(userPrincipal.getUserId());
        income.setAmount(request.getAmount());
        income.setDescription(request.getDescription());
        income.setStartDate(request.getStartDate());
        income.setEndDate(request.getEndDate());
        income.setFrequency(request.getFrequency());
        income.setCreatedBy(userPrincipal.getUsername());
        income.setUpdatedBy(userPrincipal.getUsername());
        income.setCreatedDate(LocalDateTime.now());
        income.setUpdatedDate(LocalDateTime.now());
        
        LOGGER.info("Saving newly created income for user {}", userPrincipal.getUserId());
        Incomes saved = incomeRepository.save(income);
        return mapToDto(saved);
    }

    public IncomesDto updateIncome(UUID incomeId, IncomeRequest request, UserPrincipal userPrincipal) {
        Incomes income = incomeRepository.findById(incomeId).orElseThrow(() -> new IncomeNotFoundException(incomeId));

        validateIncomeAccess(income, userPrincipal);

        income.setAmount(request.getAmount());
        income.setDescription(request.getDescription());
        income.setStartDate(request.getStartDate());
        income.setEndDate(request.getEndDate());
        income.setFrequency(request.getFrequency());
        income.setUpdatedBy(userPrincipal.getUsername());
        income.setUpdatedDate(LocalDateTime.now());

        LOGGER.info("Saving updated income for user {}", userPrincipal.getUserId());
        Incomes saved = incomeRepository.save(income);
        return mapToDto(saved);
    }

    public IncomesDto patchIncome(UUID incomeId, IncomePatchRequest request, UserPrincipal userPrincipal) {
        Incomes income = incomeRepository.findById(incomeId).orElseThrow(() -> new IncomeNotFoundException(incomeId));

        validateIncomeAccess(income, userPrincipal);

        // Copy non-null properties from request to entity
        BeanUtils.copyProperties(request, income, getNullPropertyNames(request));
        
        income.setUpdatedBy(userPrincipal.getUsername());
        income.setUpdatedDate(LocalDateTime.now());
        
        LOGGER.info("Saving patched income for user {}", userPrincipal.getUserId());
        Incomes saved = incomeRepository.save(income);
        return mapToDto(saved);
    }

    private void validateIncomeAccess(Incomes income, UserPrincipal userPrincipal) {
        LOGGER.debug("Confirming user {} has access to the requested income", userPrincipal.getUserId());
        
        // Check authorization: user must either own the income OR have ROLE_ADMIN
        boolean isOwner = income.getUserId().equals(userPrincipal.getUserId());
        boolean isAdmin = userPrincipal.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
        
        if (!isOwner && !isAdmin) {
            LOGGER.warn("Unauthorized access attempt by user {} for income resource", userPrincipal.getUserId());
            throw new AccessDeniedException("Access denied: insufficient permissions");
        }
        
        LOGGER.debug("User {} authorized to access income resource", userPrincipal.getUserId());
    }

    private String[] getNullPropertyNames(Object source) {
        Set<String> protectedFields = Set.of("incomeId", "userId", "createdBy", "createdDate");
        
        return java.util.Arrays.stream(source.getClass().getDeclaredFields())
                .filter(field -> {
                    try {
                        field.setAccessible(true);
                        return field.get(source) == null || protectedFields.contains(field.getName());
                    } catch (IllegalAccessException e) {
                        return false;
                    }
                })
                .map(java.lang.reflect.Field::getName)
                .toArray(String[]::new);
    }

    private IncomesDto mapToDto(Incomes income) {
        return new IncomesDto(
                income.getIncomeId(),
                income.getUserId(),
                income.getAmount(),
                income.getDescription(),
                income.getStartDate(),
                income.getEndDate(),
                income.getFrequency(),
                income.getCreatedBy(),
                income.getCreatedDate(),
                income.getUpdatedBy(),
                income.getUpdatedDate()
        );
    }
}

