package com.artmuseum.service;

import com.artmuseum.dto.ArtistDTO;
import com.artmuseum.entity.Artist;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface ArtistService extends IService<Artist> {
    IPage<Artist> page(Integer pageNum, Integer pageSize, String keyword);
    List<Artist> listAll();
    void create(ArtistDTO dto);
    void update(ArtistDTO dto);
}
