package org.example.controller;

import org.example.dto.request.AmountRequest;
import org.example.dto.request.CreateAccountRequest;
import org.example.dto.response.AccountResponse;
import org.example.dto.response.SummaryResponse;
import org.example.exception.InvalidAmountException;
import org.example.exception.NotEnoughMoneyException;
import org.example.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/users/{userId}/accounts")
    public ResponseEntity<AccountResponse> createAccount(@PathVariable Long userId,
                                                         @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.openAccount(userId, request));
    }

    @GetMapping("/users/{userId}/accounts")
    public ResponseEntity<List<AccountResponse>> getUserAccounts(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountsByUserId(userId));
    }

    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<AccountResponse> getAccount(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.getAccountById(accountId));
    }

    @PostMapping("/accounts/{accountId}/deposit")
    public ResponseEntity<AccountResponse> deposit(@PathVariable Long accountId,
                                                   @RequestBody AmountRequest request)
            throws InvalidAmountException {
        return ResponseEntity.ok(accountService.deposit(accountId, request.getAmount()));
    }

    @PostMapping("/accounts/{accountId}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(@PathVariable Long accountId,
                                                    @RequestBody AmountRequest request)
            throws InvalidAmountException, NotEnoughMoneyException {
        return ResponseEntity.ok(accountService.withdraw(accountId, request.getAmount()));
    }

    @GetMapping("/users/{userId}/accounts/summary")
    public ResponseEntity<SummaryResponse> getSummary(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountsSummary(userId));
    }

}