package com.example.showbooking.controller;

import com.example.showbooking.dto.SlotDTO;
import com.example.showbooking.model.Genre;
import com.example.showbooking.service.ShowService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class ShowControllerTest {

    @InjectMocks
    private ShowController showController;

    @Mock
    private ShowService showService;

    private MockMvc mockMvc;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(showController).build();
    }

    @Test
    public void testOnboardShowSlots_Success() throws Exception {
        SlotDTO slot = new SlotDTO();
        slot.setShowId("show1");
        slot.setStartTime(LocalTime.of(10, 0)); // 10:00 AM
        slot.setEndTime(LocalTime.of(12, 0));   // 12:00 PM
        slot.setCapacity(100);                   // Example capacity

        List<SlotDTO> slots = Collections.singletonList(slot);
        String expectedResponse = "Slots onboarded successfully";

        when(showService.onboardShowSlots(eq(slot.getShowId()), any())).thenReturn(expectedResponse);

        String jsonContent = "[{\"showId\":\"show1\",\"startTime\":\"10:00:00\",\"endTime\":\"12:00:00\",\"capacity\":100}]";

        mockMvc.perform(post("/api/shows/onboardSlots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(showService, times(1)).onboardShowSlots(eq(slot.getShowId()), any());
    }

    @Test
    public void testOnboardShowSlots_EmptySlotList() throws Exception {
        String jsonContent = "[]"; // Empty list
        String expectedResponse = "No slots to onboard";

        when(showService.onboardShowSlots(any(), any())).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/shows/onboardSlots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(showService, times(1)).onboardShowSlots(any(), any());
    }

    @Test
    public void testOnboardShowSlots_OverlappingTimeSlots() throws Exception {
        SlotDTO slot1 = new SlotDTO();
        slot1.setShowId("show1");
        slot1.setStartTime(LocalTime.of(10, 0)); // 10:00 AM
        slot1.setEndTime(LocalTime.of(12, 0));   // 12:00 PM
        slot1.setCapacity(100);                   // Example capacity

        SlotDTO slot2 = new SlotDTO();
        slot2.setShowId("show1");
        slot2.setStartTime(LocalTime.of(11, 0)); // Overlapping time
        slot2.setEndTime(LocalTime.of(13, 0));   // 1:00 PM
        slot2.setCapacity(150);                   // Example capacity

        List<SlotDTO> slots = List.of(slot1, slot2);
        String expectedResponse = "Slots onboarded with overlapping times";

        when(showService.onboardShowSlots(eq(slot1.getShowId()), any())).thenReturn(expectedResponse);

        String jsonContent = "[{\"showId\":\"show1\",\"startTime\":\"10:00:00\",\"endTime\":\"12:00:00\",\"capacity\":100}," +
                "{\"showId\":\"show1\",\"startTime\":\"11:00:00\",\"endTime\":\"13:00:00\",\"capacity\":150}]";

        mockMvc.perform(post("/api/shows/onboardSlots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(showService, times(1)).onboardShowSlots(eq(slot1.getShowId()), any());
    }

    @Test
    public void testOnboardShowSlots_InvalidSlotData() throws Exception {
        SlotDTO slot = new SlotDTO();
        slot.setShowId("show1");
        slot.setStartTime(LocalTime.of(12, 0)); // End time before start time
        slot.setEndTime(LocalTime.of(10, 0));   // Invalid scenario
        slot.setCapacity(100);                   // Example capacity

        String jsonContent = "[{\"showId\":\"show1\",\"startTime\":\"12:00:00\",\"endTime\":\"10:00:00\",\"capacity\":100}]";
        String expectedResponse = "Invalid slot data: End time must be after start time";

        when(showService.onboardShowSlots(eq(slot.getShowId()), any())).thenReturn(expectedResponse);

        mockMvc.perform(post("/api/shows/onboardSlots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonContent))
                .andExpect(status().isOk())
                .andExpect(content().string(expectedResponse));

        verify(showService, times(1)).onboardShowSlots(eq(slot.getShowId()), any());
    }
}