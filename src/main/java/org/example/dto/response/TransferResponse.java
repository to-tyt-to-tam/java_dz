package org.example.dto.response;

public record TransferResponse(Long fromAccountId, Long toAccountId, long amount, String status) {

}