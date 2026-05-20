package org.example.dto.response;

public record SummaryResponse(Long userId, long totalBalance, long totalAvailableBalance, int accountsCount) {

}