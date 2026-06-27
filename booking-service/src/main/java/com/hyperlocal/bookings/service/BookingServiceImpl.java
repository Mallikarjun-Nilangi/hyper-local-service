package com.hyperlocal.bookings.service;

import com.hyperlocal.bookings.model.Booking;
import com.hyperlocal.bookings.model.BookingStatus;
import com.hyperlocal.bookings.model.PaymentStatus;
import com.hyperlocal.bookings.model.ServiceCategory;
import com.hyperlocal.bookings.repository.BookingRepository;
import com.hyperlocal.bookings.repository.ServiceCategoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class BookingServiceImpl implements BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingServiceImpl.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private ServiceCategoryRepository serviceCategoryRepository;

    @Autowired
    private EventPublisher eventPublisher;

    @Override
    @Transactional
    public Booking createBooking(Booking booking) {
        log.info("Request to create booking for customer ID: {} with provider ID: {}", booking.getCustomerId(), booking.getProviderId());
        try {
            booking.setStatus(BookingStatus.PENDING);
            booking.setPaymentStatus(PaymentStatus.PENDING);
            
            Booking saved = bookingRepository.save(booking);
            log.info("Booking saved successfully with ID: {}", saved.getId());
            
            // Publish event to Kafka
            String eventMessage = String.format(
                "{\"bookingId\":%d,\"customerId\":%d,\"customerName\":\"%s\",\"providerId\":%d,\"providerName\":\"%s\",\"amount\":%.2f,\"status\":\"%s\",\"paymentStatus\":\"%s\",\"action\":\"CREATE\"}",
                saved.getId(), saved.getCustomerId(), saved.getCustomerName(), saved.getProviderId(), 
                saved.getProviderName(), saved.getAmount(), saved.getStatus(), saved.getPaymentStatus()
            );
            eventPublisher.publishEvent("booking-events", eventMessage);
            
            return saved;
        } catch (Exception e) {
            log.error("Failed to create booking: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<Booking> getCustomerBookings(Long customerId) {
        log.info("Request to get bookings for customer ID: {}", customerId);
        return bookingRepository.findByCustomerId(customerId);
    }

    @Override
    public List<Booking> getProviderBookings(Long providerId) {
        log.info("Request to get bookings for provider ID: {}", providerId);
        return bookingRepository.findByProviderId(providerId);
    }

    @Override
    public Booking getBookingById(Long id) {
        log.info("Request to get booking details for ID: {}", id);
        return bookingRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with ID: " + id));
    }

    @Override
    @Transactional
    public Booking updateBookingStatus(Long id, BookingStatus status) {
        log.info("Request to update booking ID: {} status to: {}", id, status);
        try {
            Booking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException("Booking not found with ID: " + id));
            
            booking.setStatus(status);
            if (status == BookingStatus.COMPLETED && booking.getPaymentStatus() == PaymentStatus.PENDING) {
                booking.setPaymentStatus(PaymentStatus.PAID);
            }
            
            Booking saved = bookingRepository.save(booking);
            log.info("Successfully updated status in database for booking ID: {}", id);
            
            // Publish event to Kafka
            String eventMessage = String.format(
                "{\"bookingId\":%d,\"customerId\":%d,\"customerName\":\"%s\",\"providerId\":%d,\"providerName\":\"%s\",\"amount\":%.2f,\"status\":\"%s\",\"paymentStatus\":\"%s\",\"action\":\"UPDATE\"}",
                saved.getId(), saved.getCustomerId(), saved.getCustomerName(), saved.getProviderId(), 
                saved.getProviderName(), saved.getAmount(), saved.getStatus(), saved.getPaymentStatus()
            );
            eventPublisher.publishEvent("booking-events", eventMessage);
            
            return saved;
        } catch (Exception e) {
            log.error("Failed to update status for booking ID: {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @Transactional
    public Booking updatePaymentStatus(Long id, PaymentStatus status) {
        log.info("Request to update payment status of booking ID: {} to: {}", id, status);
        try {
            Booking booking = bookingRepository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException("Booking not found with ID: " + id));
            
            booking.setPaymentStatus(status);
            Booking saved = bookingRepository.save(booking);
            log.info("Successfully updated payment status in database for booking ID: {}", id);
            
            // Publish event to Kafka
            String eventMessage = String.format(
                "{\"bookingId\":%d,\"customerId\":%d,\"customerName\":\"%s\",\"providerId\":%d,\"providerName\":\"%s\",\"amount\":%.2f,\"status\":\"%s\",\"paymentStatus\":\"%s\",\"action\":\"PAYMENT_UPDATE\"}",
                saved.getId(), saved.getCustomerId(), saved.getCustomerName(), saved.getProviderId(), 
                saved.getProviderName(), saved.getAmount(), saved.getStatus(), saved.getPaymentStatus()
            );
            eventPublisher.publishEvent("payment-events", eventMessage);
            
            return saved;
        } catch (Exception e) {
            log.error("Failed to update payment status for booking ID: {}: {}", id, e.getMessage(), e);
            throw e;
        }
    }

    @Override
    public List<ServiceCategory> getAllCategories() {
        log.info("Request to get all service categories");
        return serviceCategoryRepository.findAll();
    }

    @Override
    @Transactional
    public ServiceCategory createCategory(ServiceCategory category) {
        log.info("Request to create service category: {}", category.getName());
        try {
            if (serviceCategoryRepository.findByName(category.getName()).isPresent()) {
                log.warn("Service category already exists: {}", category.getName());
                throw new IllegalArgumentException("Category already exists: " + category.getName());
            }
            return serviceCategoryRepository.save(category);
        } catch (Exception e) {
            log.error("Failed to create service category: {}", e.getMessage(), e);
            throw e;
        }
    }
}
