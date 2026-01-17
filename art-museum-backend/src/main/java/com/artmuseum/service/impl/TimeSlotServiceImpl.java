package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.dto.TimeSlotDTO;
import com.artmuseum.entity.ReservationTimeSlot;
import com.artmuseum.mapper.ReservationTimeSlotMapper;
import com.artmuseum.service.TimeSlotService;
import com.artmuseum.vo.ReservationTimeSlotVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TimeSlotServiceImpl implements TimeSlotService {

    @Autowired
    private ReservationTimeSlotMapper timeSlotMapper;

    @Override
    public List<ReservationTimeSlotVO> getByExhibition(Long exhibitionId) {
        List<ReservationTimeSlot> slots = timeSlotMapper.selectList(
            new LambdaQueryWrapper<ReservationTimeSlot>()
                .eq(ReservationTimeSlot::getExhibitionId, exhibitionId)
                .orderByAsc(ReservationTimeSlot::getSlotDate)
                .orderByAsc(ReservationTimeSlot::getStartTime)
        );
        return slots.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public List<ReservationTimeSlotVO> getByExhibitionAndDate(Long exhibitionId, LocalDate date) {
        List<ReservationTimeSlot> slots = timeSlotMapper.selectList(
            new LambdaQueryWrapper<ReservationTimeSlot>()
                .eq(ReservationTimeSlot::getExhibitionId, exhibitionId)
                .eq(ReservationTimeSlot::getSlotDate, date)
                .eq(ReservationTimeSlot::getStatus, 1)
                .orderByAsc(ReservationTimeSlot::getStartTime)
        );
        return slots.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void create(TimeSlotDTO dto) {
        ReservationTimeSlot slot = new ReservationTimeSlot();
        BeanUtils.copyProperties(dto, slot);
        slot.setUsedQuota(0);
        slot.setStatus(1);
        timeSlotMapper.insert(slot);
    }

    @Override
    public void update(TimeSlotDTO dto) {
        ReservationTimeSlot slot = timeSlotMapper.selectById(dto.getId());
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        BeanUtils.copyProperties(dto, slot);
        timeSlotMapper.updateById(slot);
    }

    @Override
    public void delete(Long id) {
        timeSlotMapper.deleteById(id);
    }

    @Override
    public void increaseUsedQuota(Long id) {
        ReservationTimeSlot slot = timeSlotMapper.selectById(id);
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (slot.getUsedQuota() >= slot.getTotalQuota()) {
            throw new BusinessException("该时段预约名额已满");
        }
        slot.setUsedQuota(slot.getUsedQuota() + 1);
        timeSlotMapper.updateById(slot);
    }

    @Override
    public void decreaseUsedQuota(Long id) {
        ReservationTimeSlot slot = timeSlotMapper.selectById(id);
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (slot.getUsedQuota() > 0) {
            slot.setUsedQuota(slot.getUsedQuota() - 1);
            timeSlotMapper.updateById(slot);
        }
    }

    private ReservationTimeSlotVO toVO(ReservationTimeSlot slot) {
        ReservationTimeSlotVO vo = new ReservationTimeSlotVO();
        BeanUtils.copyProperties(slot, vo);
        vo.setRemainingQuota(slot.getTotalQuota() - slot.getUsedQuota());
        vo.setStatusText(slot.getStatus() == 1 ? "开放" : "关闭");
        return vo;
    }
}
