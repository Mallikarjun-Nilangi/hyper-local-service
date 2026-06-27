package com.hyperlocal.tracking.service;

import com.hyperlocal.tracking.model.BookingTracking;
import com.hyperlocal.tracking.model.TrackingStatus;

public interface TrackingService {
    BookingTracking getBookingTracking(Long bookingId);
    BookingTracking startTracking(Long bookingId, Long providerId, Long customerId, 
                                  double startLat, double startLon, double destLat, double destLon);
    BookingTracking updateStatus(Long bookingId, TrackingStatus status);
}
