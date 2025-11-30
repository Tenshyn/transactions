package com.tenshy.transactions.transactions.controller.handlers;

import com.tenshy.transactions.transactions.application.exceptions.InvalidDataInTransactionException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

@RestControllerAdvice
public class TransactionExceptionHandler {

    @ExceptionHandler(InvalidDataInTransactionException.class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    public ResponseEntity<String> handleInvalidDataInTransactionException(
            InvalidDataInTransactionException ex, WebRequest request) {
        return new ResponseEntity<>(ex.getMessage(), HttpStatus.UNPROCESSABLE_CONTENT);
    }

}
