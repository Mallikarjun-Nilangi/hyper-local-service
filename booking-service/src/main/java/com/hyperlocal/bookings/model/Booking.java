package com.hyperlocal.bookings.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "provider_id", nullable = false)
    private Long providerId;

    @Column(name = "provider_name")
    private String providerName;

    @Column(name = "service_category", nullable = false)
    private String serviceCategory;

    @Column(name = "scheduled_time", nullable = false)
    private String scheduledTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false, length = 500)
    private String address;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // Constructors
    public Booking() {}

    public Booking(Long id, Long customerId, String customerName, Long providerId, String providerName,
                   String serviceCategory, String scheduledTime, BookingStatus status, Double amount,
                   String address, PaymentStatus paymentStatus, LocalDateTime createdAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.providerId = providerId;
        this.providerName = providerName;
        this.serviceCategory = serviceCategory;
        this.scheduledTime = scheduledTime;
        this.status = status;
        this.amount = amount;
        this.address = address;
        this.paymentStatus = paymentStatus;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }

    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getServiceCategory() { return serviceCategory; }
    public void setServiceCategory(String serviceCategory) { this.serviceCategory = serviceCategory; }

    public String getScheduledTime() { return scheduledTime; }
    public void setScheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    // Static Builder Class
    public static BookingBuilder builder() {
        return new BookingBuilder();
    }

    public static class BookingBuilder {
        private Long id;
        private Long customerId;
        private String customerName;
        private Long providerId;
        private String providerName;
        private String serviceCategory;
        private String scheduledTime;
        private BookingStatus status;
        private Double amount;
        private String address;
        private PaymentStatus paymentStatus;
        private LocalDateTime createdAt;

        public BookingBuilder id(Long id) { this.id = id; return this; }
        public BookingBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public BookingBuilder customerName(String customerName) { this.customerName = customerName; return this; }
        public BookingBuilder providerId(Long providerId) { this.providerId = providerId; return this; }
        public BookingBuilder providerName(String providerName) { this.providerName = providerName; return this; }
        public BookingBuilder serviceCategory(String serviceCategory) { this.serviceCategory = serviceCategory; return this; }
        public BookingBuilder scheduledTime(String scheduledTime) { this.scheduledTime = scheduledTime; return this; }
        public BookingBuilder status(BookingStatus status) { this.status = status; return this; }
        public BookingBuilder amount(Double amount) { this.amount = amount; return this; }
        public BookingBuilder address(String address) { this.address = address; return this; }
        public BookingBuilder paymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; return this; }
        public BookingBuilder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public Booking build() {
            return new Booking(id, customerId, customerName, providerId, providerName, serviceCategory,
                    scheduledTime, status, amount, address, paymentStatus, createdAt);
        }
    }
}
