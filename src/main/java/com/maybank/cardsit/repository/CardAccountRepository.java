package com.maybank.cardsit.repository;

import com.maybank.cardsit.entity.CardAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CardAccountRepository extends JpaRepository<CardAccount, Long> {

    boolean existsByCardNumber(String cardNumber);
}
