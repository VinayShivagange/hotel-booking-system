package com.hotel.booking.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HoldResponse {
    private Long holdId;
    private Long hotelId;
    private Long roomId;
    private String roomNumber;
    private Integer numberOfOccupants;
    private LocalDateTime holdStartTime;
    private LocalDateTime holdExpiryTime;
    private String status;
    private String message;
}
