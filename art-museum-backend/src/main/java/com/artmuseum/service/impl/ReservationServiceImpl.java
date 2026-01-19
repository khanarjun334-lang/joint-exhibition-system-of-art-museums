package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.DataScopeContext;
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
import com.artmuseum.vo.AvailableTimeSlotVO;
import com.artmuseum.vo.ReservationVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Autowired
    private com.artmuseum.service.ExhibitionService exhibitionService;

    /**
     * 默认时段配置
     */
    private static final List<String> DEFAULT_TIME_SLOTS = Arrays.asList(
        "09:00-11:00",
        "11:00-13:00",
        "13:00-15:00",
        "15:00-17:00"
    );

    @Override
    public IPage<ReservationVO> page(Integer pageNum, Integer pageSize, Long exhibitionId, LocalDate startDate, LocalDate endDate, Integer status) {
        Page<Reservation> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        // 应用数据范围过滤：美术馆管理员/员工只能看本馆展览的预约
        if (!DataScopeContext.isSkipFilter()) {
            Long museumId = DataScopeContext.getMuseumId();
            if (museumId != null) {
                // 查询本馆的所有展览ID
                List<Exhibition> exhibitions = exhibitionMapper.selectList(
                    new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getMuseumId, museumId)
                );
                if (exhibitions.isEmpty()) {
                    // 如果没有展览，返回空结果
                    return new Page<>(pageNum, pageSize);
                }
                List<Long> exhibitionIds = exhibitions.stream()
                    .map(Exhibition::getId)
                    .collect(java.util.stream.Collectors.toList());
                wrapper.in(Reservation::getExhibitionId, exhibitionIds);
            }
        }
        
        if (exhibitionId != null) {
            wrapper.eq(Reservation::getExhibitionId, exhibitionId);
        }
        if (startDate != null) {
            wrapper.ge(Reservation::getVisitDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Reservation::getVisitDate, endDate);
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

    /**
     * 创建预约
     * 使用 @Transactional 注解确保事务一致性
     * 使用数据库行级锁（SELECT FOR UPDATE）防止并发预约导致超额
     * 
     * 并发控制策略：
     * 1. 在事务中使用 SELECT FOR UPDATE 锁定相关预约记录
     * 2. 检查名额是否充足
     * 3. 如果充足则创建预约，否则抛出异常
     * 4. 事务提交后释放锁
     * 
     * 这种方式可以有效防止以下场景：
     * - 多个用户同时预约同一时段
     * - 最后一个名额被多人同时抢占
     * - 预约人数超过限额
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ReservationDTO dto, Long userId) {
        // 1. 检查展览是否存在
        Exhibition exhibition = exhibitionMapper.selectById(dto.getExhibitionId());
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }
        
        // 2. 验证展览状态是否为已发布(2)或进行中(3)
        // 状态: 0-草稿, 1-待审核, 2-已发布, 3-进行中, 4-已结束, 5-已拒绝
        if (exhibition.getStatus() == null || (exhibition.getStatus() != 2 && exhibition.getStatus() != 3)) {
            throw new BusinessException(ResultCode.RESERVATION_EXHIBITION_NOT_AVAILABLE);
        }
        
        // 3. 验证参观日期是否在展览展期内
        if (dto.getVisitDate() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST);
        }
        if (exhibition.getStartDate() != null && dto.getVisitDate().isBefore(exhibition.getStartDate())) {
            throw new BusinessException(ResultCode.RESERVATION_DATE_OUT_OF_RANGE);
        }
        if (exhibition.getEndDate() != null && dto.getVisitDate().isAfter(exhibition.getEndDate())) {
            throw new BusinessException(ResultCode.RESERVATION_DATE_OUT_OF_RANGE);
        }
        
        // 4. 检查参观日期是否为休息日
        if (exhibitionService.isClosedDay(dto.getExhibitionId(), dto.getVisitDate())) {
            throw new BusinessException(ResultCode.RESERVATION_CLOSED_DAY);
        }
        
        // 5. 检查是否已预约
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
        
        // 获取展览每日限额
        int dailyLimit = exhibition.getDailyLimit() != null ? exhibition.getDailyLimit() : Integer.MAX_VALUE;
        
        // 6. 验证选定的时段是否有可用容量
        // 如果提供了参观时段，检查时段名额（使用行锁）
        if (dto.getVisitTime() != null && !dto.getVisitTime().isEmpty()) {
            // 计算每个时段的限额（平均分配）
            int slotLimit = dailyLimit / DEFAULT_TIME_SLOTS.size();
            
            // 使用 SELECT FOR UPDATE 查询该时段已预约人数，锁定相关记录
            // 这样可以防止其他事务同时读取和修改，确保数据一致性
            int slotReserved = reservationMapper.countReservedByDateAndTimeWithLock(
                dto.getExhibitionId(), 
                dto.getVisitDate(), 
                dto.getVisitTime()
            );
            
            // 检查时段名额是否充足
            if (slotReserved + dto.getVisitorCount() > slotLimit) {
                throw new BusinessException(ResultCode.RESERVATION_TIME_SLOT_FULL);
            }
        } else {
            // 如果没有提供时段，检查当日总名额（使用行锁）
            int reserved = reservationMapper.countReservedByDateWithLock(
                dto.getExhibitionId(), 
                dto.getVisitDate()
            );
            if (reserved + dto.getVisitorCount() > dailyLimit) {
                throw new BusinessException(ResultCode.RESERVATION_FULL);
            }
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

    /**
     * 管理员取消预约
     * 允许管理员取消任何预约，不需要验证用户身份
     * 验证状态转换：只有"已预约"(1)状态的预约可以被取消
     */
    @Override
    public void cancelReservation(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ResultCode.RESERVATION_NOT_FOUND);
        }
        // 验证状态转换：只有已预约状态(1)可以取消
        if (reservation.getStatus() != 1) {
            throw new BusinessException(ResultCode.RESERVATION_STATUS_ERROR);
        }
        reservation.setStatus(0); // 已取消
        reservationMapper.updateById(reservation);
    }

    /**
     * 管理员签到预约
     * 允许管理员为预约签到，验证状态转换的有效性
     * 验证状态转换：只有"已预约"(1)状态的预约可以签到
     */
    @Override
    public void checkInReservation(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ResultCode.RESERVATION_NOT_FOUND);
        }
        // 验证状态转换：只有已预约状态(1)可以签到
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

    @Override
    public List<AvailableTimeSlotVO> getAvailableSlots(Long exhibitionId, LocalDate visitDate) {
        // 参数验证
        if (exhibitionId == null) {
            throw new BusinessException("展览ID不能为空");
        }
        if (visitDate == null) {
            throw new BusinessException("参观日期不能为空");
        }
        
        // 检查展览是否存在
        Exhibition exhibition = exhibitionMapper.selectById(exhibitionId);
        if (exhibition == null) {
            throw new BusinessException(ResultCode.EXHIBITION_NOT_FOUND);
        }

        // 检查日期是否在展期内
        if (exhibition.getStartDate() == null || exhibition.getEndDate() == null) {
            throw new BusinessException("展览日期未设置");
        }
        
        if (visitDate.isBefore(exhibition.getStartDate())) {
            throw new BusinessException("参观日期不能早于展览开始日期（" + exhibition.getStartDate() + "）");
        }
        
        if (visitDate.isAfter(exhibition.getEndDate())) {
            throw new BusinessException("参观日期不能晚于展览结束日期（" + exhibition.getEndDate() + "）");
        }

        List<AvailableTimeSlotVO> result = new ArrayList<>();
        
        // 获取展览每日限额
        int dailyLimit = exhibition.getDailyLimit() != null ? exhibition.getDailyLimit() : 1000;
        
        // 计算每个时段的限额（平均分配）
        int slotLimit = dailyLimit / DEFAULT_TIME_SLOTS.size();
        
        // 遍历所有时段，计算每个时段的可用名额
        for (String timeSlot : DEFAULT_TIME_SLOTS) {
            AvailableTimeSlotVO vo = new AvailableTimeSlotVO();
            vo.setTime(timeSlot);
            vo.setMaxCapacity(slotLimit);
            
            // 查询该时段已预约人数
            int currentCount = reservationMapper.countReservedByDateAndTime(exhibitionId, visitDate, timeSlot);
            vo.setCurrentCount(currentCount);
            
            // 计算剩余名额并判断是否可预约
            int remaining = slotLimit - currentCount;
            vo.setAvailable(remaining > 0);
            
            result.add(vo);
        }
        
        return result;
    }

    @Override
    public ReservationVO getById(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException(ResultCode.RESERVATION_NOT_FOUND);
        }
        return toVO(reservation);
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
