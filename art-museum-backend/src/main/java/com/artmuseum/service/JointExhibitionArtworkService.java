package com.artmuseum.service;

import com.artmuseum.dto.JointExhibitionArtworkDTO;
import com.artmuseum.vo.JointExhibitionArtworkVO;
import java.util.List;

public interface JointExhibitionArtworkService {
    
    void submitArtwork(Long jointExhibitionId, JointExhibitionArtworkDTO dto);
    
    List<JointExhibitionArtworkVO> getArtworks(Long jointExhibitionId);
    
    void auditArtwork(Long jointExhibitionId, Long artworkId, Boolean approved);
}
