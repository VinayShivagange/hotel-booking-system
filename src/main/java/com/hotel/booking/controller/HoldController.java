package com.hotel.booking.controller;

import com.hotel.booking.dto.HoldRequest;
import com.hotel.booking.dto.HoldResponse;
import com.hotel.booking.service.HoldService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/holds")
@RequiredArgsConstructor
public class HoldController {
    
    private final HoldService holdService;
    
    @PostMapping
    public ResponseEntity<HoldResponse> createHold(@Valid @RequestBody HoldRequest request) {
        HoldResponse response = holdService.createHold(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @GetMapping("/{holdId}")
    public ResponseEntity<HoldResponse> getHold(@PathVariable Long holdId) {
        HoldResponse response = holdService.getHold(holdId);
        return ResponseEntity.ok(response);
    }
}
