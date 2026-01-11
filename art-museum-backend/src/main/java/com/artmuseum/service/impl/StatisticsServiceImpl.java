package com.artmuseum.service.impl;

import com.artmuseum.entity.*;
import com.artmuseum.mapper.*;
import com.artmuseum.service.StatisticsService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private ArtworkMapper artworkMapper;

    @Autowired
    private ExhibitionMapper exhibitionMapper;

    @Autowired
    private ReservationMapper reservationMapper;

    @Override
    public Map<String, Object> getDashboard() {
        Map<String, Object> result = new HashMap<>();
        
        // 用户总数
        Long userCount = userMapper.selectCount(new LambdaQueryWrapper<User>());
        result.put("userCount", userCount);
        
        // 美术馆总数
        Long museumCount = artMuseumMapper.selectCount(new LambdaQueryWrapper<ArtMuseum>());
        result.put("museumCount", museumCount);
        
        // 艺术品总数
        Long artworkCount = artworkMapper.selectCount(new LambdaQueryWrapper<Artwork>());
        result.put("artworkCount", artworkCount);
        
        // 展览总数
        Long exhibitionCount = exhibitionMapper.selectCount(new LambdaQueryWrapper<Exhibition>());
        result.put("exhibitionCount", exhibitionCount);
        
        // 进行中展览数
        Long ongoingExhibitionCount = exhibitionMapper.selectCount(
            new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 2)
        );
        result.put("ongoingExhibitionCount", ongoingExhibitionCount);
        
        // 今日预约数
        Long todayReservationCount = reservationMapper.selectCount(
            new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getVisitDate, LocalDate.now())
                .eq(Reservation::getStatus, 1)
        );
        result.put("todayReservationCount", todayReservationCount);
        
        return result;
    }

    @Override
    public Map<String, Object> getExhibitionStats() {
        Map<String, Object> result = new HashMap<>();
        
        // 各状态展览数量
        Map<String, Long> statusStats = new HashMap<>();
        statusStats.put("draft", exhibitionMapper.selectCount(
            new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 0)));
        statusStats.put("published", exhibitionMapper.selectCount(
            new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 1)));
        statusStats.put("ongoing", exhibitionMapper.selectCount(
            new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 2)));
        statusStats.put("ended", exhibitionMapper.selectCount(
            new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 3)));
        result.put("statusStats", statusStats);
        
        return result;
    }

    @Override
    public Map<String, Object> getReservationStats() {
        Map<String, Object> result = new HashMap<>();
        
        // 最近7天预约趋势
        List<Map<String, Object>> trend = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Long count = reservationMapper.selectCount(
                new LambdaQueryWrapper<Reservation>()
                    .eq(Reservation::getVisitDate, date)
                    .eq(Reservation::getStatus, 1)
            );
            Map<String, Object> item = new HashMap<>();
            item.put("date", date.toString());
            item.put("count", count);
            trend.add(item);
        }
        result.put("trend", trend);
        
        // 各状态预约数量
        Map<String, Long> statusStats = new HashMap<>();
        statusStats.put("cancelled", reservationMapper.selectCount(
            new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 0)));
        statusStats.put("reserved", reservationMapper.selectCount(
            new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 1)));
        statusStats.put("checkedIn", reservationMapper.selectCount(
            new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 2)));
        result.put("statusStats", statusStats);
        
        return result;
    }
}
