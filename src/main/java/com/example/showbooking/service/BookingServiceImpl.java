package com.example.showbooking.service;

import com.example.showbooking.model.Booking;
import com.example.showbooking.model.Show;
import com.example.showbooking.model.TimeSlot;
import com.example.showbooking.model.Waitlist;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BookingServiceImpl implements BookingService {
    private Map<String, Booking> bookings = new HashMap<>();
    private Map<String, Waitlist> waitlists = new HashMap<>();

    @Autowired
    private ShowService showService;

    public void setShowService(ShowService showService) {
        this.showService = showService;
    }

    @Override
    public synchronized String bookTicket(String userName, String showId, LocalTime time, int tickets) {
        if (userName == null || userName.isBlank() || showId == null || showId.isBlank()
                || time == null || tickets <= 0) {
            return "Invalid booking details.";
        }
        Show show = showService.getShowById(showId);
        if (show == null) {
            return "Show not found!";
        }
        for (TimeSlot slot : show.getAvailableSlots().keySet()) {
            if (slot.getStartTime().equals(time)) {
                if (tickets > slot.getRemainingCapacity()) {
                    addWaitlist(userName, showId, time, tickets);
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
    public synchronized String cancelBooking(String bookingId) {
        if (bookingId == null || bookingId.isBlank()) {
            return "Booking not found!";
        }
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            return "Booking not found!";
        }
        TimeSlot slot = booking.getTimeSlot();
        slot.setRemainingCapacity(slot.getRemainingCapacity() + booking.getTicketsBooked());
        bookings.remove(bookingId);
        promoteWaitlist(booking.getShow(), slot);
        return "Booking canceled.";
    }

    private void addWaitlist(String userName, String showId, LocalTime time, int tickets) {
        Waitlist waitlist = waitlists.computeIfAbsent(showId + time.toString(), k -> new Waitlist());
        waitlist.addToWaitlist(userName, tickets);
    }

    private void promoteWaitlist(Show show, TimeSlot slot) {
        Waitlist waitlist = waitlists.get(show.getShowId() + slot.getStartTime());
        while (waitlist != null) {
            com.example.showbooking.model.WaitlistEntry next = waitlist.peek();
            if (next == null || next.ticketsRequested() > slot.getRemainingCapacity()) {
                return;
            }
            waitlist.poll();
            slot.setRemainingCapacity(slot.getRemainingCapacity() - next.ticketsRequested());
            Booking promoted = new Booking(next.userName(), show, slot, next.ticketsRequested());
            bookings.put(promoted.getBookingId(), promoted);
        }
    }

    @Override
    public synchronized List<Booking> getUserBookings(String userName) {
        return bookings.values().stream()
                .filter(booking -> booking.getUserName().equals(userName))
                .collect(Collectors.toList());
    }
}
