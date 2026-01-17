package com.artmuseum.service;

import com.artmuseum.dto.NewsDTO;
import com.artmuseum.vo.NewsVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

/**
 * 新闻服务接口
 */
public interface NewsService {

    /**
     * 分页查询新闻
     */
    IPage<NewsVO> page(Integer pageNum, Integer pageSize, String category, Integer status, String keyword);

    /**
     * 获取已发布的新闻列表（用于前台展示）
     */
    IPage<NewsVO> getPublishedNews(Integer pageNum, Integer pageSize, String category);

    /**
     * 获取精选新闻
     */
    List<NewsVO> getFeaturedNews(Integer limit);

    /**
     * 根据ID查询
     */
    NewsVO getById(Long id);

    /**
     * 创建新闻
     */
    void create(NewsDTO dto);

    /**
     * 更新新闻
     */
    void update(NewsDTO dto);

    /**
     * 删除新闻
     */
    void delete(Long id);

    /**
     * 发布新闻
     */
    void publish(Long id);

    /**
     * 取消发布
     */
    void unpublish(Long id);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long id);
}
