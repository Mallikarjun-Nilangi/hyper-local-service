package com.hyperlocal.payments.model;

import jakarta.persistence.*;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", unique = true, nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double balance;

    // Constructors
    public Wallet() {}

    public Wallet(Long id, Long userId, Double balance) {
        this.id = id;
        this.userId = userId;
        this.balance = balance;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Double getBalance() { return balance; }
    public void setBalance(Double balance) { this.balance = balance; }

    // Static Builder Class
    public static WalletBuilder builder() {
        return new WalletBuilder();
    }

    public static class WalletBuilder {
        private Long id;
        private Long userId;
        private Double balance;

        public WalletBuilder id(Long id) { this.id = id; return this; }
        public WalletBuilder userId(Long userId) { this.userId = userId; return this; }
        public WalletBuilder balance(Double balance) { this.balance = balance; return this; }

        public Wallet build() {
            return new Wallet(id, userId, balance);
        }
    }
}
