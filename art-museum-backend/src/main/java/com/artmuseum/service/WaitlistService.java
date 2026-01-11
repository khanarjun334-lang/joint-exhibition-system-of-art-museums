package com.artmuseum.service;

import com.artmuseum.dto.WaitlistDTO;
import com.artmuseum.vo.WaitlistVO;
import java.util.List;

public interface WaitlistService {
    
    void joinWaitlist(WaitlistDTO dto, Long userId);
    
    void cancelWaitlist(Long id, Long userId);
    
    List<WaitlistVO> getMyWaitlist(Long userId);
    
    void promoteFromWaitlist(Long timeSlotId);
}
