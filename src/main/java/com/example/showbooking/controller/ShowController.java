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
public class ShowController {
    @Autowired
    private ShowService showService;

    @PostMapping("/register")
    public ResponseEntity<String> registerShow(@RequestParam String showId, @RequestParam Genre genre) {
        return ResponseEntity.ok(showService.registerShow(showId, genre));
    }

    @PostMapping("/onboardSlots")
    public ResponseEntity<String> onboardShowSlots(@RequestBody List<SlotDTO> slots) {
        return ResponseEntity.ok(showService.onboardShowSlots(slots.get(0).getShowId(), slots));
    }

    @GetMapping("/byGenre/{genre}")
    public ResponseEntity<List<Show>> getShowsByGenre(@PathVariable Genre genre) {
        return ResponseEntity.ok(showService.getShowsByGenre(genre));
    }
}