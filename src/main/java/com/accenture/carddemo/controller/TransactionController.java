package com.accenture.carddemo.controller;

import com.accenture.carddemo.dto.TransactionDtos.TransactionAddRequest;
import com.accenture.carddemo.dto.TransactionDtos.TransactionView;
import com.accenture.carddemo.service.TransactionService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Transaction", description = "Transaction list/view/add (COTRN00C / COTRN01C / COTRN02C)")
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    public Page<TransactionView> listByCard(@RequestParam String cardNum,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return transactionService.listByCard(cardNum, page, size);
    }

    @GetMapping("/{tranId}")
    public TransactionView view(@PathVariable String tranId) {
        return transactionService.view(tranId);
    }

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    public TransactionView add(@Valid @RequestBody TransactionAddRequest request) {
        return transactionService.add(request);
    }
}
