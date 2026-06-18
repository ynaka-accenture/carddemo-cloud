package com.accenture.carddemo.service;

import com.accenture.carddemo.domain.Account;
import com.accenture.carddemo.dto.AccountDtos.AccountUpdateRequest;
import com.accenture.carddemo.dto.AccountDtos.AccountView;
import com.accenture.carddemo.exception.ResourceNotFoundException;
import com.accenture.carddemo.repository.AccountRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Account inquiry / maintenance (COACTVWC / COACTUPC equivalents). */
@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional(readOnly = true)
    public AccountView view(Long acctId) {
        return AccountView.from(getOrThrow(acctId));
    }

    @Transactional
    public AccountView update(Long acctId, AccountUpdateRequest req) {
        Account a = getOrThrow(acctId);
        a.setActiveStatus(req.activeStatus());
        a.setCreditLimit(req.creditLimit());
        a.setCashCreditLimit(req.cashCreditLimit());
        a.setExpirationDate(req.expirationDate());
        a.setReissueDate(req.reissueDate());
        a.setAddrZip(req.addrZip());
        a.setGroupId(req.groupId());
        return AccountView.from(accountRepository.save(a));
    }

    private Account getOrThrow(Long acctId) {
        return accountRepository.findById(acctId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + acctId));
    }
}
