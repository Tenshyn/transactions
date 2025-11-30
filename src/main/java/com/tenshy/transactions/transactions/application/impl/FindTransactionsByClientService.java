package com.tenshy.transactions.transactions.application.impl;

import com.tenshy.transactions.transactions.domain.models.Transaction;
import com.tenshy.transactions.transactions.domain.repositories.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FindTransactionsByClientService implements IFindTransactionsByClientService {

    private final TransactionRepository transactionRepository;

    public FindTransactionsByClientService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Override
    public List<Transaction> execute(int clientId) {
        return transactionRepository.findTop10ByClientIdOrderByCreatedAtDesc(clientId);
    }
}
