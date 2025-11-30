package com.tenshy.transactions.transactions.domain.repositories;

import com.tenshy.transactions.transactions.domain.models.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    Page<Transaction> findByClientIdOrderByCreatedAtDesc(int clientId, Pageable pageable);

    List<Transaction> findTop10ByClientIdOrderByCreatedAtDesc(int clientId);
}
