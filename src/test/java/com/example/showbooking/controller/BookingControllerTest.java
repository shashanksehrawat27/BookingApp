package com.example.showbooking.controller;

import com.example.showbooking.model.Booking;
import com.example.showbooking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class BookingControllerTest {

    @InjectMocks
    private BookingController bookingController;

    @Mock
    private BookingService bookingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void bookTicket_ValidInput() {
        String userName = "UserA";
        String showId = "Show1";
        LocalTime time = LocalTime.of(20, 0);
        int tickets = 2;

        when(bookingService.bookTicket(userName, showId, time, tickets)).thenReturn("Booked successfully.");

        ResponseEntity<String> response = bookingController.bookTicket(userName, showId, time, tickets);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booked successfully.", response.getBody());
    }

    @Test
    void bookTicket_InvalidInput() {
        ResponseEntity<String> response = bookingController.bookTicket("", "Show1", LocalTime.of(20, 0), 2);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Invalid input parameters", response.getBody());
    }

    @Test
    void cancelBooking_ValidBookingId() {
        String bookingId = "12345";
        when(bookingService.cancelBooking(bookingId)).thenReturn("Booking canceled.");

        ResponseEntity<String> response = bookingController.cancelBooking(bookingId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Booking canceled.", response.getBody());
    }

    @Test
    void cancelBooking_EmptyBookingId() {
        ResponseEntity<String> response = bookingController.cancelBooking("null");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Booking ID cannot be empty", response.getBody());
    }

    @Test
    void getUserBookings_ValidUser() {
        String userName = "UserA";
        List<Booking> bookings = new ArrayList<>();
        bookings.add(new Booking());

        when(bookingService.getUserBookings(userName)).thenReturn(bookings);

        ResponseEntity<List<Booking>> response = bookingController.getUserBookings(userName);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(bookings, response.getBody());
    }

    @Test
    void getUserBookings_EmptyUserName() {
        ResponseEntity<List<Booking>> response = bookingController.getUserBookings("");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(List.of(), response.getBody()); // Expecting an empty list
    }
}