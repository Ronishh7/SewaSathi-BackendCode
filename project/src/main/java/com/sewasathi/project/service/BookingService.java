package com.sewasathi.project.service;

import com.sewasathi.project.dto.BookingRequest;
import com.sewasathi.project.model.Booking;
import com.sewasathi.project.model.Review;
import com.sewasathi.project.model.Sewa;
import com.sewasathi.project.model.User;
import com.sewasathi.project.repository.BookingRepository;
import com.sewasathi.project.repository.ServiceRepository;
import com.sewasathi.project.repository.UserRepository;
import com.sewasathi.project.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;
    private final UserRepository userRepository;

    // CREATE BOOKING
    public Booking createBooking(BookingRequest request, String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Sewa service = serviceRepository.findById(request.serviceId())
                .orElseThrow(() -> new RuntimeException("Service not found"));

        Booking booking = Booking.builder()
                .user(user)
                .service(service)
                .bookingDate(request.bookingDate())
                .bookingTime(request.bookingTime())
                .address(request.address())
                .status("PENDING")
                .build();

        return bookingRepository.save(booking);
    }

    // GET USER BOOKINGS
    public List<Booking> getUserBookings(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return bookingRepository.findByUser(user);
    }

    // ✅ DELETE BOOKING (ADDED)
    public void deleteBooking(Long id) {
        bookingRepository.deleteById(id);
    }

    // ✅ GET ALL BOOKINGS (OPTIONAL ADDED)
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // GET BOOKING BY ID
    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
    }

    // ✅ UPDATE STATUS (ADDED)
    public Booking updateStatus(Long id, String status) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));

        booking.setStatus(status);
        return bookingRepository.save(booking);
    }

    // EXISTING (no change)
    public ApiResponse<?> addReview(Long bookingId, Review review, String name) {
        return null;
    }
}