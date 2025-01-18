package com.example.showbooking.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
@Getter
@Setter
public class SlotDTO {
    private String showId;
    private LocalTime startTime;
    private LocalTime endTime;
    private int capacity;

    // Constructor
}
