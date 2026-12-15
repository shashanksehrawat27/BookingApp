package com.example.showbooking.service;

import com.example.showbooking.dto.SlotDTO;
import com.example.showbooking.model.Genre;
import com.example.showbooking.model.Show;
import com.example.showbooking.model.TimeSlot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShowServiceTest {

    private ShowServiceImpl showService;

    @BeforeEach
    void setUp() {
        showService = new ShowServiceImpl();
    }

    @Test
    void testRegisterShow_Success() {
        String result = showService.registerShow("TMKOC", Genre.COMEDY);
        assertEquals("Show registered successfully!", result);
    }

    @Test
    void testRegisterShow_ShowAlreadyRegistered() {
        showService.registerShow("TMKOC", Genre.COMEDY);
        String result = showService.registerShow("TMKOC", Genre.COMEDY);
        assertEquals("Show already registered!", result);
    }

    @Test
    void testOnboardShowSlots_Success() {
        showService.registerShow("TMKOC", Genre.COMEDY);

        SlotDTO slot = createSlotDTO("TMKOC", LocalTime.of(9, 0), LocalTime.of(10, 0), 5);
        String result = showService.onboardShowSlots("TMKOC", Arrays.asList(slot));
        assertEquals("Slots onboarded successfully!", result);
    }

    @Test
    void testOnboardShowSlots_ShowNotFound() {
        SlotDTO slot = createSlotDTO("TMKOC", LocalTime.of(9, 0), LocalTime.of(10, 0), 5);
        String result = showService.onboardShowSlots("UNKNOWN_SHOW", Arrays.asList(slot));
        assertEquals("Show not found!", result);
    }

    @Test
    void testOnboardShowSlots_OverlappingSlots() {
        showService.registerShow("TMKOC", Genre.COMEDY);

        SlotDTO firstSlot = createSlotDTO("TMKOC", LocalTime.of(9, 0), LocalTime.of(10, 0), 5);
        showService.onboardShowSlots("TMKOC", Arrays.asList(firstSlot));

        SlotDTO overlappingSlot = createSlotDTO("TMKOC", LocalTime.of(9, 30), LocalTime.of(10, 30), 3);
        String result = showService.onboardShowSlots("TMKOC", Arrays.asList(overlappingSlot));
        assertEquals("Overlapping slots are not allowed.", result);
    }

    @Test
    void testOnboardShowSlots_InvalidDuration() {
        showService.registerShow("TMKOC", Genre.COMEDY);

        SlotDTO invalidSlot = createSlotDTO("TMKOC", LocalTime.of(10, 0), LocalTime.of(10, 45), 3); // Not 1 hour
        String result = showService.onboardShowSlots("TMKOC", Arrays.asList(invalidSlot));
        assertEquals("Sorry, show timings are of 1 hour only.", result);
    }

    @Test
    void adjacentSlotsAreAllowed() {
        showService.registerShow("TMKOC", Genre.COMEDY);
        SlotDTO first = createSlotDTO("TMKOC", LocalTime.of(9, 0), LocalTime.of(10, 0), 5);
        SlotDTO next = createSlotDTO("TMKOC", LocalTime.of(10, 0), LocalTime.of(11, 0), 5);

        assertEquals("Slots onboarded successfully!", showService.onboardShowSlots("TMKOC", List.of(first, next)));
    }

    @Test
    void invalidBatchDoesNotPartiallyAddSlots() {
        showService.registerShow("TMKOC", Genre.COMEDY);
        SlotDTO valid = createSlotDTO("TMKOC", LocalTime.of(9, 0), LocalTime.of(10, 0), 5);
        SlotDTO invalid = createSlotDTO("TMKOC", LocalTime.of(10, 0), LocalTime.of(11, 0), 0);

        assertEquals("Invalid slot data.", showService.onboardShowSlots("TMKOC", List.of(valid, invalid)));
        assertTrue(showService.getShowById("TMKOC").getAvailableSlots().isEmpty());
    }

    @Test
    void testGetShowsByGenre_Success() {
        showService.registerShow("TMKOC", Genre.COMEDY);
        showService.registerShow("The Sonu Nigam Live Event", Genre.SINGING);

        List<Show> comedyShows = showService.getShowsByGenre(Genre.COMEDY);
        assertEquals(1, comedyShows.size());
        assertEquals("TMKOC", comedyShows.get(0).getShowId());
    }

//    @Test
//    void testGetShowsByGenre_NoShowsForInvalidGenre() {
//        showService.registerShow("TMKOC", Genre.COMEDY);
//        showService.registerShow("The Sonu Nigam Live Event", Genre.SINGING);
//
//        List<Show> invalidGenreShows = showService.getShowsByGenre(Genre.valueOf("INVALID_GENRE")); // This assumes you have a way to handle this
//        assertTrue(invalidGenreShows.isEmpty());
//    }

    @Test
    void testGetShowsByGenre_MultipleShows() {
        showService.registerShow("Show1", Genre.COMEDY);
        showService.registerShow("Show2", Genre.COMEDY);
        showService.registerShow("Show3", Genre.SINGING);

        List<Show> comedyShows = showService.getShowsByGenre(Genre.COMEDY);
        assertEquals(2, comedyShows.size());
    }

    // Helper method to create SlotDTO
    private SlotDTO createSlotDTO(String showId, LocalTime startTime, LocalTime endTime, int capacity) {
        SlotDTO slotDTO = new SlotDTO();
        slotDTO.setShowId(showId);
        slotDTO.setStartTime(startTime);
        slotDTO.setEndTime(endTime);
        slotDTO.setCapacity(capacity);
        return slotDTO;
    }
}
