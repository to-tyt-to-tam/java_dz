package org.example.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AccountResponse(Long id, String type, long balance, Long creditLine, long availableBalance) {

}