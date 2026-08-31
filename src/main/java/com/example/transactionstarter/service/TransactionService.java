package com.example.transactionstarter.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.transactionstarter.dto.CreateTransactionRequest;
import com.example.transactionstarter.dto.UpdateStatusRequest;
import com.example.transactionstarter.entity.Transaction;
import com.example.transactionstarter.enums.TransactionStatus;
import com.example.transactionstarter.repository.TransactionRepository;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Transaction createTransaction(CreateTransactionRequest request) {

        if (transactionRepository.existsById(request.getTransactionId())) {
            throw new RuntimeException("Transaction already exists");
        }

        Transaction transaction = new Transaction();

        transaction.setTransactionId(request.getTransactionId());
        transaction.setCustomerId(request.getCustomerId());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(request.getCurrency());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setTransactionStatus(TransactionStatus.PENDING.name());

        return transactionRepository.save(transaction);
    }

    public Transaction getTransaction(String transactionId) {
        return transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
    }

    public List<Transaction> getTransactionsByCustomer(String customerId) {
        return transactionRepository.findByCustomerId(customerId);
    }

    public Transaction updateStatus(
            String transactionId,
            UpdateStatusRequest request) {

        Transaction transaction = getTransaction(transactionId);

        TransactionStatus newStatus;

        try {
            newStatus = TransactionStatus.valueOf(
                    request.getStatus().toUpperCase()
            );
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid transaction status");
        }

        transaction.setTransactionStatus(newStatus.name());

        return transactionRepository.save(transaction);
    }

    public void deleteTransaction(String transactionId) {

        if (!transactionRepository.existsById(transactionId)) {
            throw new RuntimeException("Transaction not found");
        }

        transactionRepository.deleteById(transactionId);
    }
}
