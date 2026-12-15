package com.example.showbooking.model;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedList;
import java.util.Queue;

@Getter
@Setter
public class Waitlist {
    private Queue<WaitlistEntry> entries = new LinkedList<>();

    public void addToWaitlist(String userName, int ticketsRequested) {
        entries.add(new WaitlistEntry(userName, ticketsRequested));
    }

    public WaitlistEntry peek() {
        return entries.peek();
    }

    public WaitlistEntry poll() {
        return entries.poll();
    }
}
