package com.artmuseum.controller;

import com.artmuseum.common.annotation.Log;
import com.artmuseum.common.result.Result;
import com.artmuseum.dto.BannerDTO;
import com.artmuseum.service.BannerService;
import com.artmuseum.vo.BannerVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 轮播图控制器
 */
@RestController
@RequestMapping("/api/banners")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    /**
     * 分页查询轮播图（管理后台）
     */
    @GetMapping("/page")
    @Log(module = "轮播图管理", operation = "查询轮播图列表")
    public Result<IPage<BannerVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) Integer status
    ) {
        IPage<BannerVO> page = bannerService.page(pageNum, pageSize, position, status);
        return Result.success(page);
    }

    /**
     * 获取有效的轮播图列表（前台）
     */
    @GetMapping("/active")
    public Result<List<BannerVO>> getActiveBanners(
            @RequestParam(defaultValue = "home") String position
    ) {
        List<BannerVO> list = bannerService.getActiveBanners(position);
        return Result.success(list);
    }

    /**
     * 根据ID查询
     */
    @GetMapping("/{id}")
    public Result<BannerVO> getById(@PathVariable Long id) {
        BannerVO vo = bannerService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建轮播图
     */
    @PostMapping
    @Log(module = "轮播图管理", operation = "创建轮播图")
    public Result<Void> create(@RequestBody BannerDTO dto) {
        bannerService.create(dto);
        return Result.success();
    }

    /**
     * 更新轮播图
     */
    @PutMapping("/{id}")
    @Log(module = "轮播图管理", operation = "更新轮播图")
    public Result<Void> update(@PathVariable Long id, @RequestBody BannerDTO dto) {
        dto.setId(id);
        bannerService.update(dto);
        return Result.success();
    }

    /**
     * 删除轮播图
     */
    @DeleteMapping("/{id}")
    @Log(module = "轮播图管理", operation = "删除轮播图")
    public Result<Void> delete(@PathVariable Long id) {
        bannerService.delete(id);
        return Result.success();
    }

    /**
     * 记录点击
     */
    @PostMapping("/{id}/click")
    public Result<Void> recordClick(@PathVariable Long id) {
        bannerService.recordClick(id);
        return Result.success();
    }
}
