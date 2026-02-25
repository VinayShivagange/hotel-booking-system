package com.hotel.booking.service;

import com.hotel.booking.dto.HoldRequest;
import com.hotel.booking.dto.HoldResponse;
import com.hotel.booking.entity.Room;
import com.hotel.booking.entity.RoomHold;
import com.hotel.booking.exception.BusinessException;
import com.hotel.booking.repository.RoomHoldRepository;
import com.hotel.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HoldService {
    
    private final RoomRepository roomRepository;
    private final RoomHoldRepository holdRepository;
    
    @Value("${booking.hold.expiration-minutes:10}")
    private int holdExpirationMinutes;
    
    @Value("${booking.room.max-occupants:4}")
    private int maxOccupants;
    
    @Transactional
    public HoldResponse createHold(HoldRequest request) {
        log.info("Creating hold for hotelId: {}, roomId: {}, occupants: {}", 
            request.getHotelId(), request.getRoomId(), request.getNumberOfOccupants());
        
        // Validate number of occupants
        if (request.getNumberOfOccupants() > maxOccupants) {
            throw new BusinessException(
                String.format("Maximum %d occupants allowed per room. Requested: %d", 
                    maxOccupants, request.getNumberOfOccupants()));
        }
        
        // Find room and validate it belongs to the hotel
        Room room = roomRepository.findByIdAndHotelId(request.getRoomId(), request.getHotelId())
            .orElseThrow(() -> new BusinessException(
                String.format("Room %d not found in hotel %d", 
                    request.getRoomId(), request.getHotelId())));
        
        // Check if room has active holds
        List<RoomHold> activeHolds = holdRepository.findActiveHoldsByRoomId(
            request.getRoomId(), LocalDateTime.now());
        
        if (!activeHolds.isEmpty()) {
            throw new BusinessException(
                String.format("Room %s is currently on hold", room.getRoomNumber()));
        }
        
        // Check if room has active bookings (overlapping dates)
        // This can be extended based on check-in/check-out dates
        
        // Create hold
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiryTime = now.plusMinutes(holdExpirationMinutes);
        
        RoomHold hold = new RoomHold();
        hold.setRoom(room);
        hold.setNumberOfOccupants(request.getNumberOfOccupants());
        hold.setHoldStartTime(now);
        hold.setHoldExpiryTime(expiryTime);
        hold.setStatus(RoomHold.HoldStatus.ACTIVE);
        
        hold = holdRepository.save(hold);
        
        log.info("Hold created successfully with ID: {}", hold.getId());
        
        return buildHoldResponse(hold);
    }
    
    public HoldResponse getHold(Long holdId) {
        RoomHold hold = holdRepository.findById(holdId)
            .orElseThrow(() -> new BusinessException("Hold not found with ID: " + holdId));
        
        return buildHoldResponse(hold);
    }
    
    private HoldResponse buildHoldResponse(RoomHold hold) {
        HoldResponse response = new HoldResponse();
        response.setHoldId(hold.getId());
        response.setHotelId(hold.getRoom().getHotel().getId());
        response.setRoomId(hold.getRoom().getId());
        response.setRoomNumber(hold.getRoom().getRoomNumber());
        response.setNumberOfOccupants(hold.getNumberOfOccupants());
        response.setHoldStartTime(hold.getHoldStartTime());
        response.setHoldExpiryTime(hold.getHoldExpiryTime());
        response.setStatus(hold.getStatus().name());
        
        if (hold.isExpired()) {
            response.setMessage("Hold has expired");
        } else if (hold.isActive()) {
            long minutesRemaining = java.time.Duration.between(
                LocalDateTime.now(), hold.getHoldExpiryTime()).toMinutes();
            response.setMessage(String.format("Hold is active. %d minutes remaining", minutesRemaining));
        } else {
            response.setMessage("Hold status: " + hold.getStatus());
        }
        
        return response;
    }
}
