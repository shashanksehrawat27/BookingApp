package com.example.showbooking.service;

import com.example.showbooking.dto.SlotDTO;
import com.example.showbooking.model.Genre;
import com.example.showbooking.model.Show;
import com.example.showbooking.model.TimeSlot;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class ShowServiceImpl implements ShowService {
    private Map<String, Show> shows = new HashMap<>();

    @Override
    public synchronized String registerShow(String showId, Genre genre) {
        if (showId == null || showId.isBlank() || genre == null) {
            return "Invalid show details.";
        }
        if (shows.containsKey(showId)) {
            return "Show already registered!";
        }
        Show show = new Show(showId, genre);
        shows.put(showId, show);
        return "Show registered successfully!";
    }

    @Override
    public synchronized String onboardShowSlots(String showId, List<SlotDTO> slots) {
        Show show = shows.get(showId);
        if (show == null) {
            return "Show not found!";
        }
        if (slots == null || slots.isEmpty()) {
            return "No slots to onboard";
        }
        List<TimeSlot> proposedSlots = new ArrayList<>();
        for (SlotDTO slotDTO : slots) {
            if (slotDTO == null || slotDTO.getStartTime() == null || slotDTO.getEndTime() == null
                    || slotDTO.getCapacity() <= 0 || !showId.equals(slotDTO.getShowId())) {
                return "Invalid slot data.";
            }
            if (!Duration.between(slotDTO.getStartTime(), slotDTO.getEndTime()).equals(Duration.ofHours(1))) {
                return "Sorry, show timings are of 1 hour only.";
            }
            TimeSlot newSlot = new TimeSlot(slotDTO.getStartTime(), slotDTO.getEndTime(), slotDTO.getCapacity());
            List<TimeSlot> allSlots = new ArrayList<>(show.getAvailableSlots().keySet());
            allSlots.addAll(proposedSlots);
            for (TimeSlot existingSlot : allSlots) {
                if (newSlot.getStartTime().isBefore(existingSlot.getEndTime())
                        && newSlot.getEndTime().isAfter(existingSlot.getStartTime())) {
                    return "Overlapping slots are not allowed.";
                }
            }
            proposedSlots.add(newSlot);
        }
        for (TimeSlot slot : proposedSlots) {
            show.getAvailableSlots().put(slot, slot.getMaxCapacity());
        }
        return "Slots onboarded successfully!";
    }

    @Override
    public synchronized List<Show> getShowsByGenre(Genre genre) {
        return shows.values().stream()
                .filter(show -> show.getGenre() == genre)
                .collect(Collectors.toList());
    }


    @Override
    public synchronized Show getShowById(String showId) {
        return shows.get(showId);
    }
}
