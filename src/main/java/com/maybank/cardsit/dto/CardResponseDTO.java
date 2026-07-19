package com.maybank.cardsit.dto;

import com.maybank.cardsit.entity.CardStatus;
import com.maybank.cardsit.entity.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardResponseDTO {
    private Long id;
    private String cardNumber;
    private String cardHolderName;
    private CardType cardType;
    private CardStatus cardStatus;
    private LocalDate expiryDate;
    private BigDecimal creditLimit;
    private String currency;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
