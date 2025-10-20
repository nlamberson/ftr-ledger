package com.ftr.ledger.controller;

import com.ftr.ledger.config.UserPrincipal;
import com.ftr.ledger.controller.response.IncomesResponse;
import com.ftr.ledger.dto.IncomeRequest;
import com.ftr.ledger.dto.IncomePatchRequest;
import com.ftr.ledger.dto.IncomesDto;
import com.ftr.ledger.service.IncomesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.UUID;

@RestController
@RequestMapping("/api/ledger/incomes")
@RequiredArgsConstructor
public class IncomesController extends BaseController {

    private static final Logger LOGGER = LogManager.getLogger(IncomesController.class);
    
    private final IncomesService incomesService;

    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<IncomesResponse> createIncome(
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        LOGGER.info("Received a request to create an income for user {}", userPrincipal.getUserId());

        IncomesDto incomeDto = incomesService.createIncome(request, userPrincipal);
        
        IncomesResponse response = new IncomesResponse();
        response.setStatus(HttpStatus.CREATED.value());
        response.setMessage("Income created successfully");
        response.setResponseCode(HttpStatus.CREATED.getReasonPhrase());
        response.setData(incomeDto);
        
        LOGGER.info("Income created successfully for user {}", userPrincipal.getUserId());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{incomeId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<IncomesResponse> updateIncome(
            @PathVariable UUID incomeId,
            @Valid @RequestBody IncomeRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        LOGGER.info("Received a request to update an income by user {}", userPrincipal.getUserId());

        IncomesDto incomeDto = incomesService.updateIncome(incomeId, request, userPrincipal);

        IncomesResponse response = new IncomesResponse();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Income updated successfully");
        response.setResponseCode(HttpStatus.OK.getReasonPhrase());
        response.setData(incomeDto);

        LOGGER.info("Income update completed successfully for user {}", userPrincipal.getUserId());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PatchMapping("/{incomeId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<IncomesResponse> patchIncome(
            @PathVariable UUID incomeId,
            @Valid @RequestBody IncomePatchRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        LOGGER.info("Received request to patch an income by user {}", userPrincipal.getUserId());
        
        IncomesDto incomeDto = incomesService.patchIncome(incomeId, request, userPrincipal);

        IncomesResponse response = new IncomesResponse();
        response.setStatus(HttpStatus.OK.value());
        response.setMessage("Income updated successfully");
        response.setResponseCode(HttpStatus.OK.getReasonPhrase());
        response.setData(incomeDto);

        LOGGER.info("Income patch completed successfully for user {}", userPrincipal.getUserId());
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
