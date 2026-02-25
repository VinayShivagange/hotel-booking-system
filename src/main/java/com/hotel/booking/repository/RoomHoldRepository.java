package com.hotel.booking.repository;

import com.hotel.booking.entity.RoomHold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomHoldRepository extends JpaRepository<RoomHold, Long> {
    
    @Query("SELECT h FROM RoomHold h WHERE h.room.id = :roomId AND h.status = 'ACTIVE' AND h.holdExpiryTime > :now")
    List<RoomHold> findActiveHoldsByRoomId(@Param("roomId") Long roomId, @Param("now") LocalDateTime now);
    
    @Query("SELECT h FROM RoomHold h WHERE h.status = 'ACTIVE' AND h.holdExpiryTime <= :now")
    List<RoomHold> findExpiredHolds(@Param("now") LocalDateTime now);
    
    Optional<RoomHold> findByIdAndStatus(Long holdId, RoomHold.HoldStatus status);
}
