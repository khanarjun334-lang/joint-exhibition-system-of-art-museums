package com.artmuseum.mapper;

import com.artmuseum.entity.Banner;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * 轮播图Mapper
 */
@Mapper
public interface BannerMapper extends BaseMapper<Banner> {

    /**
     * 增加浏览次数
     */
    @Update("UPDATE cms_banner SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(Long id);

    /**
     * 增加点击次数
     */
    @Update("UPDATE cms_banner SET click_count = click_count + 1 WHERE id = #{id}")
    void incrementClickCount(Long id);
}
