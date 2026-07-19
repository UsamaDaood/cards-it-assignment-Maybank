package com.maybank.cardsit.controller;

import com.maybank.cardsit.dto.ApiResponse;
import com.maybank.cardsit.dto.CardCurrencyInfoDTO;
import com.maybank.cardsit.dto.CardRequestDTO;
import com.maybank.cardsit.dto.CardResponseDTO;
import com.maybank.cardsit.dto.PageResponse;
import com.maybank.cardsit.service.CardService;
import com.maybank.cardsit.service.ExternalRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/cards")
@RequiredArgsConstructor
@Tag(name = "Card Account API", description = "CRUD, pagination, and a nested 3rd-party API call")
public class CardController {

    private final CardService cardService;
    private final ExternalRateService externalRateService;

    @Operation(summary = "Create a new card (INSERT)")
    @PostMapping
    public ResponseEntity<ApiResponse<CardResponseDTO>> createCard(@Valid @RequestBody CardRequestDTO request) {
        CardResponseDTO created = cardService.createCard(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Card created successfully", created));
    }

    @Operation(summary = "Update an existing card (UPDATE)")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<CardResponseDTO>> updateCard(@PathVariable Long id,
                                                                     @Valid @RequestBody CardRequestDTO request) {
        CardResponseDTO updated = cardService.updateCard(id, request);
        return ResponseEntity.ok(ApiResponse.success("Card updated successfully", updated));
    }

    @Operation(summary = "Get a single card by id (GET)")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<CardResponseDTO>> getCard(@PathVariable Long id) {
        CardResponseDTO card = cardService.getCardById(id);
        return ResponseEntity.ok(ApiResponse.success("Card retrieved successfully", card));
    }

    @Operation(summary = "Get all cards with pagination - 10 records per page (GET)")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CardResponseDTO>>> getAllCards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        if (size > 10) {
            size = 10; // enforce "each page 10 records" per requirement #6
        }
        PageResponse<CardResponseDTO> result = cardService.getAllCards(page, size);
        return ResponseEntity.ok(ApiResponse.success("Cards retrieved successfully", result));
    }

    @Operation(summary = "Delete a card")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
        return ResponseEntity.ok(ApiResponse.success("Card deleted successfully", null));
    }

    @Operation(summary = "Nested call: fetch a card, then call a 3rd-party FX rate API using the card's currency")
    @GetMapping("/{id}/currency-info")
    @SuppressWarnings("unchecked")
    public ResponseEntity<ApiResponse<CardCurrencyInfoDTO>> getCardCurrencyInfo(@PathVariable Long id) {
        // Step 1: get the card from our own DB
        CardResponseDTO card = cardService.getCardById(id);

        // Step 2: nested call to the 3rd-party API using data from step 1
        Map<String, Object> ratesResponse = externalRateService.getExchangeRates(card.getCurrency());
        Object rates = ratesResponse.get("rates");

        CardCurrencyInfoDTO result = CardCurrencyInfoDTO.builder()
                .card(card)
                .baseCurrency(card.getCurrency())
                .exchangeRates(rates instanceof Map ? (Map<String, Object>) rates : Map.of())
                .rateProvider("open.er-api.com")
                .build();

        return ResponseEntity.ok(ApiResponse.success("Currency info retrieved via nested API call", result));
    }
}
