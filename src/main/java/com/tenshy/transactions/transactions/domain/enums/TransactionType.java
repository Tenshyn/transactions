package com.tenshy.transactions.transactions.domain.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.tenshy.transactions.transactions.application.exceptions.InvalidDataInTransactionException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import static java.util.Objects.isNull;

@Getter
@AllArgsConstructor
public enum TransactionType {

    c(0), d(1);

    private int typeInt;

    public static TransactionType from(Integer type) {
        if(isNull(type)) return null;

        for (TransactionType s : TransactionType.values()) {
            if (s.typeInt == type) {
                return s;
            }
        }
        throw new InvalidDataInTransactionException("No enum constant with value: " + type);
    }

    @JsonCreator
    public static TransactionType fromString(String text) {
        for (TransactionType s : TransactionType.values()) {
            if (s.name().equalsIgnoreCase(text)) {
                return s;
            }
        }
        throw new InvalidDataInTransactionException("No enum constant with text: " + text);
    }

}
