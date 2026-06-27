package com.hyperlocal.tracking.repository;

import com.hyperlocal.tracking.model.BookingTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface BookingTrackingRepository extends JpaRepository<BookingTracking, Long> {
    Optional<BookingTracking> findByBookingId(Long bookingId);
}
