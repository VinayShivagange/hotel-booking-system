package com.hotel.booking.repository;

import com.hotel.booking.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    
    Optional<Room> findByIdAndHotelId(Long roomId, Long hotelId);
    
    @Query("SELECT r FROM Room r WHERE r.id = :roomId AND r.hotel.id = :hotelId")
    Optional<Room> findByRoomIdAndHotelId(@Param("roomId") Long roomId, @Param("hotelId") Long hotelId);
}
