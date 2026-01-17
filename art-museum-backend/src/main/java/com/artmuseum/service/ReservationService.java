package com.artmuseum.service;

import com.artmuseum.dto.ReservationDTO;
import com.artmuseum.vo.AvailableTimeSlotVO;
import com.artmuseum.vo.ReservationVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 预约服务接口
 */
public interface ReservationService {

    /**
     * 分页查询预约(管理端)
     */
    IPage<ReservationVO> page(Integer pageNum, Integer pageSize, Long exhibitionId, LocalDate startDate, LocalDate endDate, Integer status);

    /**
     * 查询我的预约
     */
    IPage<ReservationVO> myReservations(Integer pageNum, Integer pageSize, Long userId);

    /**
     * 创建预约
     */
    void create(ReservationDTO dto, Long userId);

    /**
     * 取消预约
     */
    void cancel(Long id, Long userId);

    /**
     * 核销预约
     */
    void checkin(Long id);

    /**
     * 管理员取消预约
     * 允许管理员取消任何预约，不需要验证用户身份
     */
    void cancelReservation(Long id);

    /**
     * 管理员签到预约
     * 允许管理员为预约签到，验证状态转换的有效性
     */
    void checkInReservation(Long id);

    /**
     * 获取展览可预约日期及剩余名额
     */
    List<Map<String, Object>> getAvailableDates(Long exhibitionId);

    /**
     * 获取可用时段
     */
    List<AvailableTimeSlotVO> getAvailableSlots(Long exhibitionId, LocalDate visitDate);

    /**
     * 根据ID查询预约详情
     */
    ReservationVO getById(Long id);
}
