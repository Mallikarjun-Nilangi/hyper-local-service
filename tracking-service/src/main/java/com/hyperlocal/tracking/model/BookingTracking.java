package com.hyperlocal.tracking.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "booking_tracking")
public class BookingTracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false, unique = true)
    private Long bookingId;

    @Column(name = "provider_id", nullable = false)
    private Long providerId;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TrackingStatus status;

    @Column(name = "current_latitude")
    private Double currentLatitude;

    @Column(name = "current_longitude")
    private Double currentLongitude;

    @Column(name = "start_latitude")
    private Double startLatitude;

    @Column(name = "start_longitude")
    private Double startLongitude;

    @Column(name = "destination_latitude")
    private Double destinationLatitude;

    @Column(name = "destination_longitude")
    private Double destinationLongitude;

    @Column(nullable = false)
    private Integer progress; // percentage (0 to 100)

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public BookingTracking() {}

    public BookingTracking(Long id, Long bookingId, Long providerId, Long customerId, TrackingStatus status,
                           Double currentLatitude, Double currentLongitude, Double startLatitude, Double startLongitude,
                           Double destinationLatitude, Double destinationLongitude, Integer progress, LocalDateTime updatedAt) {
        this.id = id;
        this.bookingId = bookingId;
        this.providerId = providerId;
        this.customerId = customerId;
        this.status = status;
        this.currentLatitude = currentLatitude;
        this.currentLongitude = currentLongitude;
        this.startLatitude = startLatitude;
        this.startLongitude = startLongitude;
        this.destinationLatitude = destinationLatitude;
        this.destinationLongitude = destinationLongitude;
        this.progress = progress;
        this.updatedAt = updatedAt;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public Long getProviderId() { return providerId; }
    public void setProviderId(Long providerId) { this.providerId = providerId; }

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }

    public TrackingStatus getStatus() { return status; }
    public void setStatus(TrackingStatus status) { this.status = status; }

    public Double getCurrentLatitude() { return currentLatitude; }
    public void setCurrentLatitude(Double currentLatitude) { this.currentLatitude = currentLatitude; }

    public Double getCurrentLongitude() { return currentLongitude; }
    public void setCurrentLongitude(Double currentLongitude) { this.currentLongitude = currentLongitude; }

    public Double getStartLatitude() { return startLatitude; }
    public void setStartLatitude(Double startLatitude) { this.startLatitude = startLatitude; }

    public Double getStartLongitude() { return startLongitude; }
    public void setStartLongitude(Double startLongitude) { this.startLongitude = startLongitude; }

    public Double getDestinationLatitude() { return destinationLatitude; }
    public void setDestinationLatitude(Double destinationLatitude) { this.destinationLatitude = destinationLatitude; }

    public Double getDestinationLongitude() { return destinationLongitude; }
    public void setDestinationLongitude(Double destinationLongitude) { this.destinationLongitude = destinationLongitude; }

    public Integer getProgress() { return progress; }
    public void setProgress(Integer progress) { this.progress = progress; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Static Builder Class
    public static BookingTrackingBuilder builder() {
        return new BookingTrackingBuilder();
    }

    public static class BookingTrackingBuilder {
        private Long id;
        private Long bookingId;
        private Long providerId;
        private Long customerId;
        private TrackingStatus status;
        private Double currentLatitude;
        private Double currentLongitude;
        private Double startLatitude;
        private Double startLongitude;
        private Double destinationLatitude;
        private Double destinationLongitude;
        private Integer progress;
        private LocalDateTime updatedAt;

        public BookingTrackingBuilder id(Long id) { this.id = id; return this; }
        public BookingTrackingBuilder bookingId(Long bookingId) { this.bookingId = bookingId; return this; }
        public BookingTrackingBuilder providerId(Long providerId) { this.providerId = providerId; return this; }
        public BookingTrackingBuilder customerId(Long customerId) { this.customerId = customerId; return this; }
        public BookingTrackingBuilder status(TrackingStatus status) { this.status = status; return this; }
        public BookingTrackingBuilder currentLatitude(Double currentLatitude) { this.currentLatitude = currentLatitude; return this; }
        public BookingTrackingBuilder currentLongitude(Double currentLongitude) { this.currentLongitude = currentLongitude; return this; }
        public BookingTrackingBuilder startLatitude(Double startLatitude) { this.startLatitude = startLatitude; return this; }
        public BookingTrackingBuilder startLongitude(Double startLongitude) { this.startLongitude = startLongitude; return this; }
        public BookingTrackingBuilder destinationLatitude(Double destinationLatitude) { this.destinationLatitude = destinationLatitude; return this; }
        public BookingTrackingBuilder destinationLongitude(Double destinationLongitude) { this.destinationLongitude = destinationLongitude; return this; }
        public BookingTrackingBuilder progress(Integer progress) { this.progress = progress; return this; }
        public BookingTrackingBuilder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }

        public BookingTracking build() {
            return new BookingTracking(id, bookingId, providerId, customerId, status, currentLatitude,
                    currentLongitude, startLatitude, startLongitude, destinationLatitude, destinationLongitude,
                    progress, updatedAt);
        }
    }
}
