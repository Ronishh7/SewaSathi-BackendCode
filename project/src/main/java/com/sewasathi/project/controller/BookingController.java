package com.sewasathi.project.controller;

import com.sewasathi.project.dto.BookingRequest;
import com.sewasathi.project.model.Booking;
import com.sewasathi.project.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;

    // CREATE BOOKING
    @PostMapping
    public ResponseEntity<Booking> createBooking(@RequestBody BookingRequest request,
                                                 Authentication authentication) {

        String username = authentication.getName();
        return ResponseEntity.ok(
                bookingService.createBooking(request, username)
        );
    }

    // GET MY BOOKINGS
    @GetMapping("/my")
    public ResponseEntity<List<Booking>> getMyBookings(Authentication authentication) {

        String username = authentication.getName();
        return ResponseEntity.ok(
                bookingService.getUserBookings(username)
        );
    }

    // GET ALL BOOKINGS
    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    // GET BOOKING BY ID
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    // DELETE BOOKING
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        bookingService.deleteBooking(id);
        return ResponseEntity.ok("Booking deleted successfully");
    }

    // UPDATE STATUS
    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateStatus(@PathVariable Long id,
                                                @RequestParam String status) {
        return ResponseEntity.ok(bookingService.updateStatus(id, status));
    }
}