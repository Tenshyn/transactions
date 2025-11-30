package com.tenshy.transactions.clients.application.exceptions;

public class ClientNotFoundException extends Exception {

    public ClientNotFoundException(int clientId) {
        super("Could not find client with id " + clientId);
    }

}
