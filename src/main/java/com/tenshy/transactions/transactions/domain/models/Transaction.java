package com.tenshy.transactions.transactions.domain.models;

import com.tenshy.transactions.transactions.application.exceptions.InvalidDataInTransactionException;
import com.tenshy.transactions.transactions.domain.enums.TransactionType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

import static java.util.Objects.nonNull;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Transaction {

    @Id
    @GeneratedValue(generator = "uuid4")
    @Column(columnDefinition = "UUID")
    private UUID id;
    private int value;
    private int type;
    @Column(name = "created_at")
    private ZonedDateTime createdAt = ZonedDateTime.now();
    private String description;

    @Column(name = "client_id", nullable = false)
    private int clientId;

    public TransactionType getType() {
        return TransactionType.from(type);
    }

    public static Transaction from(int clientId, int value, TransactionType type, String description) {
        if(value < 0) throw new InvalidDataInTransactionException("Invalid value");

        if(nonNull(description) && description.length() > 10) throw new InvalidDataInTransactionException("Description too long");

        return new Transaction(null, value, type.getTypeInt(), ZonedDateTime.now(), description, clientId);
    }

}
