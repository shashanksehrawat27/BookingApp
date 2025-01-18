package com.example.showbooking.model;

import lombok.Getter;
import lombok.Setter;

import java.util.HashMap;
import java.util.Map;

@Getter
@Setter
public class Show {
    private String showId;
    private Genre genre;
    private Map<TimeSlot, Integer> availableSlots;
    // private value for avgRating //number of rating
    public Show(String showId, Genre genre) {
        this.showId = showId;
        this.genre = genre;
        this.availableSlots = new HashMap<>();
    }

}