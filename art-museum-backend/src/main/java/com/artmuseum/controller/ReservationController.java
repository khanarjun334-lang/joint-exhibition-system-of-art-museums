package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.common.utils.UserContext;
import com.artmuseum.dto.ReservationDTO;
import com.artmuseum.dto.WaitlistDTO;
import com.artmuseum.service.ReservationService;
import com.artmuseum.service.WaitlistService;
import com.artmuseum.vo.AvailableTimeSlotVO;
import com.artmuseum.vo.ReservationVO;
import com.artmuseum.vo.WaitlistVO;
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
    
    @Autowired
    private WaitlistService waitlistService;

    /**
     * 分页查询预约列表(管理端)
     */
    @GetMapping
    public Result<IPage<ReservationVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long exhibitionId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) Integer status) {
        IPage<ReservationVO> page = reservationService.page(pageNum, pageSize, exhibitionId, startDate, endDate, status);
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

    /**
     * 获取可用时段
     */
    @GetMapping("/available-slots")
    public Result<List<AvailableTimeSlotVO>> getAvailableSlots(
            @RequestParam Long exhibitionId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate visitDate) {
        List<AvailableTimeSlotVO> slots = reservationService.getAvailableSlots(exhibitionId, visitDate);
        return Result.success(slots);
    }

    /**
     * 根据ID查询预约详情
     */
    @GetMapping("/{id}")
    public Result<ReservationVO> getById(@PathVariable Long id) {
        ReservationVO vo = reservationService.getById(id);
        return Result.success(vo);
    }

    /**
     * 加入候补队列
     */
    @PostMapping("/waitlist")
    public Result<Void> joinWaitlist(@RequestBody WaitlistDTO dto) {
        Long userId = UserContext.getUserId();
        waitlistService.joinWaitlist(dto, userId);
        return Result.success();
    }

    /**
     * 取消候补
     */
    @DeleteMapping("/waitlist/{id}")
    public Result<Void> cancelWaitlist(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        waitlistService.cancelWaitlist(id, userId);
        return Result.success();
    }

    /**
     * 我的候补列表
     */
    @GetMapping("/my-waitlist")
    public Result<List<WaitlistVO>> getMyWaitlist() {
        Long userId = UserContext.getUserId();
        List<WaitlistVO> list = waitlistService.getMyWaitlist(userId);
        return Result.success(list);
    }
}
