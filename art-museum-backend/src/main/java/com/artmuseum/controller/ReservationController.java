package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.common.utils.UserContext;
import com.artmuseum.dto.ReservationDTO;
import com.artmuseum.service.ReservationService;
import com.artmuseum.vo.ReservationVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 预约管理控制器
 */
@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * 分页查询预约列表(管理端)
     */
    @GetMapping
    public Result<IPage<ReservationVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long exhibitionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate,
            @RequestParam(required = false) Integer status) {
        IPage<ReservationVO> page = reservationService.page(pageNum, pageSize, exhibitionId, visitDate, status);
        return Result.success(page);
    }

    /**
     * 查询我的预约
     */
    @GetMapping("/my")
    public Result<IPage<ReservationVO>> myReservations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = UserContext.getUserId();
        IPage<ReservationVO> page = reservationService.myReservations(pageNum, pageSize, userId);
        return Result.success(page);
    }

    /**
     * 创建预约
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated ReservationDTO dto) {
        Long userId = UserContext.getUserId();
        reservationService.create(dto, userId);
        return Result.success();
    }

    /**
     * 取消预约
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        reservationService.cancel(id, userId);
        return Result.success();
    }

    /**
     * 核销预约
     */
    @PutMapping("/{id}/checkin")
    public Result<Void> checkin(@PathVariable Long id) {
        reservationService.checkin(id);
        return Result.success();
    }

    /**
     * 获取展览可预约日期
     */
    @GetMapping("/exhibitions/{exhibitionId}/available-dates")
    public Result<List<Map<String, Object>>> getAvailableDates(@PathVariable Long exhibitionId) {
        List<Map<String, Object>> dates = reservationService.getAvailableDates(exhibitionId);
        return Result.success(dates);
    }
}
