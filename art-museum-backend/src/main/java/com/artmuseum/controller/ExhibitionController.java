package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.ExhibitionDTO;
import com.artmuseum.service.ExhibitionService;
import com.artmuseum.vo.ArtworkVO;
import com.artmuseum.vo.ExhibitionVO;
import com.artmuseum.vo.TimeSlotVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * 展览管理控制器
 */
@RestController
@RequestMapping("/api/exhibitions")
public class ExhibitionController {

    @Autowired
    private ExhibitionService exhibitionService;

    /**
     * 分页查询展览列表(管理端)
     */
    @GetMapping
    public Result<IPage<ExhibitionVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long museumId,
            @RequestParam(required = false) Integer status) {
        IPage<ExhibitionVO> page = exhibitionService.page(pageNum, pageSize, name, museumId, status);
        return Result.success(page);
    }

    /**
     * 分页查询已发布展览(前台)
     */
    @GetMapping("/published")
    public Result<IPage<ExhibitionVO>> pagePublished(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long museumId) {
        IPage<ExhibitionVO> page = exhibitionService.pagePublished(pageNum, pageSize, name, museumId);
        return Result.success(page);
    }

    /**
     * 根据ID查询展览详情
     */
    @GetMapping("/{id}")
    public Result<ExhibitionVO> getById(@PathVariable Long id) {
        ExhibitionVO vo = exhibitionService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建展览
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated ExhibitionDTO dto) {
        exhibitionService.create(dto);
        return Result.success();
    }

    /**
     * 更新展览
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Validated ExhibitionDTO dto) {
        dto.setId(id);
        exhibitionService.update(dto);
        return Result.success();
    }

    /**
     * 删除展览
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        exhibitionService.delete(id);
        return Result.success();
    }

    /**
     * 发布展览
     */
    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        exhibitionService.publish(id);
        return Result.success();
    }

    /**
     * 获取展览艺术品列表
     */
    @GetMapping("/{id}/artworks")
    public Result<List<ArtworkVO>> getArtworks(@PathVariable Long id) {
        List<ArtworkVO> artworks = exhibitionService.getArtworks(id);
        return Result.success(artworks);
    }

    /**
     * 添加艺术品到展览
     */
    @PostMapping("/{id}/artworks")
    public Result<Void> addArtwork(@PathVariable Long id, @RequestParam Long artworkId) {
        exhibitionService.addArtwork(id, artworkId);
        return Result.success();
    }

    /**
     * 从展览移除艺术品
     */
    @DeleteMapping("/{id}/artworks/{artworkId}")
    public Result<Void> removeArtwork(@PathVariable Long id, @PathVariable Long artworkId) {
        exhibitionService.removeArtwork(id, artworkId);
        return Result.success();
    }

    /**
     * 提交展览审核
     */
    @PostMapping("/{id}/submit")
    public Result<Void> submitForAudit(@PathVariable Long id) {
        exhibitionService.submitForAudit(id);
        return Result.success();
    }

    /**
     * 审核展览
     */
    @PutMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id,
                              @RequestParam Boolean approved,
                              @RequestParam(required = false) String rejectReason) {
        exhibitionService.audit(id, approved, rejectReason);
        return Result.success();
    }

    /**
     * 增加浏览次数
     */
    @PostMapping("/{id}/view")
    public Result<Integer> incrementViewCount(@PathVariable Long id) {
        Integer viewCount = exhibitionService.incrementViewCount(id);
        return Result.success(viewCount);
    }

    /**
     * 检查指定日期是否为休息日
     */
    @GetMapping("/{id}/is-closed")
    public Result<Boolean> isClosedDay(@PathVariable Long id, @RequestParam String visitDate) {
        LocalDate date = LocalDate.parse(visitDate);
        boolean isClosed = exhibitionService.isClosedDay(id, date);
        return Result.success(isClosed);
    }

    /**
     * 获取展览可用时段
     */
    @GetMapping("/{id}/time-slots")
    public Result<List<TimeSlotVO>> getAvailableTimeSlots(
            @PathVariable Long id,
            @RequestParam String visitDate) {
        LocalDate date = LocalDate.parse(visitDate);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(id, date);
        return Result.success(timeSlots);
    }
}
