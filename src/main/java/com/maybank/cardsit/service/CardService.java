package com.maybank.cardsit.service;

import com.maybank.cardsit.dto.CardRequestDTO;
import com.maybank.cardsit.dto.CardResponseDTO;
import com.maybank.cardsit.dto.PageResponse;

public interface CardService {

    CardResponseDTO createCard(CardRequestDTO request);

    CardResponseDTO updateCard(Long id, CardRequestDTO request);

    CardResponseDTO getCardById(Long id);

    PageResponse<CardResponseDTO> getAllCards(int page, int size);

    void deleteCard(Long id);
}
