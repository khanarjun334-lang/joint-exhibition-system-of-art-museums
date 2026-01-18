package com.artmuseum.mapper;

import com.artmuseum.entity.Artwork;
import com.artmuseum.vo.CategoryDistribution;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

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

    /**
     * 统计指定美术馆的艺术品数量
     */
    Long countByMuseum(@Param("museumId") Long museumId);

    /**
     * 获取指定美术馆的艺术品分类分布
     */
    List<CategoryDistribution> getCategoryDistributionByMuseum(@Param("museumId") Long museumId);
}
