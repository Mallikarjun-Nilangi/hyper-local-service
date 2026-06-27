package com.hyperlocal.payments.service;

import com.hyperlocal.payments.model.Transaction;
import com.hyperlocal.payments.model.TransactionType;
import com.hyperlocal.payments.model.Wallet;
import com.hyperlocal.payments.repository.TransactionRepository;
import com.hyperlocal.payments.repository.WalletRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    public Wallet getOrCreateWallet(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseGet(() -> walletRepository.save(
                        Wallet.builder()
                                .userId(userId)
                                .balance(1000.0) // Seed with 1000 for local testing
                                .build()
                ));
    }

    @Transactional
    public Wallet topUp(Long userId, Double amount) {
        Wallet wallet = getOrCreateWallet(userId);
        wallet.setBalance(wallet.getBalance() + amount);
        Wallet savedWallet = walletRepository.save(wallet);

        transactionRepository.save(Transaction.builder()
                .walletId(savedWallet.getId())
                .amount(amount)
                .type(TransactionType.CREDIT)
                .description("Wallet top-up (simulated card payment)")
                .build());

        return savedWallet;
    }

    @Transactional
    public boolean processPayment(Long customerId, Long providerId, Double amount, Long bookingId) {
        Wallet customerWallet = getOrCreateWallet(customerId);
        if (customerWallet.getBalance() < amount) {
            return false;
        }

        Wallet providerWallet = getOrCreateWallet(providerId);

        // Deduct from customer
        customerWallet.setBalance(customerWallet.getBalance() - amount);
        walletRepository.save(customerWallet);

        transactionRepository.save(Transaction.builder()
                .walletId(customerWallet.getId())
                .amount(amount)
                .type(TransactionType.DEBIT)
                .description("Paid for service booking #" + bookingId)
                .bookingId(bookingId)
                .build());

        // Add to provider
        providerWallet.setBalance(providerWallet.getBalance() + amount);
        walletRepository.save(providerWallet);

        transactionRepository.save(Transaction.builder()
                .walletId(providerWallet.getId())
                .amount(amount)
                .type(TransactionType.CREDIT)
                .description("Earnings for booking #" + bookingId)
                .bookingId(bookingId)
                .build());

        return true;
    }

    public List<Transaction> getTransactions(Long userId) {
        Wallet wallet = getOrCreateWallet(userId);
        return transactionRepository.findByWalletIdOrderByTimestampDesc(wallet.getId());
    }
}
