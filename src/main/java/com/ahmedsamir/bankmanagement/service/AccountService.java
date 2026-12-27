package com.ahmedsamir.bankmanagement.service;

import com.ahmedsamir.bankmanagement.dto.AccountResponse;
import com.ahmedsamir.bankmanagement.dto.CreateAccountRequest;
import com.ahmedsamir.bankmanagement.entity.Account;
import com.ahmedsamir.bankmanagement.entity.AccountStatus;
import com.ahmedsamir.bankmanagement.repository.AccountRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {

        String owner = request.owner().trim();
        String accountNumber = request.accountNumber().trim();

        if (accountRepository.findByAccountNumber(accountNumber).isPresent()) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account number already exists");
        }

        Account account = new Account(owner, accountNumber, request.initialBalance());

        Account savedAccount = accountRepository.save(account);

        return AccountResponse.from(savedAccount);
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {

        Account account = accountRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found"));

        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> getAccounts(AccountStatus status, Pageable pageable) {

        Page<Account> accounts;

        if (status == null) {
            accounts = accountRepository.findAll(pageable);
        } else {
            accounts = accountRepository.findByStatus(status, pageable);
        }

        return accounts.map(AccountResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<AccountResponse> searchByOwner(String owner, Pageable pageable) {

        if (owner == null || owner.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Owner must not be blank");
        }

        return accountRepository.findByOwnerContainingIgnoreCase(owner.trim(), pageable).map(AccountResponse::from);
    }
}