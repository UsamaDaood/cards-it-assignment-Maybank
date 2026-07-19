package com.maybank.cardsit.service.impl;

import com.maybank.cardsit.dto.CardRequestDTO;
import com.maybank.cardsit.dto.CardResponseDTO;
import com.maybank.cardsit.dto.PageResponse;
import com.maybank.cardsit.entity.CardAccount;
import com.maybank.cardsit.entity.CardStatus;
import com.maybank.cardsit.exception.ResourceNotFoundException;
import com.maybank.cardsit.repository.CardAccountRepository;
import com.maybank.cardsit.service.CardService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CardServiceImpl implements CardService {

    private static final Logger log = LoggerFactory.getLogger(CardServiceImpl.class);

    private final CardAccountRepository repository;

    @Override
    @Transactional
    public CardResponseDTO createCard(CardRequestDTO request) {
        if (repository.existsByCardNumber(request.getCardNumber())) {
            throw new IllegalArgumentException("Card number already exists: " + request.getCardNumber());
        }

        CardAccount entity = CardAccount.builder()
                .cardNumber(request.getCardNumber())
                .cardHolderName(request.getCardHolderName())
                .cardType(request.getCardType())
                .cardStatus(request.getCardStatus() != null ? request.getCardStatus() : CardStatus.ACTIVE)
                .expiryDate(request.getExpiryDate())
                .creditLimit(request.getCreditLimit())
                .currency(request.getCurrency())
                .build();

        CardAccount saved = repository.save(entity);
        log.info("Card created with id={}", saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional
    public CardResponseDTO updateCard(Long id, CardRequestDTO request) {
        CardAccount entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));

        entity.setCardHolderName(request.getCardHolderName());
        entity.setCardType(request.getCardType());
        if (request.getCardStatus() != null) {
            entity.setCardStatus(request.getCardStatus());
        }
        entity.setExpiryDate(request.getExpiryDate());
        entity.setCreditLimit(request.getCreditLimit());
        entity.setCurrency(request.getCurrency());

        CardAccount updated = repository.save(entity);
        log.info("Card updated with id={}", updated.getId());
        return toDto(updated);
    }

    @Override
    @Transactional(readOnly = true)
    public CardResponseDTO getCardById(Long id) {
        CardAccount entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        return toDto(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CardResponseDTO> getAllCards(int page, int size) {
        Page<CardAccount> result = repository.findAll(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate")));
        Page<CardResponseDTO> dtoPage = result.map(this::toDto);
        return PageResponse.from(dtoPage);
    }

    @Override
    @Transactional
    public void deleteCard(Long id) {
        CardAccount entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found with id: " + id));
        repository.delete(entity);
        log.info("Card deleted with id={}", id);
    }

    private CardResponseDTO toDto(CardAccount entity) {
        return CardResponseDTO.builder()
                .id(entity.getId())
                .cardNumber(entity.getCardNumber())
                .cardHolderName(entity.getCardHolderName())
                .cardType(entity.getCardType())
                .cardStatus(entity.getCardStatus())
                .expiryDate(entity.getExpiryDate())
                .creditLimit(entity.getCreditLimit())
                .currency(entity.getCurrency())
                .createdDate(entity.getCreatedDate())
                .updatedDate(entity.getUpdatedDate())
                .build();
    }
}
