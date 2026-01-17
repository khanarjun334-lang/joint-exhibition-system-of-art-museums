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
    IPage<ReservationVO> page(Integer pageNum, Integer pageSize, Long exhibitionId, LocalDate visitDate, Integer status);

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
     * 获取展览可预约日期及剩余名额
     */
    List<Map<String, Object>> getAvailableDates(Long exhibitionId);

    /**
     * 获取可用时段
     */
    List<AvailableTimeSlotVO> getAvailableSlots(Long exhibitionId, LocalDate visitDate);
}
