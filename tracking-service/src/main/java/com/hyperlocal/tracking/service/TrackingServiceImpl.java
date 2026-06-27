package com.hyperlocal.tracking.service;

import com.hyperlocal.tracking.model.BookingTracking;
import com.hyperlocal.tracking.model.TrackingStatus;
import com.hyperlocal.tracking.repository.BookingTrackingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class TrackingServiceImpl implements TrackingService {

    private static final Logger log = LoggerFactory.getLogger(TrackingServiceImpl.class);

    @Autowired
    private BookingTrackingRepository bookingTrackingRepository;

    @Override
    @Transactional
    public BookingTracking getBookingTracking(Long bookingId) {
        log.info("Request to query tracking state for booking ID: {}", bookingId);
        BookingTracking tracking = bookingTrackingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Tracking details not found for booking ID: " + bookingId));

        // SIMULATION: If state is IN_TRANSIT, automatically increment progress
        if (tracking.getStatus() == TrackingStatus.IN_TRANSIT) {
            int newProgress = tracking.getProgress() + 20;
            log.info("Simulating provider transit for booking ID: {}. Advancing progress to {}%", bookingId, newProgress);
            
            if (newProgress >= 100) {
                newProgress = 100;
                tracking.setStatus(TrackingStatus.ARRIVED);
                tracking.setCurrentLatitude(tracking.getDestinationLatitude());
                tracking.setCurrentLongitude(tracking.getDestinationLongitude());
                log.info("Simulated provider has ARRIVED at destination.");
            } else {
                double ratio = newProgress / 100.0;
                double simLat = tracking.getStartLatitude() + (tracking.getDestinationLatitude() - tracking.getStartLatitude()) * ratio;
                double simLon = tracking.getStartLongitude() + (tracking.getDestinationLongitude() - tracking.getStartLongitude()) * ratio;
                tracking.setCurrentLatitude(simLat);
                tracking.setCurrentLongitude(simLon);
                log.info("Simulated provider coordinates updated to: ({}, {})", simLat, simLon);
            }
            tracking.setProgress(newProgress);
            return bookingTrackingRepository.save(tracking);
        }

        return tracking;
    }

    @Override
    @Transactional
    public BookingTracking startTracking(Long bookingId, Long providerId, Long customerId, 
                                         double startLat, double startLon, double destLat, double destLon) {
        log.info("Request to start tracking for booking ID: {} (Cust ID: {} -> Prov ID: {})", bookingId, customerId, providerId);
        Optional<BookingTracking> existing = bookingTrackingRepository.findByBookingId(bookingId);
        if (existing.isPresent()) {
            log.info("Tracking record already exists for booking ID: {}. Returning existing entry.", bookingId);
            return existing.get();
        }

        BookingTracking tracking = BookingTracking.builder()
                .bookingId(bookingId)
                .providerId(providerId)
                .customerId(customerId)
                .status(TrackingStatus.PENDING)
                .startLatitude(startLat)
                .startLongitude(startLon)
                .currentLatitude(startLat)
                .currentLongitude(startLon)
                .destinationLatitude(destLat)
                .destinationLongitude(destLon)
                .progress(0)
                .build();

        BookingTracking saved = bookingTrackingRepository.save(tracking);
        log.info("Tracking details saved successfully for booking ID: {}", bookingId);
        return saved;
    }

    @Override
    @Transactional
    public BookingTracking updateStatus(Long bookingId, TrackingStatus status) {
        log.info("Request to update tracking status to: {} for booking ID: {}", status, bookingId);
        BookingTracking tracking = bookingTrackingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Tracking details not found for booking ID: " + bookingId));

        tracking.setStatus(status);
        if (status == TrackingStatus.ARRIVED || status == TrackingStatus.COMPLETED) {
            tracking.setProgress(100);
            tracking.setCurrentLatitude(tracking.getDestinationLatitude());
            tracking.setCurrentLongitude(tracking.getDestinationLongitude());
        } else if (status == TrackingStatus.IN_TRANSIT && tracking.getProgress() == 0) {
            tracking.setProgress(10);
        }

        BookingTracking saved = bookingTrackingRepository.save(tracking);
        log.info("Tracking status successfully updated in database.");
        return saved;
    }
}
