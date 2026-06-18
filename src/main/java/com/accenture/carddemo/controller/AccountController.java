package com.accenture.carddemo.controller;

import com.accenture.carddemo.dto.AccountDtos.AccountUpdateRequest;
import com.accenture.carddemo.dto.AccountDtos.AccountView;
import com.accenture.carddemo.service.AccountService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Account", description = "Account view/update (COACTVWC / COACTUPC)")
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{acctId}")
    public AccountView view(@PathVariable Long acctId) {
        return accountService.view(acctId);
    }

    @PutMapping("/{acctId}")
    public AccountView update(@PathVariable Long acctId,
                              @Valid @RequestBody AccountUpdateRequest request) {
        return accountService.update(acctId, request);
    }
}
