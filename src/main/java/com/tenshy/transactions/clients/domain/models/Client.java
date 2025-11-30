package com.tenshy.transactions.clients.domain.models;

import com.tenshy.transactions.clients.application.exceptions.InconsistentBalanceException;
import com.tenshy.transactions.transactions.domain.enums.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class Client {

    @Id
    @Column(columnDefinition = "int")
    private Integer id;
    @Column(name = "client_limit")
    private int limit;
    private int balance;

    public void setLimit(int newLimit) {
        if(newLimit < 0) newLimit = newLimit * -1;

        limit = newLimit;
    }

    private int credit(int value) {
        balance += value;
        return balance;
    }

    private int debit(int value) {
        if ((this.getBalance() - value) < this.getLimit() * -1) {
            throw new InconsistentBalanceException(this.getId(), this.getLimit());
        }

        balance -= value;
        return balance;
    }

    public void newTransaction(TransactionType type, int value) {
        switch (type) {
            case TransactionType.c: {
                credit(value);
                break;
            }
            case TransactionType.d: {
                debit(value);
                break;
            }
        }

    }

}
