package com.tenshy.transactions.transactions.application;

import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.transactions.application.dtos.CreateTransactionDTO;
import com.tenshy.transactions.transactions.application.dtos.TransactionResultDTO;

public interface ICreateTransactionService {

    TransactionResultDTO execute(int clientId, CreateTransactionDTO transaction) throws ClientNotFoundException;

}
