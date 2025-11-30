package com.tenshy.transactions.clients.application.impl;

import com.tenshy.transactions.clients.application.IGetClientStatementService;
import com.tenshy.transactions.clients.application.dtos.ClientStatementDTO;
import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.clients.domain.repositories.ClientRepository;
import com.tenshy.transactions.transactions.application.impl.IFindTransactionsByClientService;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GetClientStatementService implements IGetClientStatementService {

    private final ClientRepository clientRepository;
    private final IFindTransactionsByClientService findTransactionsByClientService;

    public GetClientStatementService(ClientRepository clientRepository,
                                     IFindTransactionsByClientService findTransactionsByClientService) {
        this.clientRepository = clientRepository;
        this.findTransactionsByClientService = findTransactionsByClientService;
    }

    @Override
    public ClientStatementDTO execute(int clientId) throws ClientNotFoundException {
        final Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ClientNotFoundException(clientId));
        final List<Transaction> lastTransactions = findTransactionsByClientService.execute(clientId);

        return new ClientStatementDTO(client, lastTransactions);
    }
}
