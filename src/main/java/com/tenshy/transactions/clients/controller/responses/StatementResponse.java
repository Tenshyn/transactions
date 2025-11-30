package com.tenshy.transactions.clients.controller.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.transactions.controller.responses.TransactionResponse;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.ZonedDateTime;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class StatementResponse {

    private Balance saldo;
    @JsonProperty("ultimasTransacoes")
    private List<TransactionResponse> ultimasTransacoes;

    public static StatementResponse from(Client client, List<Transaction> transactions) {
        final Balance balance = Balance.from(client, transactions);
        final List<TransactionResponse> transactionResponse = transactions.stream().map(TransactionResponse::from).toList();

        return new StatementResponse(balance, transactionResponse);
    }

    @Getter
    @Setter
    @AllArgsConstructor
    public static class Balance {

        private int total;
        @JsonProperty("data_extrato")
        private ZonedDateTime dataExtrato;
        private int limite;

        public static Balance from(Client client, List<Transaction> transactions) {
            int total = transactions.stream().map(Transaction::getValue).reduce(0, Integer::sum);

            return new Balance(total, ZonedDateTime.now(), client.getLimit());
        }
    }


}
