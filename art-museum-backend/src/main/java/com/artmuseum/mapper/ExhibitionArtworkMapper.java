package com.artmuseum.mapper;

import com.artmuseum.entity.ExhibitionArtwork;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 展览艺术品关联Mapper
 */
@Mapper
public interface ExhibitionArtworkMapper extends BaseMapper<ExhibitionArtwork> {
}
