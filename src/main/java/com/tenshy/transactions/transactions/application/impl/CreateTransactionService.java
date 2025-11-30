package com.tenshy.transactions.transactions.application.impl;

import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.clients.application.exceptions.InconsistentBalanceException;
import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.clients.domain.repositories.ClientRepository;
import com.tenshy.transactions.transactions.application.ICreateTransactionService;
import com.tenshy.transactions.transactions.application.dtos.CreateTransactionDTO;
import com.tenshy.transactions.transactions.application.dtos.TransactionResultDTO;
import com.tenshy.transactions.transactions.application.exceptions.InvalidDataInTransactionException;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import com.tenshy.transactions.transactions.domain.repositories.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class CreateTransactionService implements ICreateTransactionService {

    private final ClientRepository clientRepository;
    private final TransactionRepository transactionRepository;

    public CreateTransactionService(ClientRepository clientRepository,
                                    TransactionRepository transactionRepository) {
        this.clientRepository = clientRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public TransactionResultDTO execute(int clientId, CreateTransactionDTO transaction) throws ClientNotFoundException {
        int value = getValue(transaction.valor());

        final Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));

        final Transaction newTransaction = Transaction.from(clientId, value, transaction.tipo(), transaction.descricao());

        client.newTransaction(newTransaction.getType(), value);

        transactionRepository.save(newTransaction);
        clientRepository.updateBalance(clientId, client.getBalance());

        return new TransactionResultDTO(client.getLimit(), client.getBalance());
    }

    private int getValue(Object value) {
        if(value instanceof Integer) {
            return (Integer) value;
        }

        throw new InvalidDataInTransactionException("value has to be integer");
    }

}
