package com.tenshy.transactions.transactions.application.impl;

import com.tenshy.transactions.clients.application.exceptions.ClientNotFoundException;
import com.tenshy.transactions.clients.application.exceptions.InconsistentBalanceException;
import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.clients.domain.repositories.ClientRepository;
import com.tenshy.transactions.transactions.application.dtos.CreateTransactionDTO;
import com.tenshy.transactions.transactions.application.dtos.TransactionResultDTO;
import com.tenshy.transactions.transactions.domain.enums.TransactionType;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import com.tenshy.transactions.transactions.domain.repositories.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CreateTransactionService Tests")
class CreateTransactionServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private CreateTransactionService createTransactionService;

    private Client testClient;
    private CreateTransactionDTO creditTransaction;
    private CreateTransactionDTO debitTransaction;

    @BeforeEach
    void setUp() {
        testClient = new Client();
        testClient.setId(1);
        testClient.setLimit(100000);
        testClient.setBalance(0);

        creditTransaction = new CreateTransactionDTO(1000, TransactionType.c, "credit");
        debitTransaction = new CreateTransactionDTO(1000, TransactionType.d, "debit");
    }

    @Test
    @DisplayName("Should successfully process credit transaction")
    void shouldProcessCreditTransaction() throws ClientNotFoundException {
        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(null);
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());


        TransactionResultDTO result = createTransactionService.execute(1, creditTransaction);


        assertThat(result).isNotNull();
        assertThat(result.limit()).isEqualTo(100000);
        assertThat(result.balance()).isEqualTo(1000);

        verify(clientRepository).findById(1);
        verify(transactionRepository).save(any(Transaction.class));
        verify(clientRepository).updateBalance(eq(1), eq(1000));
    }

    @Test
    @DisplayName("Should successfully process debit transaction within limit")
    void shouldProcessDebitTransactionWithinLimit() throws ClientNotFoundException {
        testClient.setBalance(50000);
        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(null);
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());


        TransactionResultDTO result = createTransactionService.execute(1, debitTransaction);


        assertThat(result).isNotNull();
        assertThat(result.limit()).isEqualTo(100000);
        assertThat(result.balance()).isEqualTo(49000);

        verify(clientRepository).findById(1);
        verify(transactionRepository).save(any(Transaction.class));
        verify(clientRepository).updateBalance(eq(1), eq(49000));
    }

    @Test
    @DisplayName("Should allow debit that uses full credit limit")
    void shouldAllowDebitUsingFullCreditLimit() throws ClientNotFoundException {
        testClient.setBalance(0);
        CreateTransactionDTO fullLimitDebit = new CreateTransactionDTO(100000, TransactionType.d, "full limit");

        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(null);
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());


        TransactionResultDTO result = createTransactionService.execute(1, fullLimitDebit);


        assertThat(result).isNotNull();
        assertThat(result.balance()).isEqualTo(-100000);

        verify(transactionRepository).save(any(Transaction.class));
        verify(clientRepository).updateBalance(eq(1), eq(-100000));
    }

    @Test
    @DisplayName("Should throw InconsistentBalanceException when exceeding limit")
    void shouldThrowExceptionWhenExceedingLimit() {
        testClient.setBalance(0);
        CreateTransactionDTO exceedingDebit = new CreateTransactionDTO(100001, TransactionType.d, "exceeding");

        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));


        assertThatThrownBy(() -> createTransactionService.execute(1, exceedingDebit))
                .isInstanceOf(InconsistentBalanceException.class);

        verify(clientRepository).findById(1);
        verify(transactionRepository, never()).save(any(Transaction.class));
        verify(clientRepository, never()).updateBalance(anyInt(), anyInt());
    }

    @Test
    @DisplayName("Should throw InconsistentBalanceException when debit would exceed negative limit")
    void shouldThrowExceptionWhenDebitWouldExceedNegativeLimit() {
        testClient.setBalance(-50000);
        CreateTransactionDTO largeDebit = new CreateTransactionDTO(60000, TransactionType.d, "too large");

        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));


        assertThatThrownBy(() -> createTransactionService.execute(1, largeDebit))
                .isInstanceOf(InconsistentBalanceException.class);

        verify(clientRepository).findById(1);
        verify(transactionRepository, never()).save(any(Transaction.class));
        verify(clientRepository, never()).updateBalance(anyInt(), anyInt());
    }

    @Test
    @DisplayName("Should throw ClientNotFoundException when client does not exist")
    void shouldThrowExceptionWhenClientNotFound() {
        when(clientRepository.findById(999)).thenReturn(Optional.empty());


        assertThatThrownBy(() -> createTransactionService.execute(999, creditTransaction))
                .isInstanceOf(ClientNotFoundException.class);

        verify(clientRepository).findById(999);
        verify(transactionRepository, never()).save(any(Transaction.class));
        verify(clientRepository, never()).updateBalance(anyInt(), anyInt());
    }

    @Test
    @DisplayName("Should save transaction with correct values for credit")
    void shouldSaveTransactionWithCorrectValuesForCredit() throws ClientNotFoundException {
        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());
        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);


        createTransactionService.execute(1, creditTransaction);


        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();

        assertThat(savedTransaction).isNotNull();
        assertThat(savedTransaction.getValue()).isEqualTo(1000);
        assertThat(savedTransaction.getType()).isEqualTo(TransactionType.c);
        assertThat(savedTransaction.getDescription()).isEqualTo("credit");
        assertThat(savedTransaction.getClientId()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should save transaction with correct values for debit")
    void shouldSaveTransactionWithCorrectValuesForDebit() throws ClientNotFoundException {
        testClient.setBalance(50000);
        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());

        ArgumentCaptor<Transaction> transactionCaptor = ArgumentCaptor.forClass(Transaction.class);


        createTransactionService.execute(1, debitTransaction);


        verify(transactionRepository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();

        assertThat(savedTransaction).isNotNull();
        assertThat(savedTransaction.getValue()).isEqualTo(1000);
        assertThat(savedTransaction.getType()).isEqualTo(TransactionType.d);
        assertThat(savedTransaction.getDescription()).isEqualTo("debit");
        assertThat(savedTransaction.getClientId()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should update balance correctly for multiple credits")
    void shouldUpdateBalanceForMultipleCredits() throws ClientNotFoundException {
        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());


        createTransactionService.execute(1, new CreateTransactionDTO(1000, TransactionType.c, "first"));
        testClient.setBalance(1000);
        createTransactionService.execute(1, new CreateTransactionDTO(2000, TransactionType.c, "second"));


        verify(clientRepository, times(2)).findById(1);
        verify(clientRepository).updateBalance(eq(1), eq(1000));
        verify(clientRepository).updateBalance(eq(1), eq(3000));
    }

    @Test
    @DisplayName("Should handle transaction at exact limit boundary")
    void shouldHandleTransactionAtExactLimitBoundary() throws ClientNotFoundException {
        testClient.setBalance(-100000);
        CreateTransactionDTO creditAtLimit = new CreateTransactionDTO(100000, TransactionType.c, "recovery");

        when(clientRepository.findById(1)).thenReturn(Optional.of(testClient));
        doNothing().when(clientRepository).updateBalance(anyInt(), anyInt());


        TransactionResultDTO result = createTransactionService.execute(1, creditAtLimit);


        assertThat(result.balance()).isEqualTo(0);
        verify(transactionRepository).save(any(Transaction.class));
    }

}