package com.artmuseum.service;

import com.artmuseum.dto.ArtworkLoanDTO;
import com.artmuseum.vo.ArtworkLoanVO;
import java.util.List;

public interface ArtworkLoanService {
    
    void loan(Long artworkId, ArtworkLoanDTO dto);
    
    void returnArtwork(Long artworkId);
    
    List<ArtworkLoanVO> getLoanHistory(Long artworkId);
}
