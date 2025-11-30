package com.tenshy.transactions.clients.application.dtos;

import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.transactions.domain.models.Transaction;

import java.util.List;

public record ClientStatementDTO(Client client, List<Transaction> transactions) {
}
