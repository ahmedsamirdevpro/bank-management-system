package com.ahmedsamir.bankmanagement.repository;

import java.util.Optional;

import com.ahmedsamir.bankmanagement.entity.Account;
import com.ahmedsamir.bankmanagement.entity.AccountStatus;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Page<Account> findByOwnerContainingIgnoreCase(String owner, Pageable pageable);

    Page<Account> findByStatus(AccountStatus status, Pageable pageable);

    Optional<Account> findByAccountNumber(String accountNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select a
            from Account a
            where a.id = :id
            """)
    Optional<Account> findForUpdate(@Param("id") Long id);
}