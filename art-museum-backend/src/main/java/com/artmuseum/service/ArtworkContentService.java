package com.artmuseum.service;

import com.artmuseum.dto.ArtworkContentDTO;
import com.artmuseum.entity.ArtworkContent;
import com.artmuseum.vo.ArtworkContentVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ArtworkContentService extends IService<ArtworkContent> {
    IPage<ArtworkContentVO> page(Integer pageNum, Integer pageSize, Long artworkId, Integer published);
    ArtworkContentVO getDetailById(Long id);
    ArtworkContentVO getByArtworkId(Long artworkId);
    void create(ArtworkContentDTO dto);
    void update(ArtworkContentDTO dto);
    void publish(Long id);
    void unpublish(Long id);
}
