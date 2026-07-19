package com.maybank.cardsit.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Result of GET /api/v1/cards/{id}/currency-info
 * Combines local card data with a live response from a 3rd-party
 * exchange-rate API (requirement #7 - nested API call).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardCurrencyInfoDTO {
    private CardResponseDTO card;
    private String baseCurrency;
    private Map<String, Object> exchangeRates;
    private String rateProvider;
}
