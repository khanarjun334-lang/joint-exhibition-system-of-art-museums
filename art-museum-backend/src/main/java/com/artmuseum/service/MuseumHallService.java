package com.artmuseum.service;

import com.artmuseum.dto.MuseumHallDTO;
import com.artmuseum.vo.MuseumHallVO;
import java.util.List;

public interface MuseumHallService {
    
    List<MuseumHallVO> getByMuseum(Long museumId);
    
    void create(MuseumHallDTO dto);
    
    void update(MuseumHallDTO dto);
    
    void delete(Long id);
}
