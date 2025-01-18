package com.example.showbooking.service;

import com.example.showbooking.model.Booking;
import com.example.showbooking.model.Show;
import com.example.showbooking.model.TimeSlot;
import com.example.showbooking.model.Waitlist;
import lombok.Getter;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@Setter
@Service
public class BookingServiceImpl implements BookingService {
    private Map<String, Booking> bookings = new HashMap<>();
    private Map<String, Waitlist> waitlists = new HashMap<>();

    @Autowired
    private ShowService showService;

    @Override
    public String bookTicket(String userName, String showId, LocalTime time, int tickets) {

        Show show = showService.getShowById(showId);
        if (show == null) {
            return "Show not found!";
        }
        for (TimeSlot slot : show.getAvailableSlots().keySet()) {
            if (slot.getStartTime().equals(time)) {
                if (tickets > slot.getRemainingCapacity()) {
                    addWaitlist(userName, showId, time);
                    return "Not enough tickets available. Adding user to waitlist.";
                } else {
                    slot.setRemainingCapacity(slot.getRemainingCapacity() - tickets);
                    Booking booking = new Booking(userName, show, slot, tickets);
                    bookings.put(booking.getBookingId(), booking);
                    return "Booked successfully. Booking id: " + booking.getBookingId();
                }
            }
        }
        return "Slot not found!";
    }

    @Override
    public String cancelBooking(String bookingId) {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            return "Booking not found!";
        }
        TimeSlot slot = booking.getTimeSlot();
        slot.setRemainingCapacity(slot.getRemainingCapacity() + booking.getTicketsBooked());
        String nextUser = getNextWaitlistedUser(booking.getShow().getShowId(), slot.getStartTime());
        if (nextUser != null) {
            bookTicket(nextUser, booking.getShow().getShowId(), slot.getStartTime(), booking.getTicketsBooked());
        }
        bookings.remove(bookingId);
        return "Booking canceled.";
    }

    private void addWaitlist(String userName, String showId, LocalTime time) {
        Waitlist waitlist = waitlists.computeIfAbsent(showId + time.toString(), k -> new Waitlist());
        waitlist.addToWaitlist(userName);
    }

    private String getNextWaitlistedUser(String showId, LocalTime time) {
        Waitlist waitlist = waitlists.get(showId + time.toString());
        if (waitlist != null) {
            return waitlist.getFirstInWaitlist();
        }
        return null;
    }

    @Override
    public List<Booking> getUserBookings(String userName) {
        return bookings.values().stream()
                .filter(booking -> booking.getUserName().equals(userName))
                .collect(Collectors.toList());
    }
}