package com.tenshy.transactions.clients.application;

import com.tenshy.transactions.clients.application.dtos.ClientStatementDTO;
import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;

public interface IGetClientStatementService {

    ClientStatementDTO execute(int clientId) throws ClientNotFoundException;

}
