package com.accenture.carddemo.controller;

import com.accenture.carddemo.dto.BillPaymentDtos.BillPaymentRequest;
import com.accenture.carddemo.dto.BillPaymentDtos.BillPaymentResult;
import com.accenture.carddemo.service.BillPaymentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Tag(name = "BillPayment", description = "Bill payment (COBIL00C)")
@RestController
@RequestMapping("/api/accounts/{acctId}/bill-payment")
public class BillPaymentController {

    private final BillPaymentService billPaymentService;

    public BillPaymentController(BillPaymentService billPaymentService) {
        this.billPaymentService = billPaymentService;
    }

    @PostMapping
    public BillPaymentResult pay(@PathVariable Long acctId,
                                 @Valid @RequestBody BillPaymentRequest request) {
        return billPaymentService.pay(acctId, request);
    }
}
