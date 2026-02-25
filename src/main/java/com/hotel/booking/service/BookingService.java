package com.hotel.booking.service;

import com.hotel.booking.dto.BookingRequest;
import com.hotel.booking.dto.BookingResponse;
import com.hotel.booking.entity.Booking;
import com.hotel.booking.entity.RoomHold;
import com.hotel.booking.exception.BusinessException;
import com.hotel.booking.repository.BookingRepository;
import com.hotel.booking.repository.RoomHoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    
    private final RoomHoldRepository holdRepository;
    private final BookingRepository bookingRepository;
    
    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        log.info("Creating booking from hold ID: {}", request.getHoldId());
        
        // Find and validate hold
        RoomHold hold = holdRepository.findByIdAndStatus(
            request.getHoldId(), RoomHold.HoldStatus.ACTIVE)
            .orElseThrow(() -> new BusinessException(
                "Active hold not found with ID: " + request.getHoldId()));
        
        // Check if hold is expired
        if (hold.isExpired()) {
            hold.setStatus(RoomHold.HoldStatus.EXPIRED);
            holdRepository.save(hold);
            throw new BusinessException("Hold has expired. Please create a new hold.");
        }
        
        // Check if hold is already converted
        if (hold.getBooking() != null) {
            throw new BusinessException("Hold has already been converted to a booking");
        }
        
        // Create booking from hold
        Booking booking = new Booking();
        booking.setRoom(hold.getRoom());
        booking.setNumberOfOccupants(hold.getNumberOfOccupants());
        booking.setBookingTime(LocalDateTime.now());
        booking.setHold(hold);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        
        booking = bookingRepository.save(booking);
        
        // Update hold status
        hold.setStatus(RoomHold.HoldStatus.CONVERTED_TO_BOOKING);
        hold.setBooking(booking);
        holdRepository.save(hold);
        
        log.info("Booking created successfully with ID: {}", booking.getId());
        
        return buildBookingResponse(booking);
    }
    
    public BookingResponse getBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
            .orElseThrow(() -> new BusinessException("Booking not found with ID: " + bookingId));
        
        return buildBookingResponse(booking);
    }
    
    private BookingResponse buildBookingResponse(Booking booking) {
        BookingResponse response = new BookingResponse();
        response.setBookingId(booking.getId());
        response.setHotelId(booking.getRoom().getHotel().getId());
        response.setRoomId(booking.getRoom().getId());
        response.setRoomNumber(booking.getRoom().getRoomNumber());
        response.setNumberOfOccupants(booking.getNumberOfOccupants());
        response.setBookingTime(booking.getBookingTime());
        response.setStatus(booking.getStatus().name());
        response.setMessage("Booking confirmed successfully");
        
        if (booking.getHold() != null) {
            response.setHoldId(booking.getHold().getId());
        }
        
        return response;
    }
}
