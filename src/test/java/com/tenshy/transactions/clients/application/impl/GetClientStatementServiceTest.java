package com.tenshy.transactions.clients.application.impl;

import com.tenshy.transactions.clients.application.dtos.ClientStatementDTO;
import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.clients.domain.repositories.ClientRepository;
import com.tenshy.transactions.transactions.application.impl.IFindTransactionsByClientService;
import com.tenshy.transactions.transactions.domain.enums.TransactionType;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GetClientStatementService Tests")
class GetClientStatementServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private IFindTransactionsByClientService findTransactionsByClientService;

    @InjectMocks
    private GetClientStatementService getClientStatementService;

    private Client testClient;
    private List<Transaction> mockTransactions;

    @BeforeEach
    void setUp() {
        testClient = new Client();
        testClient.setId(1);
        testClient.setLimit(100000);
        testClient.setBalance(50000);

        mockTransactions = new ArrayList<>();
    }

    @Test
    @DisplayName("Should return client statement with transactions")
    void shouldReturnClientStatementWithTransactions() throws ClientNotFoundException {
        int clientId = 1;
        mockTransactions.add(createTransaction(clientId, 1000, 0, "credit 1"));
        mockTransactions.add(createTransaction(clientId, 500, 1, "debit 1"));
        mockTransactions.add(createTransaction(clientId, 2000, 0, "credit 2"));

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result).isNotNull();
        assertThat(result.client()).isEqualTo(testClient);
        assertThat(result.client().getId()).isEqualTo(clientId);
        assertThat(result.client().getBalance()).isEqualTo(50000);
        assertThat(result.client().getLimit()).isEqualTo(100000);
        assertThat(result.transactions()).hasSize(3);
        assertThat(result.transactions()).isEqualTo(mockTransactions);

        verify(clientRepository).findById(clientId);
        verify(findTransactionsByClientService).execute(clientId);
    }

    @Test
    @DisplayName("Should return client statement with empty transaction list")
    void shouldReturnClientStatementWithEmptyTransactions() throws ClientNotFoundException {
        // Arrange
        int clientId = 1;
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(new ArrayList<>());

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result).isNotNull();
        assertThat(result.client()).isEqualTo(testClient);
        assertThat(result.transactions()).isEmpty();

        verify(clientRepository).findById(clientId);
        verify(findTransactionsByClientService).execute(clientId);
    }

    @Test
    @DisplayName("Should throw ClientNotFoundException when client does not exist")
    void shouldThrowExceptionWhenClientNotFound() {
        int clientId = 999;
        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());


        assertThatThrownBy(() -> getClientStatementService.execute(clientId))
                .isInstanceOf(ClientNotFoundException.class);

        verify(clientRepository).findById(clientId);
        verify(findTransactionsByClientService, never()).execute(anyInt());
    }

    @Test
    @DisplayName("Should return statement with correct client balance")
    void shouldReturnStatementWithCorrectClientBalance() throws ClientNotFoundException {
        int clientId = 1;
        testClient.setBalance(-25000); // Negative balance

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result.client().getBalance()).isEqualTo(-25000);
        assertThat(result.client().getLimit()).isEqualTo(100000);
    }

    @Test
    @DisplayName("Should return statement with client at credit limit")
    void shouldReturnStatementWithClientAtCreditLimit() throws ClientNotFoundException {
        int clientId = 1;
        testClient.setBalance(-100000); // At limit

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result.client().getBalance()).isEqualTo(-100000);
        assertThat(result.client().getLimit()).isEqualTo(100000);
    }

    @Test
    @DisplayName("Should return statement with client with positive balance")
    void shouldReturnStatementWithPositiveBalance() throws ClientNotFoundException {
        // Arrange
        int clientId = 1;
        testClient.setBalance(75000); // Positive balance

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result.client().getBalance()).isEqualTo(75000);
    }

    @Test
    @DisplayName("Should handle different client IDs correctly")
    void shouldHandleDifferentClientIds() throws ClientNotFoundException {
        // Arrange
        int clientId1 = 1;
        int clientId2 = 2;

        Client client2 = new Client();
        client2.setId(2);
        client2.setLimit(80000);
        client2.setBalance(30000);

        List<Transaction> transactions1 = List.of(createTransaction(clientId1, 1000, 1, "client 1"));
        List<Transaction> transactions2 = List.of(createTransaction(clientId2, 2000, 1, "client 2"));

        when(clientRepository.findById(clientId1)).thenReturn(Optional.of(testClient));
        when(clientRepository.findById(clientId2)).thenReturn(Optional.of(client2));
        when(findTransactionsByClientService.execute(clientId1)).thenReturn(transactions1);
        when(findTransactionsByClientService.execute(clientId2)).thenReturn(transactions2);

        
        ClientStatementDTO result1 = getClientStatementService.execute(clientId1);
        ClientStatementDTO result2 = getClientStatementService.execute(clientId2);

        
        assertThat(result1.client().getId()).isEqualTo(clientId1);
        assertThat(result1.client().getLimit()).isEqualTo(100000);

        assertThat(result2.client().getId()).isEqualTo(clientId2);
        assertThat(result2.client().getLimit()).isEqualTo(80000);

        verify(clientRepository).findById(clientId1);
        verify(clientRepository).findById(clientId2);
        verify(findTransactionsByClientService).execute(clientId2);
    }

    @Test
    @DisplayName("Should return statement with transactions in correct order")
    void shouldReturnStatementWithTransactionsInCorrectOrder() throws ClientNotFoundException {
        // Arrange
        int clientId = 1;
        ZonedDateTime now = ZonedDateTime.now();

        Transaction oldest = createTransactionWithDate(clientId, 100, 1, "oldest", now.minusHours(3));
        Transaction middle = createTransactionWithDate(clientId, 200, 1, "middle", now.minusHours(2));
        Transaction newest = createTransactionWithDate(clientId, 300, 1, "newest", now.minusHours(1));

        mockTransactions.add(newest);
        mockTransactions.add(middle);
        mockTransactions.add(oldest);

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result.transactions()).hasSize(3);
        assertThat(result.transactions().get(0).getDescription()).isEqualTo("newest");
        assertThat(result.transactions().get(1).getDescription()).isEqualTo("middle");
        assertThat(result.transactions().get(2).getDescription()).isEqualTo("oldest");
    }

    @Test
    @DisplayName("Should call services in correct order")
    void shouldCallServicesInCorrectOrder() throws ClientNotFoundException {
        int clientId = 1;
        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        getClientStatementService.execute(clientId);


        var inOrder = inOrder(clientRepository, findTransactionsByClientService);
        inOrder.verify(clientRepository).findById(clientId);
        inOrder.verify(findTransactionsByClientService).execute(clientId);
    }

    @Test
    @DisplayName("Should not call transaction service if client not found")
    void shouldNotCallTransactionServiceIfClientNotFound() {
        int clientId = 999;
        when(clientRepository.findById(clientId)).thenReturn(Optional.empty());


        assertThatThrownBy(() -> getClientStatementService.execute(clientId))
                .isInstanceOf(ClientNotFoundException.class);

        verify(clientRepository).findById(clientId);
        verify(findTransactionsByClientService, never()).execute(anyInt());
    }


    @Test
    @DisplayName("Should create valid DTO with all required data")
    void shouldCreateValidDTOWithAllRequiredData() throws ClientNotFoundException {
        int clientId = 1;
        mockTransactions.add(createTransaction(clientId, 1000, 1, "test"));

        when(clientRepository.findById(clientId)).thenReturn(Optional.of(testClient));
        when(findTransactionsByClientService.execute(clientId)).thenReturn(mockTransactions);

        
        ClientStatementDTO result = getClientStatementService.execute(clientId);

        
        assertThat(result).isNotNull();
        assertThat(result.client()).isNotNull();
        assertThat(result.transactions()).isNotNull();
        assertThat(result.client().getId()).isEqualTo(clientId);
        assertThat(result.client().getLimit()).isPositive();
        assertThat(result.transactions()).isNotEmpty();
    }

    // Helper methods
    private Transaction createTransaction(int clientId, int value, int type, String description) {
        return createTransactionWithDate(clientId, value, type, description, ZonedDateTime.now());
    }

    private Transaction createTransactionWithDate(int clientId, int value, int type,
                                                  String description, ZonedDateTime createdAt) {
        final Transaction transaction =  Transaction.from(clientId, value, TransactionType.from(type), description);
        transaction.setCreatedAt(createdAt);

        return transaction;
    }

}