package com.artmuseum.mapper;

import com.artmuseum.entity.News;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * 新闻Mapper
 */
@Mapper
public interface NewsMapper extends BaseMapper<News> {

    /**
     * 增加浏览次数
     */
    @Update("UPDATE cms_news SET view_count = view_count + 1 WHERE id = #{id}")
    void incrementViewCount(Long id);
}
