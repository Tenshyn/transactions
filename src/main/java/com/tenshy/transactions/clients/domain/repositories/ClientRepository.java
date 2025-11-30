package com.tenshy.transactions.clients.domain.repositories;

import com.tenshy.transactions.clients.domain.models.Client;
import com.tenshy.transactions.transactions.domain.models.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, Integer> {

    @Query(value = "SELECT balance FROM client WHERE id = :id", nativeQuery = true)
    Integer findBalanceById(@Param("id") int id);

    @Modifying
    @Query("UPDATE Client c SET c.balance = :balance WHERE c.id = :id")
    void updateBalance(@Param("id") int id, @Param("balance") int balance);

}
