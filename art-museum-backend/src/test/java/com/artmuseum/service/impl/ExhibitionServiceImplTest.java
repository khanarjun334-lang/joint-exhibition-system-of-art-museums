package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.Artwork;
import com.artmuseum.entity.Exhibition;
import com.artmuseum.entity.ExhibitionArtwork;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.ArtworkMapper;
import com.artmuseum.mapper.ExhibitionArtworkMapper;
import com.artmuseum.mapper.ExhibitionMapper;
import com.artmuseum.mapper.ReservationMapper;
import com.artmuseum.vo.ArtworkVO;
import com.artmuseum.vo.ExhibitionVO;
import com.artmuseum.vo.TimeSlotVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 展览服务测试类
 */
@ExtendWith(MockitoExtension.class)
class ExhibitionServiceImplTest {

    @Mock
    private ExhibitionMapper exhibitionMapper;

    @Mock
    private ReservationMapper reservationMapper;

    @Mock
    private ExhibitionArtworkMapper exhibitionArtworkMapper;

    @Mock
    private ArtworkMapper artworkMapper;

    @Mock
    private ArtMuseumMapper artMuseumMapper;

    @InjectMocks
    private ExhibitionServiceImpl exhibitionService;

    private Exhibition exhibition;

    @BeforeEach
    void setUp() {
        exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setDailyLimit(100);
        exhibition.setDailyOpenTime("09:00-17:00");
        exhibition.setClosedDays("");
        exhibition.setStartDate(LocalDate.now());
        exhibition.setEndDate(LocalDate.now().plusDays(30));
    }

    @Test
    void testGetAvailableTimeSlots_Success() {
        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock 每个时段的预约数量
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), anyString()))
            .thenReturn(20); // 每个时段已预约20人

        // 执行查询
        LocalDate visitDate = LocalDate.now().plusDays(1);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, visitDate);

        // 验证结果
        assertNotNull(timeSlots);
        assertEquals(8, timeSlots.size()); // 09:00-17:00 共8个小时

        // 验证第一个时段
        TimeSlotVO firstSlot = timeSlots.get(0);
        assertEquals("09:00-10:00", firstSlot.getTimeSlot());
        assertEquals(100, firstSlot.getTotalCapacity());
        assertEquals(20, firstSlot.getBookedCount());
        assertEquals(80, firstSlot.getAvailableCount());
        assertTrue(firstSlot.getAvailable());

        // 验证最后一个时段
        TimeSlotVO lastSlot = timeSlots.get(7);
        assertEquals("16:00-17:00", lastSlot.getTimeSlot());
    }

    @Test
    void testGetAvailableTimeSlots_FullyBooked() {
        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock 时段已满
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), anyString()))
            .thenReturn(100); // 每个时段已预约100人（满额）

        // 执行查询
        LocalDate visitDate = LocalDate.now().plusDays(1);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, visitDate);

        // 验证结果
        assertNotNull(timeSlots);
        assertEquals(8, timeSlots.size());

        // 验证所有时段都不可用
        for (TimeSlotVO slot : timeSlots) {
            assertEquals(100, slot.getTotalCapacity());
            assertEquals(100, slot.getBookedCount());
            assertEquals(0, slot.getAvailableCount());
            assertFalse(slot.getAvailable());
        }
    }

    @Test
    void testGetAvailableTimeSlots_ClosedDay() {
        // 设置休息日为周一
        exhibition.setClosedDays("周一");
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 找一个周一的日期
        LocalDate monday = LocalDate.now();
        while (monday.getDayOfWeek() != java.time.DayOfWeek.MONDAY) {
            monday = monday.plusDays(1);
        }

        // 执行查询
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, monday);

        // 验证结果：休息日应返回空列表
        assertNotNull(timeSlots);
        assertTrue(timeSlots.isEmpty());
    }

    @Test
    void testGetAvailableTimeSlots_NoOpenTime() {
        // 设置没有开放时间
        exhibition.setDailyOpenTime(null);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行查询
        LocalDate visitDate = LocalDate.now().plusDays(1);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, visitDate);

        // 验证结果：没有开放时间应返回空列表
        assertNotNull(timeSlots);
        assertTrue(timeSlots.isEmpty());
    }

    @Test
    void testGetAvailableTimeSlots_InvalidOpenTimeFormat() {
        // 设置无效的开放时间格式
        exhibition.setDailyOpenTime("invalid-format");
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 执行查询
        LocalDate visitDate = LocalDate.now().plusDays(1);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, visitDate);

        // 验证结果：格式错误应返回空列表
        assertNotNull(timeSlots);
        assertTrue(timeSlots.isEmpty());
    }

    @Test
    void testGetAvailableTimeSlots_ExhibitionNotFound() {
        // Mock 展览不存在
        when(exhibitionMapper.selectById(1L)).thenReturn(null);

        // 执行查询，应该抛出异常
        LocalDate visitDate = LocalDate.now().plusDays(1);
        assertThrows(BusinessException.class, 
            () -> exhibitionService.getAvailableTimeSlots(1L, visitDate));
    }

    @Test
    void testGetAvailableTimeSlots_PartiallyBooked() {
        // Mock 展览存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock 不同时段有不同的预约数量
        // 注意：需要先设置通用的默认值，然后再设置特定的值
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), anyString()))
            .thenReturn(0); // 默认为0
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), eq("09:00-10:00")))
            .thenReturn(50);
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), eq("10:00-11:00")))
            .thenReturn(80);
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), eq("11:00-12:00")))
            .thenReturn(100); // 满额

        // 执行查询
        LocalDate visitDate = LocalDate.now().plusDays(1);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, visitDate);

        // 验证结果
        assertNotNull(timeSlots);
        assertEquals(8, timeSlots.size());

        // 验证第一个时段（50人已预约）
        TimeSlotVO slot1 = timeSlots.get(0);
        assertEquals("09:00-10:00", slot1.getTimeSlot());
        assertEquals(50, slot1.getBookedCount());
        assertEquals(50, slot1.getAvailableCount());
        assertTrue(slot1.getAvailable());

        // 验证第二个时段（80人已预约）
        TimeSlotVO slot2 = timeSlots.get(1);
        assertEquals("10:00-11:00", slot2.getTimeSlot());
        assertEquals(80, slot2.getBookedCount());
        assertEquals(20, slot2.getAvailableCount());
        assertTrue(slot2.getAvailable());

        // 验证第三个时段（满额）
        TimeSlotVO slot3 = timeSlots.get(2);
        assertEquals("11:00-12:00", slot3.getTimeSlot());
        assertEquals(100, slot3.getBookedCount());
        assertEquals(0, slot3.getAvailableCount());
        assertFalse(slot3.getAvailable());
    }

    @Test
    void testGetAvailableTimeSlots_DifferentOpenHours() {
        // 设置不同的开放时间
        exhibition.setDailyOpenTime("10:00-15:00");
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // Mock 预约数量
        when(reservationMapper.countReservedByDateAndTime(eq(1L), any(LocalDate.class), anyString()))
            .thenReturn(10);

        // 执行查询
        LocalDate visitDate = LocalDate.now().plusDays(1);
        List<TimeSlotVO> timeSlots = exhibitionService.getAvailableTimeSlots(1L, visitDate);

        // 验证结果
        assertNotNull(timeSlots);
        assertEquals(5, timeSlots.size()); // 10:00-15:00 共5个小时

        // 验证第一个时段
        assertEquals("10:00-11:00", timeSlots.get(0).getTimeSlot());
        // 验证最后一个时段
        assertEquals("14:00-15:00", timeSlots.get(4).getTimeSlot());
    }

    @Test
    void testIsClosedDay_Monday() {
        exhibition.setClosedDays("周一");
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 找一个周一的日期
        LocalDate monday = LocalDate.now();
        while (monday.getDayOfWeek() != java.time.DayOfWeek.MONDAY) {
            monday = monday.plusDays(1);
        }

        // 验证周一是休息日
        assertTrue(exhibitionService.isClosedDay(1L, monday));

        // 验证周二不是休息日
        LocalDate tuesday = monday.plusDays(1);
        assertFalse(exhibitionService.isClosedDay(1L, tuesday));
    }

    @Test
    void testIsClosedDay_NoClosedDays() {
        exhibition.setClosedDays(null);
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);

        // 验证任何日期都不是休息日
        LocalDate anyDate = LocalDate.now();
        assertFalse(exhibitionService.isClosedDay(1L, anyDate));
    }

    @Test
    void testGetArtworks_WithSortOrder() {
        // 准备测试数据
        ExhibitionArtwork ea1 = new ExhibitionArtwork();
        ea1.setExhibitionId(1L);
        ea1.setArtworkId(101L);
        ea1.setSort(2);

        ExhibitionArtwork ea2 = new ExhibitionArtwork();
        ea2.setExhibitionId(1L);
        ea2.setArtworkId(102L);
        ea2.setSort(1);

        ExhibitionArtwork ea3 = new ExhibitionArtwork();
        ea3.setExhibitionId(1L);
        ea3.setArtworkId(103L);
        ea3.setSort(3);

        List<ExhibitionArtwork> relations = Arrays.asList(ea2, ea1, ea3); // 按sort排序：1, 2, 3

        Artwork artwork1 = new Artwork();
        artwork1.setId(101L);
        artwork1.setName("艺术品A");
        artwork1.setAuthor("作者A");
        artwork1.setCoverImage("image1.jpg");

        Artwork artwork2 = new Artwork();
        artwork2.setId(102L);
        artwork2.setName("艺术品B");
        artwork2.setAuthor("作者B");
        artwork2.setCoverImage("image2.jpg");

        Artwork artwork3 = new Artwork();
        artwork3.setId(103L);
        artwork3.setName("艺术品C");
        artwork3.setAuthor("作者C");
        artwork3.setCoverImage("image3.jpg");

        List<Artwork> artworks = Arrays.asList(artwork1, artwork2, artwork3);

        // Mock 数据库查询
        when(exhibitionArtworkMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(relations);
        when(artworkMapper.selectBatchIds(anyList()))
            .thenReturn(artworks);

        // 执行查询
        List<ArtworkVO> result = exhibitionService.getArtworks(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.size());

        // 验证排序顺序：应该按sort字段排序
        assertEquals(102L, result.get(0).getId()); // sort=1
        assertEquals("艺术品B", result.get(0).getName());
        assertEquals("作者B", result.get(0).getAuthor());
        assertEquals("image2.jpg", result.get(0).getCoverImage());
        assertEquals(1, result.get(0).getSort());

        assertEquals(101L, result.get(1).getId()); // sort=2
        assertEquals("艺术品A", result.get(1).getName());
        assertEquals("作者A", result.get(1).getAuthor());
        assertEquals("image1.jpg", result.get(1).getCoverImage());
        assertEquals(2, result.get(1).getSort());

        assertEquals(103L, result.get(2).getId()); // sort=3
        assertEquals("艺术品C", result.get(2).getName());
        assertEquals("作者C", result.get(2).getAuthor());
        assertEquals("image3.jpg", result.get(2).getCoverImage());
        assertEquals(3, result.get(2).getSort());
    }

    @Test
    void testGetArtworks_EmptyList() {
        // Mock 空列表
        when(exhibitionArtworkMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList());

        // 执行查询
        List<ArtworkVO> result = exhibitionService.getArtworks(1L);

        // 验证结果
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void testGetById_IncludesMuseumName() {
        // 准备测试数据
        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setMuseumId(100L);
        exhibition.setStatus(2);
        exhibition.setDailyLimit(100);

        ArtMuseum museum = new ArtMuseum();
        museum.setId(100L);
        museum.setName("国家美术馆");

        // Mock 数据库查询
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(100L)).thenReturn(museum);
        when(exhibitionArtworkMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList());

        // 执行查询
        ExhibitionVO result = exhibitionService.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试展览", result.getName());
        assertEquals(100L, result.getMuseumId());
        assertEquals("国家美术馆", result.getMuseumName());

        // 验证调用了正确的mapper方法
        verify(exhibitionMapper).selectById(1L);
        verify(artMuseumMapper).selectById(100L);
    }

    @Test
    void testGetById_MuseumNameNullWhenMuseumIdNull() {
        // 准备测试数据 - 没有关联美术馆
        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setMuseumId(null);
        exhibition.setStatus(2);

        // Mock 数据库查询
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(exhibitionArtworkMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList());

        // 执行查询
        ExhibitionVO result = exhibitionService.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试展览", result.getName());
        assertNull(result.getMuseumId());
        assertNull(result.getMuseumName());

        // 验证没有调用artMuseumMapper
        verify(exhibitionMapper).selectById(1L);
        verify(artMuseumMapper, never()).selectById(any());
    }

    @Test
    void testGetById_MuseumNameNullWhenMuseumNotFound() {
        // 准备测试数据 - 美术馆ID存在但查询不到
        Exhibition exhibition = new Exhibition();
        exhibition.setId(1L);
        exhibition.setName("测试展览");
        exhibition.setMuseumId(999L);
        exhibition.setStatus(2);

        // Mock 数据库查询 - 美术馆不存在
        when(exhibitionMapper.selectById(1L)).thenReturn(exhibition);
        when(artMuseumMapper.selectById(999L)).thenReturn(null);
        when(exhibitionArtworkMapper.selectList(any(LambdaQueryWrapper.class)))
            .thenReturn(Arrays.asList());

        // 执行查询
        ExhibitionVO result = exhibitionService.getById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("测试展览", result.getName());
        assertEquals(999L, result.getMuseumId());
        assertNull(result.getMuseumName());

        // 验证调用了artMuseumMapper但返回null
        verify(exhibitionMapper).selectById(1L);
        verify(artMuseumMapper).selectById(999L);
    }

    @Test
    void testPage_IncludesMuseumName() {
        // 准备测试数据
        Exhibition exhibition1 = new Exhibition();
        exhibition1.setId(1L);
        exhibition1.setName("展览1");
        exhibition1.setMuseumId(100L);
        exhibition1.setStatus(2);

        Exhibition exhibition2 = new Exhibition();
        exhibition2.setId(2L);
        exhibition2.setName("展览2");
        exhibition2.setMuseumId(101L);
        exhibition2.setStatus(2);

        ArtMuseum museum1 = new ArtMuseum();
        museum1.setId(100L);
        museum1.setName("美术馆A");

        ArtMuseum museum2 = new ArtMuseum();
        museum2.setId(101L);
        museum2.setName("美术馆B");

        // Mock 分页查询
        Page<Exhibition> page = new Page<>(1, 10);
        page.setRecords(Arrays.asList(exhibition1, exhibition2));
        page.setTotal(2);

        when(exhibitionMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class)))
            .thenReturn(page);
        when(artMuseumMapper.selectById(100L)).thenReturn(museum1);
        when(artMuseumMapper.selectById(101L)).thenReturn(museum2);

        // 执行查询
        IPage<ExhibitionVO> result = exhibitionService.page(1, 10, null, null, null);

        // 验证结果
        assertNotNull(result);
        assertEquals(2, result.getRecords().size());

        ExhibitionVO vo1 = result.getRecords().get(0);
        assertEquals(1L, vo1.getId());
        assertEquals("展览1", vo1.getName());
        assertEquals("美术馆A", vo1.getMuseumName());

        ExhibitionVO vo2 = result.getRecords().get(1);
        assertEquals(2L, vo2.getId());
        assertEquals("展览2", vo2.getName());
        assertEquals("美术馆B", vo2.getMuseumName());

        // 验证调用了正确的mapper方法
        verify(artMuseumMapper).selectById(100L);
        verify(artMuseumMapper).selectById(101L);
    }
}
