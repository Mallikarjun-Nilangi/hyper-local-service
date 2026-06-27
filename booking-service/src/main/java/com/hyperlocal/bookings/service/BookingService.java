package com.hyperlocal.bookings.service;

import com.hyperlocal.bookings.model.Booking;
import com.hyperlocal.bookings.model.BookingStatus;
import com.hyperlocal.bookings.model.PaymentStatus;
import com.hyperlocal.bookings.model.ServiceCategory;
import java.util.List;

public interface BookingService {
    Booking createBooking(Booking booking);
    List<Booking> getCustomerBookings(Long customerId);
    List<Booking> getProviderBookings(Long providerId);
    Booking getBookingById(Long id);
    Booking updateBookingStatus(Long id, BookingStatus status);
    Booking updatePaymentStatus(Long id, PaymentStatus status);

    List<ServiceCategory> getAllCategories();
    ServiceCategory createCategory(ServiceCategory category);
}
