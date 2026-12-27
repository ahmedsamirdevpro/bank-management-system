package com.ahmedsamir.bankmanagement.service;

import java.math.BigDecimal;

import com.ahmedsamir.bankmanagement.dto.TransferRequest;
import com.ahmedsamir.bankmanagement.dto.TransferResponse;
import com.ahmedsamir.bankmanagement.entity.Account;
import com.ahmedsamir.bankmanagement.entity.AccountStatus;
import com.ahmedsamir.bankmanagement.entity.Transfer;
import com.ahmedsamir.bankmanagement.repository.AccountRepository;
import com.ahmedsamir.bankmanagement.repository.TransferRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public TransferService(AccountRepository accountRepository, TransferRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public TransferResponse transfer(TransferRequest request) {

        Long fromId = request.fromAccountId();
        Long toId = request.toAccountId();
        BigDecimal amount = request.amount();

        if (fromId.equals(toId)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Source and destination accounts must differ");
        }

        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be positive");
        }


        Long firstId = Math.min(fromId, toId);
        Long secondId = Math.max(fromId, toId);

        Account first = findAccountForUpdate(firstId);
        Account second = findAccountForUpdate(secondId);

        Account from = fromId.equals(firstId) ? first : second;
        Account to = toId.equals(firstId) ? first : second;

        if (from.getStatus() != AccountStatus.ACTIVE || to.getStatus() != AccountStatus.ACTIVE) {

            throw new ResponseStatusException(HttpStatus.CONFLICT, "Both accounts must be active");
        }

        if (from.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Insufficient balance");
        }

        from.debit(amount);
        to.credit(amount);

        Transfer transfer = new Transfer(fromId, toId, amount);

        Transfer savedTransfer = transferRepository.save(transfer);

        return TransferResponse.from(savedTransfer);
    }

    @Transactional(readOnly = true)
    public TransferResponse getTransferById(Long id) {

        Transfer transfer = transferRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found"));

        return TransferResponse.from(transfer);
    }

    private Account findAccountForUpdate(Long id) {
        return accountRepository.findForUpdate(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found: " + id));
    }
}