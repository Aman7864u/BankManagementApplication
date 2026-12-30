package com.bank.bankmanagementsystem.repository;

import com.bank.bankmanagementsystem.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findFirstByCustomer_EmailOrderByIdAsc(String email);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    Optional<Account> findLockedByAccountNumber(String accountNumber);

    boolean existsByAccountNumber(String accountNumber);
}

//database access layer