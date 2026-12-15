package com.example.showbooking.controller;

import com.example.showbooking.model.Booking;
import com.example.showbooking.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:5500")
public class BookingController {
    @Autowired
    private BookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<String> bookTicket(@RequestParam String userName, @RequestParam String showId,
                                             @RequestParam LocalTime time, @RequestParam int tickets) {
        if (userName == null || userName.isBlank() || showId == null || showId.isBlank() || time == null || tickets <= 0) {
            return ResponseEntity.badRequest().body("Invalid input parameters");
        }

        String response = bookingService.bookTicket(userName, showId, time, tickets);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel")
    public ResponseEntity<String> cancelBooking(@RequestParam String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return ResponseEntity.badRequest().body("Booking ID cannot be empty");
        }

        String response = bookingService.cancelBooking(bookingId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userName}")
    public ResponseEntity<List<Booking>> getUserBookings(@PathVariable String userName) {
        if (userName == null || userName.isBlank()) {
            return ResponseEntity.badRequest().body(List.of());
        }

        List<Booking> bookings = bookingService.getUserBookings(userName);
        return ResponseEntity.ok(bookings);
    }
}
