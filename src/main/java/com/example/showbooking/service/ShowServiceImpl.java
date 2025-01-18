package com.example.showbooking.service;

import com.example.showbooking.dto.SlotDTO;
import com.example.showbooking.model.Genre;
import com.example.showbooking.model.Show;
import com.example.showbooking.model.TimeSlot;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
@Service
public class ShowServiceImpl implements ShowService {
    private Map<String, Show> shows = new HashMap<>();

    @Override
    public String registerShow(String showId, Genre genre) {
        if (shows.containsKey(showId)) {
            return "Show already registered!";
        }
        Show show = new Show(showId, genre);
        shows.put(showId, show);
        return "Show registered successfully!";
    }

    @Override
    public String onboardShowSlots(String showId, List<SlotDTO> slots) {
        Show show = shows.get(showId);
        if (show == null) {
            return "Show not found!";
        }
        for (SlotDTO slotDTO : slots) {
            if (Duration.between(slotDTO.getStartTime(), slotDTO.getEndTime()).toHours() != 1) {
                return "Sorry, show timings are of 1 hour only.";
            }
            TimeSlot newSlot = new TimeSlot(slotDTO.getStartTime(), slotDTO.getEndTime(), slotDTO.getCapacity());
            for (TimeSlot existingSlot : show.getAvailableSlots().keySet()) {
                if (!newSlot.getEndTime().isBefore(existingSlot.getStartTime()) && !newSlot.getStartTime().isAfter(existingSlot.getEndTime())) {
                    return "Overlapping slots are not allowed.";
                }
            }
            show.getAvailableSlots().put(newSlot, newSlot.getMaxCapacity());
        }
        return "Slots onboarded successfully!";
    }

    @Override
    public List<Show> getShowsByGenre(Genre genre) {
        return shows.values().stream()
                .filter(show -> show.getGenre() == genre)
                .collect(Collectors.toList());
    }


    @Override
    public Show getShowById(String showId) {
        return shows.get(showId);
    }
}
