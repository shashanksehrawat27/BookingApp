package com.example.showbooking.service;

import com.example.showbooking.model.Booking;

import java.time.LocalTime;
import java.util.List;

public interface BookingService {
    String bookTicket(String userName, String showId, LocalTime time, int tickets);
    String cancelBooking(String bookingId);
    List<Booking> getUserBookings(String userName);
}