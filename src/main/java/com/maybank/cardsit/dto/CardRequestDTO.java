package com.maybank.cardsit.dto;

import com.maybank.cardsit.entity.CardStatus;
import com.maybank.cardsit.entity.CardType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CardRequestDTO {

    @NotBlank(message = "cardNumber is required")
    @Pattern(regexp = "\\d{12,19}", message = "cardNumber must be 12-19 digits")
    private String cardNumber;

    @NotBlank(message = "cardHolderName is required")
    private String cardHolderName;

    @NotNull(message = "cardType is required")
    private CardType cardType;

    private CardStatus cardStatus;

    @NotNull(message = "expiryDate is required")
    @Future(message = "expiryDate must be in the future")
    private LocalDate expiryDate;

    @PositiveOrZero(message = "creditLimit must be >= 0")
    private BigDecimal creditLimit;

    @NotBlank(message = "currency is required")
    @Pattern(regexp = "[A-Z]{3}", message = "currency must be a 3-letter ISO code, e.g. USD")
    private String currency;
}
