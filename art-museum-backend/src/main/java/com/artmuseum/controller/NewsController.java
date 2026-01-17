package com.artmuseum.controller;

import com.artmuseum.common.annotation.Log;
import com.artmuseum.common.result.Result;
import com.artmuseum.dto.NewsDTO;
import com.artmuseum.service.NewsService;
import com.artmuseum.vo.NewsVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 新闻控制器
 */
@RestController
@RequestMapping("/api/news")
public class NewsController {

    @Autowired
    private NewsService newsService;

    /**
     * 分页查询新闻（管理后台）
     */
    @GetMapping("/page")
    @Log(module = "新闻管理", operation = "查询新闻列表")
    public Result<IPage<NewsVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword
    ) {
        IPage<NewsVO> page = newsService.page(pageNum, pageSize, category, status, keyword);
        return Result.success(page);
    }

    /**
     * 获取已发布的新闻列表（前台）
     */
    @GetMapping("/published")
    public Result<IPage<NewsVO>> getPublishedNews(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String category
    ) {
        IPage<NewsVO> page = newsService.getPublishedNews(pageNum, pageSize, category);
        return Result.success(page);
    }

    /**
     * 获取精选新闻
     */
    @GetMapping("/featured")
    public Result<List<NewsVO>> getFeaturedNews(@RequestParam(defaultValue = "4") Integer limit) {
        List<NewsVO> list = newsService.getFeaturedNews(limit);
        return Result.success(list);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<NewsVO> getById(@PathVariable Long id) {
        // 增加浏览次数
        newsService.incrementViewCount(id);
        NewsVO vo = newsService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建新闻
     */
    @PostMapping
    @Log(module = "新闻管理", operation = "创建新闻")
    public Result<Void> create(@RequestBody NewsDTO dto) {
        newsService.create(dto);
        return Result.success();
    }

    /**
     * 更新新闻
     */
    @PutMapping("/{id}")
    @Log(module = "新闻管理", operation = "更新新闻")
    public Result<Void> update(@PathVariable Long id, @RequestBody NewsDTO dto) {
        dto.setId(id);
        newsService.update(dto);
        return Result.success();
    }

    /**
     * 删除新闻
     */
    @DeleteMapping("/{id}")
    @Log(module = "新闻管理", operation = "删除新闻")
    public Result<Void> delete(@PathVariable Long id) {
        newsService.delete(id);
        return Result.success();
    }

    /**
     * 发布新闻
     */
    @PutMapping("/{id}/publish")
    @Log(module = "新闻管理", operation = "发布新闻")
    public Result<Void> publish(@PathVariable Long id) {
        newsService.publish(id);
        return Result.success();
    }

    /**
     * 取消发布
     */
    @PutMapping("/{id}/unpublish")
    @Log(module = "新闻管理", operation = "取消发布新闻")
    public Result<Void> unpublish(@PathVariable Long id) {
        newsService.unpublish(id);
        return Result.success();
    }
}
