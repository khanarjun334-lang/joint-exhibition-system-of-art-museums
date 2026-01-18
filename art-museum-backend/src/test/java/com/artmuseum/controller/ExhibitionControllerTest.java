package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.service.ExhibitionService;
import com.artmuseum.vo.TimeSlotVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 展览控制器测试类
 */
@ExtendWith(MockitoExtension.class)
class ExhibitionControllerTest {

    @Mock
    private ExhibitionService exhibitionService;

    @InjectMocks
    private ExhibitionController exhibitionController;

    private List<TimeSlotVO> mockTimeSlots;

    @BeforeEach
    void setUp() {
        mockTimeSlots = new ArrayList<>();
        
        TimeSlotVO slot1 = new TimeSlotVO();
        slot1.setTimeSlot("09:00-10:00");
        slot1.setTotalCapacity(100);
        slot1.setBookedCount(20);
        slot1.setAvailableCount(80);
        slot1.setAvailable(true);
        mockTimeSlots.add(slot1);

        TimeSlotVO slot2 = new TimeSlotVO();
        slot2.setTimeSlot("10:00-11:00");
        slot2.setTotalCapacity(100);
        slot2.setBookedCount(50);
        slot2.setAvailableCount(50);
        slot2.setAvailable(true);
        mockTimeSlots.add(slot2);
    }

    @Test
    void testGetAvailableTimeSlots_Success() {
        // Mock service response
        when(exhibitionService.getAvailableTimeSlots(eq(1L), any(LocalDate.class)))
            .thenReturn(mockTimeSlots);

        // Call controller method
        Result<List<TimeSlotVO>> result = exhibitionController.getAvailableTimeSlots(1L, "2024-12-25");

        // Verify result
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(2, result.getData().size());
        
        TimeSlotVO firstSlot = result.getData().get(0);
        assertEquals("09:00-10:00", firstSlot.getTimeSlot());
        assertEquals(100, firstSlot.getTotalCapacity());
        assertEquals(20, firstSlot.getBookedCount());
        assertEquals(80, firstSlot.getAvailableCount());
        assertTrue(firstSlot.getAvailable());

        // Verify service was called with correct parameters
        verify(exhibitionService, times(1)).getAvailableTimeSlots(eq(1L), eq(LocalDate.parse("2024-12-25")));
    }

    @Test
    void testGetAvailableTimeSlots_EmptyList() {
        // Mock service returning empty list (e.g., closed day)
        when(exhibitionService.getAvailableTimeSlots(eq(1L), any(LocalDate.class)))
            .thenReturn(new ArrayList<>());

        // Call controller method
        Result<List<TimeSlotVO>> result = exhibitionController.getAvailableTimeSlots(1L, "2024-12-25");

        // Verify result
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertTrue(result.getData().isEmpty());

        // Verify service was called
        verify(exhibitionService, times(1)).getAvailableTimeSlots(eq(1L), any(LocalDate.class));
    }

    @Test
    void testGetAvailableTimeSlots_ValidDateFormat() {
        // Mock service response
        when(exhibitionService.getAvailableTimeSlots(eq(1L), any(LocalDate.class)))
            .thenReturn(mockTimeSlots);

        // Test with different date formats
        String visitDate = "2024-01-15";
        Result<List<TimeSlotVO>> result = exhibitionController.getAvailableTimeSlots(1L, visitDate);

        // Verify result
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());

        // Verify service was called with correctly parsed date
        verify(exhibitionService, times(1)).getAvailableTimeSlots(eq(1L), eq(LocalDate.parse(visitDate)));
    }

    @Test
    void testGetAvailableTimeSlots_AllSlotsFullyBooked() {
        // Create fully booked slots
        List<TimeSlotVO> fullyBookedSlots = new ArrayList<>();
        
        TimeSlotVO slot = new TimeSlotVO();
        slot.setTimeSlot("09:00-10:00");
        slot.setTotalCapacity(100);
        slot.setBookedCount(100);
        slot.setAvailableCount(0);
        slot.setAvailable(false);
        fullyBookedSlots.add(slot);

        // Mock service response
        when(exhibitionService.getAvailableTimeSlots(eq(1L), any(LocalDate.class)))
            .thenReturn(fullyBookedSlots);

        // Call controller method
        Result<List<TimeSlotVO>> result = exhibitionController.getAvailableTimeSlots(1L, "2024-12-25");

        // Verify result
        assertNotNull(result);
        assertEquals(200, result.getCode());
        assertNotNull(result.getData());
        assertEquals(1, result.getData().size());
        
        TimeSlotVO firstSlot = result.getData().get(0);
        assertEquals(0, firstSlot.getAvailableCount());
        assertFalse(firstSlot.getAvailable());
    }
}
