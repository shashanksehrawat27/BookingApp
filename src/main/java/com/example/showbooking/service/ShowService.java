package com.example.showbooking.service;

import com.example.showbooking.dto.SlotDTO;
import com.example.showbooking.model.Genre;
import com.example.showbooking.model.Show;

import java.util.List;

public interface ShowService {
    String registerShow(String showId, Genre genre);
    String onboardShowSlots(String showId, List<SlotDTO> slots);
    List<Show> getShowsByGenre(Genre genre);
    Show getShowById(String showId);
}
