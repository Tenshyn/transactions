package com.tenshy.transactions.clients.controller;

import com.tenshy.transactions.clients.application.IGetClientStatementService;
import com.tenshy.transactions.clients.application.dtos.ClientStatementDTO;
import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.clients.controller.responses.StatementResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/clientes")
public class ClientController {

    private final IGetClientStatementService getClientStatementService;

    public ClientController(IGetClientStatementService getClientStatementService) {
        this.getClientStatementService = getClientStatementService;
    }

    @GetMapping("/{clientId}/extrato")
    public ResponseEntity<StatementResponse> getStatement(@PathVariable int clientId) throws ClientNotFoundException {
        final ClientStatementDTO clientStatementDTO = getClientStatementService.execute(clientId);

        return ResponseEntity.ok(StatementResponse.from(clientStatementDTO.client(), clientStatementDTO.transactions()));
    }

}
