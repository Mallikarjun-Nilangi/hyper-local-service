package com.hyperlocal.bookings.repository;

import com.hyperlocal.bookings.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerId(Long customerId);
    List<Booking> findByProviderId(Long providerId);
}
