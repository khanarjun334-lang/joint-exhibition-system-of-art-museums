package com.artmuseum.service;

import com.artmuseum.dto.TimeSlotDTO;
import com.artmuseum.vo.TimeSlotVO;
import java.time.LocalDate;
import java.util.List;

public interface TimeSlotService {
    
    List<TimeSlotVO> getByExhibition(Long exhibitionId);
    
    List<TimeSlotVO> getByExhibitionAndDate(Long exhibitionId, LocalDate date);
    
    void create(TimeSlotDTO dto);
    
    void update(TimeSlotDTO dto);
    
    void delete(Long id);
    
    void increaseUsedQuota(Long id);
    
    void decreaseUsedQuota(Long id);
}
