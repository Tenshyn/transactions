package com.tenshy.transactions.transactions.application.dtos;

import com.tenshy.transactions.transactions.domain.enums.TransactionType;

public record CreateTransactionDTO(Object valor, TransactionType tipo, String descricao) { }
