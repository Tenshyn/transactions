package com.tenshy.transactions.transactions.application.impl;

import com.tenshy.transactions.transactions.domain.models.Transaction;

import java.util.List;

public interface IFindTransactionsByClientService {

    List<Transaction> execute(int clientId);

}
