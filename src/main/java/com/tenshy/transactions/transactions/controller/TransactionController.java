package com.tenshy.transactions.transactions.controller;

import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.transactions.application.ICreateTransactionService;
import com.tenshy.transactions.transactions.application.dtos.CreateTransactionDTO;
import com.tenshy.transactions.transactions.application.dtos.TransactionResultDTO;
import com.tenshy.transactions.transactions.controller.responses.CreateTransactionResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TransactionController {

    private final ICreateTransactionService createTransactionService;

    public TransactionController(ICreateTransactionService createTransactionService) {
        this.createTransactionService = createTransactionService;
    }

    @PostMapping("clientes/{clientId}/transacoes")
    public ResponseEntity<CreateTransactionResponse> createTransaction(@PathVariable int clientId, @RequestBody CreateTransactionDTO createTransactionDTO) throws ClientNotFoundException {
        final TransactionResultDTO transactionResultDTO = createTransactionService.execute(clientId, createTransactionDTO);
        return ResponseEntity.ok(new CreateTransactionResponse(transactionResultDTO.limit(), transactionResultDTO.balance()));
    }

}
