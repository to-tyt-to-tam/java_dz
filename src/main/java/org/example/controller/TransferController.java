package org.example.controller;

import org.example.dto.request.TransferRequest;
import org.example.dto.response.TransferResponse;
import org.example.exception.InvalidAmountException;
import org.example.exception.NotEnoughMoneyException;
import org.example.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final AccountService accountService;

    public TransferController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @PreAuthorize("@accountService.isOwner(#request.fromAccountId, authentication.principal.userId)")
    public ResponseEntity<TransferResponse> transfer(@RequestBody TransferRequest request)
            throws InvalidAmountException, NotEnoughMoneyException {
        return ResponseEntity.ok(
                accountService.transfer(request.getFromAccountId(),
                        request.getToAccountId(),
                        request.getAmount()));
    }
}