package com.banking.controller;

import com.banking.dto.ApiResponse;
import com.banking.dto.TransactionRequest;
import com.banking.entity.Transaction;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/process")
    public ResponseEntity<ApiResponse<Transaction>> process(
            @Valid @RequestBody TransactionRequest request) {
        ApiResponse<Transaction> response =
                transactionService.processTransaction(request);
        return ResponseEntity.status(response.getStatus()).body(response);
    }

    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<ApiResponse<List<Transaction>>> history(
            @PathVariable String accountNumber) {
        ApiResponse<List<Transaction>> response =
                transactionService.getHistory(accountNumber);
        return ResponseEntity.ok(response);
    }
}