package com.accenture.carddemo.dto;

import com.accenture.carddemo.domain.Card;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** DTOs for card list/view/update (COCRDLIC / COCRDSLC / COCRDUPC). */
public final class CardDtos {

    private CardDtos() {}

    public record CardView(
            String cardNum,
            Long acctId,
            String embossedName,
            LocalDate expirationDate,
            String activeStatus) {

        public static CardView from(Card c) {
            return new CardView(c.getCardNum(), c.getAcctId(), c.getEmbossedName(),
                    c.getExpirationDate(), c.getActiveStatus());
        }
    }

    public record CardUpdateRequest(
            @NotBlank String embossedName,
            @NotNull LocalDate expirationDate,
            @NotBlank String activeStatus) {
    }
}
