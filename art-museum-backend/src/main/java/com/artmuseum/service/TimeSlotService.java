package com.artmuseum.service;

import com.artmuseum.dto.TimeSlotDTO;
import com.artmuseum.vo.ReservationTimeSlotVO;
import java.time.LocalDate;
import java.util.List;

public interface TimeSlotService {
    
    List<ReservationTimeSlotVO> getByExhibition(Long exhibitionId);
    
    List<ReservationTimeSlotVO> getByExhibitionAndDate(Long exhibitionId, LocalDate date);
    
    void create(TimeSlotDTO dto);
    
    void update(TimeSlotDTO dto);
    
    void delete(Long id);
    
    void increaseUsedQuota(Long id);
    
    void decreaseUsedQuota(Long id);
}
