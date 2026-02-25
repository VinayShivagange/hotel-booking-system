package com.hotel.booking.service;

import com.hotel.booking.entity.RoomHold;
import com.hotel.booking.repository.RoomHoldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class HoldCleanupService {
    
    private final RoomHoldRepository holdRepository;
    
    /**
     * Scheduled task to release expired holds
     * Runs every minute (configurable)
     */
    @Scheduled(fixedDelayString = "${scheduling.hold-cleanup.interval-seconds:60}000")
    @Transactional
    public void releaseExpiredHolds() {
        log.debug("Checking for expired holds...");
        
        LocalDateTime now = LocalDateTime.now();
        List<RoomHold> expiredHolds = holdRepository.findExpiredHolds(now);
        
        if (!expiredHolds.isEmpty()) {
            log.info("Found {} expired holds to release", expiredHolds.size());
            
            for (RoomHold hold : expiredHolds) {
                if (hold.getStatus() == RoomHold.HoldStatus.ACTIVE) {
                    hold.setStatus(RoomHold.HoldStatus.EXPIRED);
                    holdRepository.save(hold);
                    log.info("Released expired hold ID: {} for room: {}", 
                        hold.getId(), hold.getRoom().getRoomNumber());
                }
            }
        }
    }
}
