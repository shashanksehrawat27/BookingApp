package com.example.showbooking.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalTime;
@Getter
@Setter
public class TimeSlot {
    private LocalTime startTime;
    private LocalTime endTime;
    private int maxCapacity;
    private int remainingCapacity;

    public TimeSlot(LocalTime startTime, LocalTime endTime, int maxCapacity) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.maxCapacity = maxCapacity;
        this.remainingCapacity = maxCapacity;
    }

}