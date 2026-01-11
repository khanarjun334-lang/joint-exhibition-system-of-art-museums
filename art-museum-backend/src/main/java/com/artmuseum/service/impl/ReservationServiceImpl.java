package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.dto.ReservationDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.Reservation;
import com.artmuseum.entity.User;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.mapper.ReservationMapper;
import com.artmuseum.mapper.UserMapper;
import com.artmuseum.service.ReservationService;
import com.artmuseum.vo.ReservationVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 预约服务实现类
 */
@Service
public class ReservationServiceImpl implements ReservationService {

    @Autowired
    private ReservationMapper reservationMapper;

    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public IPage<ReservationVO> page(Integer pageNum, Integer pageSize, Long exhibitionId, LocalDate visitDate, Integer status) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        if (exhibitionId != null) {
            wrapper.eq(Reservation::getExhibitionId, exhibitionId);
        }
        if (visitDate != null) {
            wrapper.eq(Reservation::getVisitDate, visitDate);
        }
        if (status != null) {
            wrapper.eq(Reservation::getStatus, status);
        }
        wrapper.orderByDesc(Reservation::getCreateTime);
        IPage<Reservation> reservationPage = reservationMapper.selectPage(page, wrapper);
        return reservationPage.convert(this::toVO);
    }

    @Override
    public IPage<ReservationVO> myReservations(Integer pageNum, Integer pageSize, Long userId) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId);
        wrapper.orderByDesc(Reservation::getCreateTime);
        IPage<Reservation> reservationPage = reservationMapper.selectPage(page, wrapper);
        return reservationPage.convert(this::toVO);
    }

    @Override
    public void create(ReservationDTO dto, Long userId) {
        // 检查展览是否存在
        Exhibition exhibition = exhibitionMapper.selectById(dto.getExhibitionId());
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        // 检查是否已预约
        Long existCount = reservationMapper.selectCount(
            new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getExhibitionId, dto.getExhibitionId())
                .eq(Reservation::getVisitDate, dto.getVisitDate())
                .eq(Reservation::getStatus, 1)
        );
        if (existCount > 0) {
            throw new BusinessException(ResultCode.RESERVATION_EXISTS);
        }
        // 检查名额
        int reserved = reservationMapper.countReservedByDate(dto.getExhibitionId(), dto.getVisitDate());
        int dailyLimit = exhibition.getDailyLimit() != null ? exhibition.getDailyLimit() : Integer.MAX_VALUE;
        if (reserved + dto.getVisitorCount() > dailyLimit) {
            throw new BusinessException(ResultCode.RESERVATION_FULL);
        }
        // 创建预约
        Reservation reservation = new Reservation();
        BeanUtils.copyProperties(dto, reservation);
        reservation.setUserId(userId);
        reservation.setReservationNo(generateReservationNo());
        reservation.setStatus(1); // 已预约
        reservationMapper.insert(reservation);
    }

    @Override
    public void cancel(Long id, Long userId) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ResultCode.RESERVATION_NOT_FOUND);
        }
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        if (reservation.getStatus() != 1) {
            throw new BusinessException(ResultCode.RESERVATION_STATUS_ERROR);
        }
        reservation.setStatus(0); // 已取消
        reservationMapper.updateById(reservation);
    }

    @Override
    public void checkin(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ResultCode.RESERVATION_NOT_FOUND);
        }
        if (reservation.getStatus() != 1) {
            throw new BusinessException(ResultCode.RESERVATION_STATUS_ERROR);
        }
        reservation.setStatus(2); // 已签到
        reservationMapper.updateById(reservation);
    }

    @Override
    public List<Map<String, Object>> getAvailableDates(Long exhibitionId) {
        Exhibition exhibition = exhibitionMapper.selectById(exhibitionId);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        List<Map<String, Object>> result = new ArrayList<>();
        LocalDate startDate = exhibition.getStartDate();
        LocalDate endDate = exhibition.getEndDate();
        LocalDate today = LocalDate.now();
        
        if (startDate == null || endDate == null) {
            return result;
        }
        // 从今天或开始日期开始
        LocalDate current = startDate.isBefore(today) ? today : startDate;
        int dailyLimit = exhibition.getDailyLimit() != null ? exhibition.getDailyLimit() : Integer.MAX_VALUE;
        
        while (!current.isAfter(endDate)) {
            int reserved = reservationMapper.countReservedByDate(exhibitionId, current);
            int available = dailyLimit - reserved;
            Map<String, Object> dateInfo = new HashMap<>();
            dateInfo.put("date", current.format(DateTimeFormatter.ISO_DATE));
            dateInfo.put("available", Math.max(0, available));
            dateInfo.put("full", available <= 0);
            result.add(dateInfo);
            current = current.plusDays(1);
        }
        return result;
    }

    private ReservationVO toVO(Reservation reservation) {
        ReservationVO vo = new ReservationVO();
        BeanUtils.copyProperties(reservation, vo);
        // 获取用户名
        if (reservation.getUserId() != null) {
            User user = userMapper.selectById(reservation.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
            }
        }
        // 获取展览信息
        if (reservation.getExhibitionId() != null) {
            Exhibition exhibition = exhibitionMapper.selectById(reservation.getExhibitionId());
            if (exhibition != null) {
                vo.setExhibitionName(exhibition.getName());
                if (exhibition.getMuseumId() != null) {
                    ArtMuseum museum = artMuseumMapper.selectById(exhibition.getMuseumId());
                    if (museum != null) {
                        vo.setMuseumName(museum.getName());
                    }
                }
            }
        }
        vo.setStatusText(getStatusText(reservation.getStatus()));
        return vo;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "已取消";
            case 1: return "已预约";
            case 2: return "已签到";
            default: return "";
        }
    }

    private String generateReservationNo() {
        return "R" + System.currentTimeMillis() + String.format("%04d", new Random().nextInt(10000));
    }
}
