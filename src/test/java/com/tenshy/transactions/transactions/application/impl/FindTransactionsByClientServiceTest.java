package com.tenshy.transactions.transactions.application.impl;

import com.tenshy.transactions.transactions.domain.enums.TransactionType;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import com.tenshy.transactions.transactions.domain.repositories.TransactionRepository;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FindTransactionsByClientService Tests")
class FindTransactionsByClientServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private FindTransactionsByClientService findTransactionsByClientService;

    private List<Transaction> mockTransactions;

    @BeforeEach
    void setUp() {
        mockTransactions = new ArrayList<>();
    }

    @Test
    @DisplayName("Should return empty list when client has no transactions")
    void shouldReturnEmptyListWhenNoTransactions() {
        int clientId = 1;
        when(transactionRepository.findTop10ByClientIdOrderByCreatedAtDesc(clientId))
                .thenReturn(new ArrayList<>());


        List<Transaction> result = findTransactionsByClientService.execute(clientId);


        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(transactionRepository).findTop10ByClientIdOrderByCreatedAtDesc(clientId);
    }

    @Test
    @DisplayName("Should return transactions with both credit and debit types")
    void shouldReturnBothCreditAndDebitTransactions() {
        int clientId = 1;
        mockTransactions.add(createTransaction(clientId, 1000, 0, "credit"));
        mockTransactions.add(createTransaction(clientId, 500, 1, "debit"));
        mockTransactions.add(createTransaction(clientId, 750, 0, "credit2"));

        when(transactionRepository.findTop10ByClientIdOrderByCreatedAtDesc(clientId))
                .thenReturn(mockTransactions);


        List<Transaction> result = findTransactionsByClientService.execute(clientId);


        assertThat(result).hasSize(3);
        assertThat(result).anyMatch(t -> t.getType().equals(TransactionType.c));
        assertThat(result).anyMatch(t -> t.getType().equals(TransactionType.d));
    }

    @Test
    @DisplayName("Should call repository method exactly once")
    void shouldCallRepositoryMethodExactlyOnce() {
        int clientId = 1;
        when(transactionRepository.findTop10ByClientIdOrderByCreatedAtDesc(clientId))
                .thenReturn(mockTransactions);


        findTransactionsByClientService.execute(clientId);


        verify(transactionRepository, times(1)).findTop10ByClientIdOrderByCreatedAtDesc(clientId);
    }

    @Test
    @DisplayName("Should return transactions with all required fields populated")
    void shouldReturnTransactionsWithAllFieldsPopulated() {
        int clientId = 1;
        Transaction transaction = createTransaction(clientId, 1000, 1, "t");
        mockTransactions.add(transaction);

        when(transactionRepository.findTop10ByClientIdOrderByCreatedAtDesc(clientId))
                .thenReturn(mockTransactions);


        List<Transaction> result = findTransactionsByClientService.execute(clientId);


        assertThat(result).hasSize(1);
        Transaction resultTransaction = result.get(0);

        assertThat(resultTransaction.getValue()).isEqualTo(1000);
        assertThat(resultTransaction.getType()).isEqualTo(TransactionType.d);
        assertThat(resultTransaction.getDescription()).isEqualTo("t");
        assertThat(resultTransaction.getClientId()).isEqualTo(clientId);
        assertThat(resultTransaction.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("Should not modify returned list from repository")
    void shouldNotModifyReturnedList() {
        int clientId = 1;
        mockTransactions.add(createTransaction(clientId, 1000, 1, "t1"));

        when(transactionRepository.findTop10ByClientIdOrderByCreatedAtDesc(clientId))
                .thenReturn(mockTransactions);


        List<Transaction> result = findTransactionsByClientService.execute(clientId);


        assertThat(result).isEqualTo(mockTransactions);
        assertThat(result).containsExactlyElementsOf(mockTransactions);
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