package com.hotel.booking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "room_holds")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomHold {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;
    
    @Column(nullable = false)
    private Integer numberOfOccupants;
    
    @Column(nullable = false)
    private LocalDateTime holdStartTime;
    
    @Column(nullable = false)
    private LocalDateTime holdExpiryTime;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private HoldStatus status = HoldStatus.ACTIVE;
    
    @OneToOne(mappedBy = "hold", cascade = CascadeType.ALL)
    private Booking booking;
    
    public enum HoldStatus {
        ACTIVE,
        EXPIRED,
        CONVERTED_TO_BOOKING
    }
    
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(holdExpiryTime);
    }
    
    public boolean isActive() {
        return status == HoldStatus.ACTIVE && !isExpired();
    }
}
