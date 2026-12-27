package com.ahmedsamir.bankmanagement.repository;

import com.ahmedsamir.bankmanagement.entity.Transfer;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransferRepository extends JpaRepository<Transfer, Long> {
}