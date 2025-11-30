package com.tenshy.transactions.clients.application.exceptions;

public class InconsistentBalanceException extends RuntimeException {

    public InconsistentBalanceException(int clientId, int limit) {
        super(String.format("This transaction would surpass the client %d limit of %d", clientId, limit));
    }

}
