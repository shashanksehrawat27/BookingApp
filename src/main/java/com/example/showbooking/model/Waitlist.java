package com.example.showbooking.model;

import lombok.Getter;
import lombok.Setter;

import java.util.LinkedList;
import java.util.Queue;

@Getter
@Setter
public class Waitlist {
    private Queue<String> waitlistedUsers = new LinkedList<>();

    public void addToWaitlist(String userName) {
        waitlistedUsers.add(userName);
    }

    public String getFirstInWaitlist() {
        return waitlistedUsers.poll();
    }
}
