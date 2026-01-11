package com.artmuseum.mapper;

import com.artmuseum.entity.Category;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 分类Mapper
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 检查分类下是否有艺术品
     */
    @Select("SELECT COUNT(*) FROM biz_artwork WHERE category_id = #{categoryId} AND deleted = 0")
    int countArtworkByCategoryId(@Param("categoryId") Long categoryId);
}
