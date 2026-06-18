package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.Card;
import com.accenture.carddemo.dto.CardDtos.CardUpdateRequest;
import com.accenture.carddemo.dto.CardDtos.CardView;
import com.accenture.carddemo.exception.ResourceNotFoundException;
import com.accenture.carddemo.repository.CardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Card list / detail / maintenance (COCRDLIC / COCRDSLC / COCRDUPC). */
@Service
public class CardService {

    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Transactional(readOnly = true)
    public List<CardView> listByAccount(Long acctId) {
        return cardRepository.findByAcctIdOrderByCardNum(acctId).stream()
                .map(CardView::from).toList();
    }

    @Transactional(readOnly = true)
    public CardView view(String cardNum) {
        return CardView.from(getOrThrow(cardNum));
    }

    @Transactional
    public CardView update(String cardNum, CardUpdateRequest req) {
        Card c = getOrThrow(cardNum);
        c.setEmbossedName(req.embossedName());
        c.setExpirationDate(req.expirationDate());
        c.setActiveStatus(req.activeStatus());
        return CardView.from(cardRepository.save(c));
    }

    private Card getOrThrow(String cardNum) {
        return cardRepository.findById(cardNum)
                .orElseThrow(() -> new ResourceNotFoundException("Card not found: " + cardNum));
    }
}
