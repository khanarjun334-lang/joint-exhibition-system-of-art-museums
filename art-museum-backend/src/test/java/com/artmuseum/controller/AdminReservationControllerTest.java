package com.artmuseum.controller;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.Result;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.service.ReservationService;
import com.artmuseum.vo.ReservationVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * 管理员预约控制器测试类
 * 测试管理员专用的预约管理功能
 */
@ExtendWith(MockitoExtension.class)
class AdminReservationControllerTest {

    @Mock
    private ReservationService reservationService;

    @InjectMocks
    private AdminReservationController adminReservationController;

    @Test
    void testGetById_Success() {
        // Arrange
        Long reservationId = 1L;
        ReservationVO mockVO = new ReservationVO();
        mockVO.setId(reservationId);
        mockVO.setReservationNo("R123456");
        mockVO.setExhibitionName("Test Exhibition");
        mockVO.setMuseumName("Test Museum");
        mockVO.setVisitorName("John Doe");
        mockVO.setVisitorPhone("1234567890");
        mockVO.setVisitorCount(2);
        mockVO.setVisitDate(LocalDate.of(2024, 1, 15));
        mockVO.setVisitTime("09:00-11:00");
        mockVO.setStatus(1);
        mockVO.setStatusText("已预约");
        
        when(reservationService.getById(eq(reservationId))).thenReturn(mockVO);

        // Act
        Result<ReservationVO> result = adminReservationController.getById(reservationId);

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(reservationId, result.getData().getId());
        assertEquals("Test Exhibition", result.getData().getExhibitionName());
        assertEquals("Test Museum", result.getData().getMuseumName());
        assertEquals("John Doe", result.getData().getVisitorName());
        assertEquals("1234567890", result.getData().getVisitorPhone());
        assertEquals(2, result.getData().getVisitorCount());
        verify(reservationService, times(1)).getById(eq(reservationId));
    }

    @Test
    void testGetById_ReservationNotFound() {
        // Arrange
        Long reservationId = 999L;
        when(reservationService.getById(eq(reservationId)))
            .thenThrow(new BusinessException(ResultCode.RESERVATION_NOT_FOUND));

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            adminReservationController.getById(reservationId);
        });
        verify(reservationService, times(1)).getById(eq(reservationId));
    }

    @Test
    void testGetById_AllFieldsPopulated() {
        // Arrange - test that all visitor information and contact details are displayed
        Long reservationId = 1L;
        ReservationVO mockVO = new ReservationVO();
        mockVO.setId(reservationId);
        mockVO.setReservationNo("R123456789");
        mockVO.setUserId(100L);
        mockVO.setUsername("testuser");
        mockVO.setExhibitionId(50L);
        mockVO.setExhibitionName("Modern Art Exhibition");
        mockVO.setMuseumName("National Art Museum");
        mockVO.setVisitDate(LocalDate.of(2024, 2, 20));
        mockVO.setVisitTime("13:00-15:00");
        mockVO.setVisitorName("Jane Smith");
        mockVO.setVisitorPhone("9876543210");
        mockVO.setVisitorCount(3);
        mockVO.setRemarks("Family visit");
        mockVO.setStatus(1);
        mockVO.setStatusText("已预约");
        
        when(reservationService.getById(eq(reservationId))).thenReturn(mockVO);

        // Act
        Result<ReservationVO> result = adminReservationController.getById(reservationId);

        // Assert - verify all fields are present
        assertNotNull(result);
        ReservationVO vo = result.getData();
        assertNotNull(vo);
        assertEquals(reservationId, vo.getId());
        assertEquals("R123456789", vo.getReservationNo());
        assertEquals(100L, vo.getUserId());
        assertEquals("testuser", vo.getUsername());
        assertEquals(50L, vo.getExhibitionId());
        assertEquals("Modern Art Exhibition", vo.getExhibitionName());
        assertEquals("National Art Museum", vo.getMuseumName());
        assertEquals(LocalDate.of(2024, 2, 20), vo.getVisitDate());
        assertEquals("13:00-15:00", vo.getVisitTime());
        assertEquals("Jane Smith", vo.getVisitorName());
        assertEquals("9876543210", vo.getVisitorPhone());
        assertEquals(3, vo.getVisitorCount());
        assertEquals("Family visit", vo.getRemarks());
        assertEquals(1, vo.getStatus());
        assertEquals("已预约", vo.getStatusText());
        verify(reservationService, times(1)).getById(eq(reservationId));
    }

    @Test
    void testCancelReservation_Success() {
        // Arrange
        Long reservationId = 1L;
        doNothing().when(reservationService).cancelReservation(eq(reservationId));

        // Act
        Result<Void> result = adminReservationController.cancelReservation(reservationId);

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(reservationService, times(1)).cancelReservation(eq(reservationId));
    }

    @Test
    void testCancelReservation_ReservationNotFound() {
        // Arrange
        Long reservationId = 999L;
        doThrow(new BusinessException(ResultCode.RESERVATION_NOT_FOUND))
            .when(reservationService).cancelReservation(eq(reservationId));

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            adminReservationController.cancelReservation(reservationId);
        });
        verify(reservationService, times(1)).cancelReservation(eq(reservationId));
    }

    @Test
    void testCancelReservation_InvalidStatus() {
        // Arrange
        Long reservationId = 1L;
        doThrow(new BusinessException(ResultCode.RESERVATION_STATUS_ERROR))
            .when(reservationService).cancelReservation(eq(reservationId));

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            adminReservationController.cancelReservation(reservationId);
        });
        verify(reservationService, times(1)).cancelReservation(eq(reservationId));
    }

    @Test
    void testCheckInReservation_Success() {
        // Arrange
        Long reservationId = 1L;
        doNothing().when(reservationService).checkInReservation(eq(reservationId));

        // Act
        Result<Void> result = adminReservationController.checkInReservation(reservationId);

        // Assert
        assertNotNull(result);
        assertEquals(200, result.getCode());
        verify(reservationService, times(1)).checkInReservation(eq(reservationId));
    }

    @Test
    void testCheckInReservation_ReservationNotFound() {
        // Arrange
        Long reservationId = 999L;
        doThrow(new BusinessException(ResultCode.RESERVATION_NOT_FOUND))
            .when(reservationService).checkInReservation(eq(reservationId));

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            adminReservationController.checkInReservation(reservationId);
        });
        verify(reservationService, times(1)).checkInReservation(eq(reservationId));
    }

    @Test
    void testCheckInReservation_InvalidStatus() {
        // Arrange
        Long reservationId = 1L;
        doThrow(new BusinessException(ResultCode.RESERVATION_STATUS_ERROR))
            .when(reservationService).checkInReservation(eq(reservationId));

        // Act & Assert
        assertThrows(BusinessException.class, () -> {
            adminReservationController.checkInReservation(reservationId);
        });
        verify(reservationService, times(1)).checkInReservation(eq(reservationId));
    }

    @Test
    void testCancelReservation_MultipleReservations() {
        // Arrange - test that admin can cancel multiple reservations
        Long reservationId1 = 1L;
        Long reservationId2 = 2L;
        doNothing().when(reservationService).cancelReservation(anyLong());

        // Act
        Result<Void> result1 = adminReservationController.cancelReservation(reservationId1);
        Result<Void> result2 = adminReservationController.cancelReservation(reservationId2);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(200, result1.getCode());
        assertEquals(200, result2.getCode());
        verify(reservationService, times(1)).cancelReservation(eq(reservationId1));
        verify(reservationService, times(1)).cancelReservation(eq(reservationId2));
    }

    @Test
    void testCheckInReservation_MultipleReservations() {
        // Arrange - test that admin can check in multiple reservations
        Long reservationId1 = 1L;
        Long reservationId2 = 2L;
        doNothing().when(reservationService).checkInReservation(anyLong());

        // Act
        Result<Void> result1 = adminReservationController.checkInReservation(reservationId1);
        Result<Void> result2 = adminReservationController.checkInReservation(reservationId2);

        // Assert
        assertNotNull(result1);
        assertNotNull(result2);
        assertEquals(200, result1.getCode());
        assertEquals(200, result2.getCode());
        verify(reservationService, times(1)).checkInReservation(eq(reservationId1));
        verify(reservationService, times(1)).checkInReservation(eq(reservationId2));
    }
}
