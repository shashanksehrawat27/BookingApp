package com.example.showbooking.model;

import lombok.*;

import java.util.UUID;
@Getter
@Setter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Booking {
    private String bookingId;
    private String userName;
    private Show show;
    private TimeSlot timeSlot;
    private int ticketsBooked;

    public Booking(String userName, Show show, TimeSlot timeSlot, int ticketsBooked) {
        this.bookingId = UUID.randomUUID().toString();
        this.userName = userName;
        this.show = show;
        this.timeSlot = timeSlot;
        this.ticketsBooked = ticketsBooked;
    }

}