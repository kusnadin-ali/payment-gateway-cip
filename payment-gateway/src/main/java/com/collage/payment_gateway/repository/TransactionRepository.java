package com.collage.payment_gateway.repository;

import com.collage.payment_gateway.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, String> {

    Optional<Transaction> findByOrderId(String orderId);

    boolean existsByOrderId(String orderId);
}
