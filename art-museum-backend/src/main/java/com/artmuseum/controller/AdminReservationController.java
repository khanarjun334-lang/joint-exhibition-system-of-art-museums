package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.service.ReservationService;
import com.artmuseum.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员预约管理控制器
 * 提供管理员专用的预约管理功能
 */
@RestController
@RequestMapping("/api/admin/reservations")
public class AdminReservationController {

    @Autowired
    private ReservationService reservationService;

    /**
     * 根据ID查询预约详情
     * 返回完整的预约信息，包括访客信息和联系方式
     * 
     * @param id 预约ID
     * @return 预约详情
     */
    @GetMapping("/{id}")
    public Result<ReservationVO> getById(@PathVariable Long id) {
        ReservationVO vo = reservationService.getById(id);
        return Result.success(vo);
    }

    /**
     * 管理员取消预约
     * 允许管理员取消任何预约，不需要验证用户身份
     * 
     * @param id 预约ID
     * @return 操作结果
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return Result.success();
    }

    /**
     * 管理员签到预约
     * 允许管理员为预约签到，验证状态转换的有效性
     * 
     * @param id 预约ID
     * @return 操作结果
     */
    @PutMapping("/{id}/checkin")
    public Result<Void> checkInReservation(@PathVariable Long id) {
        reservationService.checkInReservation(id);
        return Result.success();
    }
}
