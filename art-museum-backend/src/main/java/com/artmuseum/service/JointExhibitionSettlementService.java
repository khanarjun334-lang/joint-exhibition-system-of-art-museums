package com.artmuseum.service;

import com.artmuseum.vo.JointExhibitionSettlementVO;
import java.util.List;

public interface JointExhibitionSettlementService {
    
    List<JointExhibitionSettlementVO> getSettlement(Long jointExhibitionId);
    
    void executeSettlement(Long jointExhibitionId);
}
