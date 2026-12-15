package com.example.showbooking.controller;

import com.example.showbooking.dto.SlotDTO;
import com.example.showbooking.model.*;
import com.example.showbooking.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
@CrossOrigin(origins = "http://localhost:5500")
public class ShowController {
    @Autowired
    private ShowService showService;

    @PostMapping("/register")
    public ResponseEntity<String> registerShow(@RequestParam String showId, @RequestParam Genre genre) {
        return ResponseEntity.ok(showService.registerShow(showId, genre));
    }

    @PostMapping("/onboardSlots")
    public ResponseEntity<String> onboardShowSlots(@RequestBody List<SlotDTO> slots) {
        if (slots == null || slots.isEmpty() || slots.get(0) == null
                || slots.get(0).getShowId() == null || slots.get(0).getShowId().isBlank()) {
            return ResponseEntity.badRequest().body("No valid slots to onboard");
        }
        return ResponseEntity.ok(showService.onboardShowSlots(slots.get(0).getShowId(), slots));
    }

    @GetMapping("/byGenre/{genre}")
    public ResponseEntity<List<Show>> getShowsByGenre(@PathVariable Genre genre) {
        return ResponseEntity.ok(showService.getShowsByGenre(genre));
    }
}
