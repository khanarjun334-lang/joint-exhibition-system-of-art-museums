package com.artmuseum.mapper;

import com.artmuseum.entity.Artwork;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 艺术品Mapper
 */
@Mapper
public interface ArtworkMapper extends BaseMapper<Artwork> {

    /**
     * 检查艺术品是否被展览引用
     */
    @Select("SELECT COUNT(*) FROM biz_exhibition_artwork WHERE artwork_id = #{artworkId}")
    int countExhibitionByArtworkId(@Param("artworkId") Long artworkId);

    /**
     * 增加浏览次数
     */
    @Update("UPDATE biz_artwork SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(@Param("id") Long id);
}
