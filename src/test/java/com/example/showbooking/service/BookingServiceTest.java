package com.example.showbooking.service;

import com.example.showbooking.model.Booking;
import com.example.showbooking.model.Genre;
import com.example.showbooking.model.Show;
import com.example.showbooking.model.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceTest {
    private BookingServiceImpl bookingService;
    private ShowService showService;
    private Show show;
    private TimeSlot timeSlot1;
    private TimeSlot timeSlot2;

    @BeforeEach
    void setUp() {
        showService = Mockito.mock(ShowService.class);
        bookingService = new BookingServiceImpl();
        bookingService.setShowService(showService);

        show = new Show("TMKOC", Genre.COMEDY);
        timeSlot1 = new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 0), 5);
        timeSlot2 = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0), 3);

        show.getAvailableSlots().put(timeSlot1, timeSlot1.getRemainingCapacity());
        show.getAvailableSlots().put(timeSlot2, timeSlot2.getRemainingCapacity());

        when(showService.getShowById(show.getShowId())).thenReturn(show);
    }

    @Test
    void bookTicket_SuccessfulBooking() {
        String result = bookingService.bookTicket("UserA", show.getShowId(), LocalTime.of(9, 0), 2);
        assertTrue(result.startsWith("Booked successfully."));
        assertEquals(3, timeSlot1.getRemainingCapacity());
    }

    @Test
    void bookTicket_NotEnoughTickets() {
        bookingService.bookTicket("UserA", show.getShowId(), LocalTime.of(9, 0), 5);
        String result = bookingService.bookTicket("UserB", show.getShowId(), LocalTime.of(9, 0), 2);
        assertEquals("Not enough tickets available. Adding user to waitlist.", result);
    }

    @Test
    void cancelBooking_Success() {
        String bookingResult = bookingService.bookTicket("UserA", show.getShowId(), LocalTime.of(9, 0), 2);
        String bookingId = bookingResult.split(": ")[1];
        String cancelResult = bookingService.cancelBooking(bookingId);
        assertEquals("Booking canceled.", cancelResult);
        assertEquals(5, timeSlot1.getRemainingCapacity());
    }

    @Test
    void cancelBooking_NonExistentBooking() {
        String result = bookingService.cancelBooking("nonexistentId");
        assertEquals("Booking not found!", result);
    }

    @Test
    void getUserBookings_SingleBooking() {
        bookingService.bookTicket("UserA", show.getShowId(), LocalTime.of(9, 0), 2);
        List<Booking> bookings = bookingService.getUserBookings("UserA");
        assertEquals(1, bookings.size());
        assertEquals("UserA", bookings.get(0).getUserName());
    }

    @Test
    void getUserBookings_NoBookings() {
        List<Booking> bookings = bookingService.getUserBookings("UserB");
        assertTrue(bookings.isEmpty());
    }

    @Test
    void waitlistFunctionality() {
        bookingService.bookTicket("UserA", show.getShowId(), LocalTime.of(9, 0), 5);
        String result = bookingService.bookTicket("UserB", show.getShowId(), LocalTime.of(9, 0), 2);
        assertEquals("Not enough tickets available. Adding user to waitlist.", result);

        List<Booking> userABookings = bookingService.getUserBookings("UserA");
        if (!userABookings.isEmpty()) {
            String bookingId = userABookings.get(0).getBookingId();
            bookingService.cancelBooking(bookingId);
        }

        List<Booking> userBBookings = bookingService.getUserBookings("UserB");
        assertEquals(1, userBBookings.size());
        assertEquals("UserB", userBBookings.get(0).getUserName());
    }

    @Test
    void cancellationPromotesWaitlistedUserWithTheirRequestedTicketCount() {
        String firstBooking = bookingService.bookTicket("UserA", show.getShowId(), LocalTime.of(9, 0), 3);
        bookingService.bookTicket("UserC", show.getShowId(), LocalTime.of(9, 0), 1);
        bookingService.bookTicket("UserB", show.getShowId(), LocalTime.of(9, 0), 2);

        bookingService.cancelBooking(firstBooking.split(": ")[1]);

        List<Booking> promotedBookings = bookingService.getUserBookings("UserB");
        assertEquals(1, promotedBookings.size());
        assertEquals(2, promotedBookings.get(0).getTicketsBooked());
        assertEquals(2, timeSlot1.getRemainingCapacity());
    }
}
