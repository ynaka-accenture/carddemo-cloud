package com.accenture.carddemo.controller;

import com.accenture.carddemo.dto.CardDtos.CardUpdateRequest;
import com.accenture.carddemo.dto.CardDtos.CardView;
import com.accenture.carddemo.service.CardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Card", description = "Card list/view/update (COCRDLIC / COCRDSLC / COCRDUPC)")
@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping
    public List<CardView> listByAccount(@RequestParam Long acctId) {
        return cardService.listByAccount(acctId);
    }

    @GetMapping("/{cardNum}")
    public CardView view(@PathVariable String cardNum) {
        return cardService.view(cardNum);
    }

    @PutMapping("/{cardNum}")
    public CardView update(@PathVariable String cardNum,
                           @Valid @RequestBody CardUpdateRequest request) {
        return cardService.update(cardNum, request);
    }
}
