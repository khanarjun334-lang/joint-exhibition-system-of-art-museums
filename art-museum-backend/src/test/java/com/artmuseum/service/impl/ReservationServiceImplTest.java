package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.dto.ReservationDTO;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.Reservation;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.mapper.ReservationMapper;
import com.artmuseum.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 预约服务测试类
 */
@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private ExhibitionMapper exhibitionMapper;

    @Mock
    private ArtMuseumMapper artMuseumMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private com.artmuseum.service.ExhibitionService exhibitionService;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Exhibition exhibition;
    private ReservationDTO reservationDTO;
    private Long userId = 1L;

    @BeforeEach
    void setUp() {
        // 设置测试展览
        exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setStatus(2); // 已发布状态
        exhibition.setDailyLimit(400); // 每日限额400人
        exhibition.setStartDate(LocalDate.now());
        exhibition.setEndDate(LocalDate.now().plusDays(30));

        // 设置测试预约DTO
        reservationDTO = new ReservationDTO();
        reservationDTO.setExhibitionId(1L);
        reservationDTO.setVisitDate(LocalDate.now().plusDays(1));
        reservationDTO.setVisitorName("张三");
        reservationDTO.setVisitorPhone("13800138000");
        reservationDTO.setVisitorCount(2);
    }

    @Test
    void testCreateReservation_WithTimeSlot_Success() {
        // 设置时段
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约50人（限额100人，还有50个名额）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(50);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_WithTimeSlot_QuotaExceeded() {
        // 设置时段
        reservationDTO.setVisitTime("09:00-11:00");
        reservationDTO.setVisitorCount(10);

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约95人（限额100人，只剩5个名额，但请求10个）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(95);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_TIME_SLOT_FULL.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_WithTimeSlot_ExactlyFull() {
        // 设置时段
        reservationDTO.setVisitTime("09:00-11:00");
        reservationDTO.setVisitorCount(5);

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约95人（限额100人，正好剩5个名额）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(95);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约，应该成功
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_WithoutTimeSlot_Success() {
        // 不设置时段
        reservationDTO.setVisitTime(null);

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 当日已预约200人（限额400人）
        when(reservationMapper.countReservedByDateWithLock(eq(1L), any(LocalDate.class))).thenReturn(200);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_WithoutTimeSlot_DailyQuotaExceeded() {
        // 不设置时段
        reservationDTO.setVisitTime(null);
        reservationDTO.setVisitorCount(10);

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 当日已预约395人（限额400人，只剩5个名额）
        when(reservationMapper.countReservedByDateWithLock(eq(1L), any(LocalDate.class))).thenReturn(395);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_FULL.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionNotFound() {
        // Mock 展览不存在
        when(exhibitionMapper.selectById(1L)).thenReturn(null);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.EXHIBITION_NOT_FOUND.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_AlreadyReserved() {
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户已预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(1L);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_EXISTS.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_EmptyTimeSlot_UsesDailyLimit() {
        // 设置空字符串时段
        reservationDTO.setVisitTime("");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 当日已预约200人（限额400人）
        when(reservationMapper.countReservedByDateWithLock(eq(1L), any(LocalDate.class))).thenReturn(200);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证使用了每日限额检查而不是时段限额检查
        verify(reservationMapper, times(1)).countReservedByDateWithLock(eq(1L), any(LocalDate.class));
        verify(reservationMapper, never()).countReservedByDateAndTimeWithLock(anyLong(), any(LocalDate.class), anyString());
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_WithTimeSlotAndRemarks_Success() {
        // 设置时段和备注
        reservationDTO.setVisitTime("13:00-15:00");
        reservationDTO.setRemarks("需要轮椅通道，有两位老人同行");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约30人（限额100人）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("13:00-15:00")
        )).thenReturn(30);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            // 验证visitTime和remarks字段被正确设置
            assertEquals("13:00-15:00", reservation.getVisitTime());
            assertEquals("需要轮椅通道，有两位老人同行", reservation.getRemarks());
            return 1;
        });

        // 执行创建预约
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    // ==================== 取消预约测试 ====================

    @Test
    void testCancelReservation_Success() {
        // 创建一个已预约状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(1); // 已预约
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setVisitTime("09:00-11:00");

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // Mock 更新成功
        when(reservationMapper.updateById(any(Reservation.class))).thenReturn(1);

        // 执行取消预约
        assertDoesNotThrow(() -> reservationService.cancel(1L, userId));

        // 验证状态被更新为0（已取消）
        verify(reservationMapper, times(1)).updateById(argThat(r -> 
            r.getId().equals(1L) && r.getStatus() == 0
        ));
    }

    @Test
    void testCancelReservation_NotFound() {
        // Mock 预约不存在
        when(reservationMapper.selectById(1L)).thenReturn(null);

        // 执行取消预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancel(1L, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_NOT_FOUND.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCancelReservation_NotOwner() {
        // 创建一个属于其他用户的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(999L); // 不同的用户ID
        reservation.setExhibitionId(1L);
        reservation.setStatus(1); // 已预约

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行取消预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancel(1L, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.FORBIDDEN.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCancelReservation_AlreadyCancelled() {
        // 创建一个已取消状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(0); // 已取消

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行取消预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancel(1L, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_STATUS_ERROR.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCancelReservation_AlreadyCheckedIn() {
        // 创建一个已签到状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(2); // 已签到

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行取消预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancel(1L, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_STATUS_ERROR.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCancelReservation_WithTimeSlot_Success() {
        // 创建一个带时段的已预约状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(1); // 已预约
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setVisitTime("13:00-15:00");
        reservation.setRemarks("需要轮椅通道");

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // Mock 更新成功
        when(reservationMapper.updateById(any(Reservation.class))).thenReturn(1);

        // 执行取消预约
        assertDoesNotThrow(() -> reservationService.cancel(1L, userId));

        // 验证状态被更新为0（已取消），其他字段保持不变
        verify(reservationMapper, times(1)).updateById(argThat(r -> 
            r.getId().equals(1L) && 
            r.getStatus() == 0 &&
            r.getVisitTime().equals("13:00-15:00") &&
            r.getRemarks().equals("需要轮椅通道")
        ));
    }

    // ==================== 新增：展览状态验证测试 ====================

    @Test
    void testCreateReservation_ExhibitionStatusDraft_ShouldFail() {
        // 设置展览状态为草稿(0)
        exhibition.setStatus(0);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_EXHIBITION_NOT_AVAILABLE.getCode(), exception.getCode());
        assertEquals("展览当前不可预约", exception.getMessage());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionStatusPendingAudit_ShouldFail() {
        // 设置展览状态为待审核(1)
        exhibition.setStatus(1);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_EXHIBITION_NOT_AVAILABLE.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionStatusPublished_ShouldSucceed() {
        // 设置展览状态为已发布(2)
        exhibition.setStatus(2);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约50人（限额100人）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(50);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约，应该成功
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionStatusInProgress_ShouldSucceed() {
        // 设置展览状态为进行中(3)
        exhibition.setStatus(3);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约50人（限额100人）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(50);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约，应该成功
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionStatusEnded_ShouldFail() {
        // 设置展览状态为已结束(4)
        exhibition.setStatus(4);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_EXHIBITION_NOT_AVAILABLE.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionStatusRejected_ShouldFail() {
        // 设置展览状态为已拒绝(5)
        exhibition.setStatus(5);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_EXHIBITION_NOT_AVAILABLE.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_ExhibitionStatusNull_ShouldFail() {
        // 设置展览状态为null
        exhibition.setStatus(null);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_EXHIBITION_NOT_AVAILABLE.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    // ==================== 新增：日期范围验证测试 ====================

    @Test
    void testCreateReservation_VisitDateBeforeStartDate_ShouldFail() {
        // 设置参观日期早于展览开始日期
        exhibition.setStartDate(LocalDate.now().plusDays(10));
        exhibition.setEndDate(LocalDate.now().plusDays(30));
        reservationDTO.setVisitDate(LocalDate.now().plusDays(5));
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_DATE_OUT_OF_RANGE.getCode(), exception.getCode());
        assertEquals("参观日期不在展览展期内", exception.getMessage());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_VisitDateAfterEndDate_ShouldFail() {
        // 设置参观日期晚于展览结束日期
        exhibition.setStartDate(LocalDate.now());
        exhibition.setEndDate(LocalDate.now().plusDays(10));
        reservationDTO.setVisitDate(LocalDate.now().plusDays(15));
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_DATE_OUT_OF_RANGE.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_VisitDateOnStartDate_ShouldSucceed() {
        // 设置参观日期等于展览开始日期
        LocalDate startDate = LocalDate.now().plusDays(5);
        exhibition.setStartDate(startDate);
        exhibition.setEndDate(LocalDate.now().plusDays(30));
        reservationDTO.setVisitDate(startDate);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约50人（限额100人）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(50);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约，应该成功
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_VisitDateOnEndDate_ShouldSucceed() {
        // 设置参观日期等于展览结束日期
        LocalDate endDate = LocalDate.now().plusDays(30);
        exhibition.setStartDate(LocalDate.now());
        exhibition.setEndDate(endDate);
        reservationDTO.setVisitDate(endDate);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约50人（限额100人）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(50);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约，应该成功
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    @Test
    void testCreateReservation_VisitDateWithinRange_ShouldSucceed() {
        // 设置参观日期在展览日期范围内
        exhibition.setStartDate(LocalDate.now());
        exhibition.setEndDate(LocalDate.now().plusDays(30));
        reservationDTO.setVisitDate(LocalDate.now().plusDays(15));
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 false
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(false);

        // Mock 用户未预约过
        when(reservationMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(0L);

        // Mock 时段已预约50人（限额100人）
        when(reservationMapper.countReservedByDateAndTimeWithLock(
            eq(1L), 
            any(LocalDate.class), 
            eq("09:00-11:00")
        )).thenReturn(50);

        // Mock 插入成功
        when(reservationMapper.insert(any(Reservation.class))).thenReturn(1);

        // 执行创建预约，应该成功
        assertDoesNotThrow(() -> reservationService.create(reservationDTO, userId));

        // 验证插入被调用
        verify(reservationMapper, times(1)).insert(any(Reservation.class));
    }

    // ==================== 新增：休息日验证测试 ====================

    @Test
    void testCreateReservation_OnClosedDay_ShouldFail() {
        // 设置参观日期为休息日
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock ExhibitionService.isClosedDay 返回 true（是休息日）
        when(exhibitionService.isClosedDay(eq(1L), any(LocalDate.class))).thenReturn(true);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_CLOSED_DAY.getCode(), exception.getCode());
        assertEquals("该日期为休息日，美术馆不开放", exception.getMessage());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
        // 验证没有检查名额（因为在休息日检查之前就失败了）
        verify(reservationMapper, never()).countReservedByDateAndTimeWithLock(anyLong(), any(LocalDate.class), anyString());
    }

    @Test
    void testCreateReservation_VisitDateNull_ShouldFail() {
        // 设置参观日期为null
        reservationDTO.setVisitDate(null);
        reservationDTO.setVisitTime("09:00-11:00");

        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行创建预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.create(reservationDTO, userId)
        );

        // 验证异常信息
        assertEquals(ResultCode.BAD_REQUEST.getCode(), exception.getCode());

        // 验证没有插入
        verify(reservationMapper, never()).insert(any(Reservation.class));
    }

    // ==================== 新增：管理员取消预约测试 ====================

    @Test
    void testCancelReservation_Admin_Success() {
        // 创建一个已预约状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(999L); // 不同的用户ID
        reservation.setExhibitionId(1L);
        reservation.setStatus(1); // 已预约
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setVisitTime("09:00-11:00");

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // Mock 更新成功
        when(reservationMapper.updateById(any(Reservation.class))).thenReturn(1);

        // 执行管理员取消预约（不需要验证用户身份）
        assertDoesNotThrow(() -> reservationService.cancelReservation(1L));

        // 验证状态被更新为0（已取消）
        verify(reservationMapper, times(1)).updateById(argThat(r -> 
            r.getId().equals(1L) && r.getStatus() == 0
        ));
    }

    @Test
    void testCancelReservation_Admin_NotFound() {
        // Mock 预约不存在
        when(reservationMapper.selectById(1L)).thenReturn(null);

        // 执行管理员取消预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancelReservation(1L)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_NOT_FOUND.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCancelReservation_Admin_AlreadyCancelled() {
        // 创建一个已取消状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(0); // 已取消

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行管理员取消预约，应该抛出异常（状态转换无效）
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancelReservation(1L)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_STATUS_ERROR.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCancelReservation_Admin_AlreadyCheckedIn() {
        // 创建一个已签到状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(2); // 已签到

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行管理员取消预约，应该抛出异常（状态转换无效）
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.cancelReservation(1L)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_STATUS_ERROR.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    // ==================== 新增：管理员签到预约测试 ====================

    @Test
    void testCheckInReservation_Admin_Success() {
        // 创建一个已预约状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(1); // 已预约
        reservation.setVisitDate(LocalDate.now());
        reservation.setVisitTime("09:00-11:00");

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // Mock 更新成功
        when(reservationMapper.updateById(any(Reservation.class))).thenReturn(1);

        // 执行管理员签到预约
        assertDoesNotThrow(() -> reservationService.checkInReservation(1L));

        // 验证状态被更新为2（已签到）
        verify(reservationMapper, times(1)).updateById(argThat(r -> 
            r.getId().equals(1L) && r.getStatus() == 2
        ));
    }

    @Test
    void testCheckInReservation_Admin_NotFound() {
        // Mock 预约不存在
        when(reservationMapper.selectById(1L)).thenReturn(null);

        // 执行管理员签到预约，应该抛出异常
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.checkInReservation(1L)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_NOT_FOUND.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCheckInReservation_Admin_AlreadyCancelled() {
        // 创建一个已取消状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(0); // 已取消

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行管理员签到预约，应该抛出异常（状态转换无效）
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.checkInReservation(1L)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_STATUS_ERROR.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    @Test
    void testCheckInReservation_Admin_AlreadyCheckedIn() {
        // 创建一个已签到状态的预约
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setStatus(2); // 已签到

        // Mock 查询预约
        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行管理员签到预约，应该抛出异常（状态转换无效）
        BusinessException exception = assertThrows(
            BusinessException.class,
            () -> reservationService.checkInReservation(1L)
        );

        // 验证异常信息
        assertEquals(ResultCode.RESERVATION_STATUS_ERROR.getCode(), exception.getCode());

        // 验证没有更新
        verify(reservationMapper, never()).updateById(any(Reservation.class));
    }

    // ==================== 新增：预约显示完整性测试 (Task 8.1) ====================

    @Test
    void testToVO_AllFieldsPopulated() {
        // 创建一个完整的预约实体
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setReservationNo("R123456789");
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setVisitTime("09:00-11:00");
        reservation.setVisitorName("张三");
        reservation.setVisitorPhone("13800138000");
        reservation.setVisitorCount(2);
        reservation.setRemarks("需要轮椅通道");
        reservation.setStatus(1); // 已预约

        // 创建用户实体
        com.artmuseum.entity.User user = new com.artmuseum.entity.User();
        user.setId(userId);
        user.setUsername("testuser");

        // 创建展览实体
        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setMuseumId(1L);

        // 创建美术馆实体
        com.artmuseum.entity.ArtMuseum museum = new com.artmuseum.entity.ArtMuseum();
        museum.setId(1L);
        museum.setName("测试美术馆");

        // Mock 查询
        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(userMapper.selectById(userId)).thenReturn(user);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(1L)).thenReturn(museum);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证所有字段都被正确填充
        // Requirements 4.1: 展览名称
        assertNotNull(vo.getExhibitionName(), "Exhibition name should not be null");
        assertEquals("测试展览", vo.getExhibitionName(), "Exhibition name should match");

        // Requirements 4.2: 美术馆名称
        assertNotNull(vo.getMuseumName(), "Museum name should not be null");
        assertEquals("测试美术馆", vo.getMuseumName(), "Museum name should match");

        // Requirements 4.3: 参观日期
        assertNotNull(vo.getVisitDate(), "Visit date should not be null");
        assertEquals(LocalDate.now().plusDays(1), vo.getVisitDate(), "Visit date should match");

        // Requirements 4.4: 参观时段
        assertNotNull(vo.getVisitTime(), "Visit time should not be null");
        assertEquals("09:00-11:00", vo.getVisitTime(), "Visit time should match");

        // Requirements 4.5: 状态文本（人类可读）
        assertNotNull(vo.getStatusText(), "Status text should not be null");
        assertEquals("已预约", vo.getStatusText(), "Status text should be human-readable");

        // 验证其他字段也被正确填充
        assertEquals(1L, vo.getId());
        assertEquals("R123456789", vo.getReservationNo());
        assertEquals(userId, vo.getUserId());
        assertEquals("testuser", vo.getUsername());
        assertEquals(1L, vo.getExhibitionId());
        assertEquals("张三", vo.getVisitorName());
        assertEquals("13800138000", vo.getVisitorPhone());
        assertEquals(2, vo.getVisitorCount());
        assertEquals("需要轮椅通道", vo.getRemarks());
        assertEquals(1, vo.getStatus());
    }

    @Test
    void testToVO_StatusTextMapping() {
        // 测试所有状态的文本映射
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));

        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");

        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 测试状态 0: 已取消
        reservation.setStatus(0);
        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        com.artmuseum.vo.ReservationVO vo0 = reservationService.getById(1L);
        assertEquals("已取消", vo0.getStatusText(), "Status 0 should map to '已取消'");

        // 测试状态 1: 已预约
        reservation.setStatus(1);
        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        com.artmuseum.vo.ReservationVO vo1 = reservationService.getById(1L);
        assertEquals("已预约", vo1.getStatusText(), "Status 1 should map to '已预约'");

        // 测试状态 2: 已签到
        reservation.setStatus(2);
        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        com.artmuseum.vo.ReservationVO vo2 = reservationService.getById(1L);
        assertEquals("已签到", vo2.getStatusText(), "Status 2 should map to '已签到'");
    }

    @Test
    void testToVO_WithNullVisitTime() {
        // 测试当visitTime为null时的处理
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setVisitTime(null); // 没有指定时段
        reservation.setStatus(1);

        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setMuseumId(1L);

        com.artmuseum.entity.ArtMuseum museum = new com.artmuseum.entity.ArtMuseum();
        museum.setId(1L);
        museum.setName("测试美术馆");

        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(1L)).thenReturn(museum);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证visitTime为null时，VO中也应该是null（前端会显示为"全天"）
        assertNull(vo.getVisitTime(), "Visit time should be null when not specified");

        // 验证其他必需字段仍然被正确填充
        assertEquals("测试展览", vo.getExhibitionName());
        assertEquals("测试美术馆", vo.getMuseumName());
        assertNotNull(vo.getVisitDate());
        assertEquals("已预约", vo.getStatusText());
    }

    // ==================== 新增：预约VO关系数据加载测试 (Task 9.2) ====================

    @Test
    void testToVO_ExhibitionNameLoaded() {
        // 测试展览名称是否正确加载
        // Requirements 9.2: 预约系统应从展览实体加载展览名称
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setStatus(1);

        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("印象派大师作品展");
        exhibition.setMuseumId(1L);

        com.artmuseum.entity.ArtMuseum museum = new com.artmuseum.entity.ArtMuseum();
        museum.setId(1L);
        museum.setName("国家美术馆");

        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(1L)).thenReturn(museum);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证展览名称被正确加载
        assertNotNull(vo.getExhibitionName(), "Exhibition name should be loaded");
        assertEquals("印象派大师作品展", vo.getExhibitionName(), "Exhibition name should match the exhibition entity");
        
        // 验证exhibitionMapper.selectById被调用
        verify(exhibitionMapper, times(1)).selectById(1L);
    }

    @Test
    void testToVO_MuseumNameLoadedThroughExhibition() {
        // 测试美术馆名称是否通过展览关系正确加载
        // Requirements 9.3: 美术馆名称应通过展览关系加载
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setStatus(1);

        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("当代艺术展");
        exhibition.setMuseumId(2L); // 关联到美术馆ID 2

        com.artmuseum.entity.ArtMuseum museum = new com.artmuseum.entity.ArtMuseum();
        museum.setId(2L);
        museum.setName("现代艺术博物馆");

        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(2L)).thenReturn(museum);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证美术馆名称通过展览关系被正确加载
        assertNotNull(vo.getMuseumName(), "Museum name should be loaded through exhibition relationship");
        assertEquals("现代艺术博物馆", vo.getMuseumName(), "Museum name should match the museum entity");
        
        // 验证加载顺序：先加载展览，再通过展览的museumId加载美术馆
        verify(exhibitionMapper, times(1)).selectById(1L);
        verify(artMuseumMapper, times(1)).selectById(2L);
    }

    @Test
    void testToVO_ExhibitionNameNull_WhenExhibitionNotFound() {
        // 测试当展览不存在时，展览名称应为null
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(999L); // 不存在的展览ID
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setStatus(1);

        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(exhibitionMapper.selectById(999L)).thenReturn(null); // 展览不存在

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证展览名称为null
        assertNull(vo.getExhibitionName(), "Exhibition name should be null when exhibition not found");
        assertNull(vo.getMuseumName(), "Museum name should be null when exhibition not found");
    }

    @Test
    void testToVO_MuseumNameNull_WhenMuseumNotFound() {
        // 测试当美术馆不存在时，美术馆名称应为null
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setStatus(1);

        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setMuseumId(999L); // 不存在的美术馆ID

        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(999L)).thenReturn(null); // 美术馆不存在

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证展览名称存在，但美术馆名称为null
        assertEquals("测试展览", vo.getExhibitionName(), "Exhibition name should be loaded");
        assertNull(vo.getMuseumName(), "Museum name should be null when museum not found");
    }

    @Test
    void testToVO_MuseumNameNull_WhenExhibitionHasNoMuseum() {
        // 测试当展览没有关联美术馆时，美术馆名称应为null
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(1L);
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setStatus(1);

        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("独立展览");
        exhibition.setMuseumId(null); // 没有关联美术馆

        when(reservationMapper.selectById(1L)).thenReturn(reservation);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证展览名称存在，但美术馆名称为null
        assertEquals("独立展览", vo.getExhibitionName(), "Exhibition name should be loaded");
        assertNull(vo.getMuseumName(), "Museum name should be null when exhibition has no museum");
        
        // 验证artMuseumMapper.selectById没有被调用
        verify(artMuseumMapper, never()).selectById(any());
    }

    @Test
    void testToVO_BothNamesPopulated_MultipleReservations() {
        // 测试多个预约的展览名称和美术馆名称都被正确填充
        // 模拟分页查询场景
        Reservation reservation1 = new Reservation();
        reservation1.setId(1L);
        reservation1.setUserId(userId);
        reservation1.setExhibitionId(1L);
        reservation1.setVisitDate(LocalDate.now().plusDays(1));
        reservation1.setStatus(1);

        Reservation reservation2 = new Reservation();
        reservation2.setId(2L);
        reservation2.setUserId(userId);
        reservation2.setExhibitionId(2L);
        reservation2.setVisitDate(LocalDate.now().plusDays(2));
        reservation2.setStatus(1);

        Exhibition exhibition1 = new Exhibition();
        exhibition1.setId(1L);
        exhibition1.setName("展览A");
        exhibition1.setMuseumId(1L);

        Exhibition exhibition2 = new Exhibition();
        exhibition2.setId(2L);
        exhibition2.setName("展览B");
        exhibition2.setMuseumId(2L);

        com.artmuseum.entity.ArtMuseum museum1 = new com.artmuseum.entity.ArtMuseum();
        museum1.setId(1L);
        museum1.setName("美术馆A");

        com.artmuseum.entity.ArtMuseum museum2 = new com.artmuseum.entity.ArtMuseum();
        museum2.setId(2L);
        museum2.setName("美术馆B");

        when(reservationMapper.selectById(1L)).thenReturn(reservation1);
        when(reservationMapper.selectById(2L)).thenReturn(reservation2);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition1);
        when(exhibitionMapper.selectById(2L)).thenReturn(exhibition2);
        when(artMuseumMapper.selectById(1L)).thenReturn(museum1);
        when(artMuseumMapper.selectById(2L)).thenReturn(museum2);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo1 = reservationService.getById(1L);
        com.artmuseum.vo.ReservationVO vo2 = reservationService.getById(2L);

        // 验证第一个预约的名称
        assertEquals("展览A", vo1.getExhibitionName(), "First reservation should have correct exhibition name");
        assertEquals("美术馆A", vo1.getMuseumName(), "First reservation should have correct museum name");

        // 验证第二个预约的名称
        assertEquals("展览B", vo2.getExhibitionName(), "Second reservation should have correct exhibition name");
        assertEquals("美术馆B", vo2.getMuseumName(), "Second reservation should have correct museum name");
    }

    @Test
    void testToVO_ExhibitionIdNull_NoRelationshipLoading() {
        // 测试当预约没有展览ID时，不应尝试加载关系数据
        Reservation reservation = new Reservation();
        reservation.setId(1L);
        reservation.setUserId(userId);
        reservation.setExhibitionId(null); // 没有展览ID
        reservation.setVisitDate(LocalDate.now().plusDays(1));
        reservation.setStatus(1);

        when(reservationMapper.selectById(1L)).thenReturn(reservation);

        // 执行转换
        com.artmuseum.vo.ReservationVO vo = reservationService.getById(1L);

        // 验证展览名称和美术馆名称都为null
        assertNull(vo.getExhibitionName(), "Exhibition name should be null when exhibitionId is null");
        assertNull(vo.getMuseumName(), "Museum name should be null when exhibitionId is null");
        
        // 验证没有尝试加载展览和美术馆
        verify(exhibitionMapper, never()).selectById(any());
        verify(artMuseumMapper, never()).selectById(any());
    }
}
