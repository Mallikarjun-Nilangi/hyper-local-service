package com.hyperlocal.payments.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "wallet_id", nullable = false)
    private Long walletId;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    private String description;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }

    // Constructors
    public Transaction() {}

    public Transaction(Long id, Long walletId, Double amount, TransactionType type, String description,
                       Long bookingId, LocalDateTime timestamp) {
        this.id = id;
        this.walletId = walletId;
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.bookingId = bookingId;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getWalletId() { return walletId; }
    public void setWalletId(Long walletId) { this.walletId = walletId; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    // Static Builder Class
    public static TransactionBuilder builder() {
        return new TransactionBuilder();
    }

    public static class TransactionBuilder {
        private Long id;
        private Long walletId;
        private Double amount;
        private TransactionType type;
        private String description;
        private Long bookingId;
        private LocalDateTime timestamp;

        public TransactionBuilder id(Long id) { this.id = id; return this; }
        public TransactionBuilder walletId(Long walletId) { this.walletId = walletId; return this; }
        public TransactionBuilder amount(Double amount) { this.amount = amount; return this; }
        public TransactionBuilder type(TransactionType type) { this.type = type; return this; }
        public TransactionBuilder description(String description) { this.description = description; return this; }
        public TransactionBuilder bookingId(Long bookingId) { this.bookingId = bookingId; return this; }
        public TransactionBuilder timestamp(LocalDateTime timestamp) { this.timestamp = timestamp; return this; }

        public Transaction build() {
            return new Transaction(id, walletId, amount, type, description, bookingId, timestamp);
        }
    }
}
