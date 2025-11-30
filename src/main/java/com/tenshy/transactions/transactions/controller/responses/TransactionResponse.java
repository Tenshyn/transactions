package com.tenshy.transactions.transactions.controller.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import lombok.Getter;

import java.time.ZonedDateTime;

@Getter
public class TransactionResponse {

    private int valor;
    private String tipo;
    private String descricao;
    @JsonProperty("realizada_em")
    private ZonedDateTime realizadaEm;

    public static TransactionResponse from(Transaction transaction) {
        final TransactionResponse response = new TransactionResponse();

        response.valor = transaction.getValue();
        response.tipo = transaction.getType().name();
        response.descricao = transaction.getDescription();
        response.realizadaEm = transaction.getCreatedAt();

        return response;
    }

}
