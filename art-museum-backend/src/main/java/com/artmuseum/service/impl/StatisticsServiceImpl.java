package com.artmuseum.service.impl;

import com.artmuseum.common.constant.UserRole;
import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.utils.UserContext;
import com.artmuseum.entity.*;
import com.artmuseum.mapper.*;
import com.artmuseum.service.StatisticsService;
import com.artmuseum.vo.*;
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

    @Autowired
    private ArtistMapper artistMapper;

    @Override
    public DashboardVO getDashboard() {
        // 从 UserContext 获取当前用户信息
        String role = UserContext.getRole();
        Long museumId = UserContext.getMuseumId();
        
        // 如果角色为空，抛出认证异常
        if (role == null) {
            throw new BusinessException("用户未认证，请先登录");
        }
        
        DashboardVO dashboard = new DashboardVO();
        
        // 根据角色设置统计指标
        if (UserRole.canViewAllData(role)) {
            // 超级管理员看到所有数据
            dashboard.setUserCount(safeCount(userMapper.selectCount(new LambdaQueryWrapper<User>())));
            dashboard.setMuseumCount(safeCount(artMuseumMapper.selectCount(new LambdaQueryWrapper<ArtMuseum>())));
            dashboard.setArtworkCount(safeCount(artworkMapper.selectCount(new LambdaQueryWrapper<Artwork>())));
            dashboard.setExhibitionCount(safeCount(exhibitionMapper.selectCount(new LambdaQueryWrapper<Exhibition>())));
            
            // 进行中展览数（使用日期判断）
            Long ongoingCount = exhibitionMapper.selectCount(
                new LambdaQueryWrapper<Exhibition>()
                    .le(Exhibition::getStartDate, LocalDate.now())
                    .ge(Exhibition::getEndDate, LocalDate.now())
            );
            dashboard.setOngoingExhibitionCount(safeCount(ongoingCount));
            
            // 今日预约数
            Long todayReservations = reservationMapper.selectCount(
                new LambdaQueryWrapper<Reservation>()
                    .eq(Reservation::getVisitDate, LocalDate.now())
            );
            dashboard.setTodayReservationCount(safeCount(todayReservations));
            
            // 今日签到数（状态为2）
            Long todayCheckIns = reservationMapper.selectCount(
                new LambdaQueryWrapper<Reservation>()
                    .eq(Reservation::getStatus, 2)
                    .apply("DATE(update_time) = CURDATE()")
            );
            dashboard.setCheckinCount(safeCount(todayCheckIns));
        } else {
            // 美术馆用户只看到自己美术馆的数据
            // 不显示用户总数和美术馆数（保持为 null）
            
            if (museumId != null) {
                dashboard.setArtworkCount(safeCount(artworkMapper.countByMuseum(museumId)));
                dashboard.setExhibitionCount(safeCount(exhibitionMapper.countByMuseum(museumId)));
                dashboard.setOngoingExhibitionCount(safeCount(exhibitionMapper.countOngoingByMuseum(museumId)));
                dashboard.setTodayReservationCount(safeCount(reservationMapper.countTodayByMuseum(museumId)));
                dashboard.setCheckinCount(safeCount(reservationMapper.countTodayCheckInsByMuseum(museumId)));
            } else {
                // 如果没有关联美术馆，返回0
                dashboard.setArtworkCount(0L);
                dashboard.setExhibitionCount(0L);
                dashboard.setOngoingExhibitionCount(0L);
                dashboard.setTodayReservationCount(0L);
                dashboard.setCheckinCount(0L);
            }
        }
        
        // 艺术家数是全局共享的
        dashboard.setArtistCount(safeCount(artistMapper.selectCount(new LambdaQueryWrapper<Artist>())));
        
        return dashboard;
    }

    @Override
    public ExhibitionStatsVO getExhibitionStats() {
        String role = UserContext.getRole();
        Long museumId = UserContext.getMuseumId();
        
        ExhibitionStatsVO stats = new ExhibitionStatsVO();
        Map<String, Long> statusStats = new HashMap<>();
        
        if (UserRole.canViewAllData(role)) {
            // 超级管理员：获取所有美术馆的展览状态分布
            statusStats.put("draft", safeCount(exhibitionMapper.selectCount(new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 0))));
            statusStats.put("published", safeCount(exhibitionMapper.selectCount(new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 2))));
            statusStats.put("ongoing", safeCount(exhibitionMapper.selectCount(new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 3))));
            statusStats.put("ended", safeCount(exhibitionMapper.selectCount(new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getStatus, 4))));
        } else {
            // 美术馆用户：只获取本馆的展览状态分布
            if (museumId != null) {
                statusStats.put("draft", safeCount(exhibitionMapper.selectCount(
                    new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getMuseumId, museumId).eq(Exhibition::getStatus, 0))));
                statusStats.put("published", safeCount(exhibitionMapper.selectCount(
                    new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getMuseumId, museumId).eq(Exhibition::getStatus, 2))));
                statusStats.put("ongoing", safeCount(exhibitionMapper.selectCount(
                    new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getMuseumId, museumId).eq(Exhibition::getStatus, 3))));
                statusStats.put("ended", safeCount(exhibitionMapper.selectCount(
                    new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getMuseumId, museumId).eq(Exhibition::getStatus, 4))));
            } else {
                statusStats.put("draft", 0L);
                statusStats.put("published", 0L);
                statusStats.put("ongoing", 0L);
                statusStats.put("ended", 0L);
            }
        }
        
        stats.setStatusStats(statusStats);
        return stats;
    }

    @Override
    public ReservationStatsVO getReservationStats() {
        String role = UserContext.getRole();
        Long museumId = UserContext.getMuseumId();
        
        ReservationStatsVO stats = new ReservationStatsVO();
        
        if (UserRole.canViewAllData(role)) {
            // 超级管理员：获取所有美术馆的预约统计
            
            // 近7日预约趋势 - 确保返回完整的7天数据
            List<DailyTrend> trend = fillLast7DaysTrend(null);
            stats.setTrend(trend);
            
            // 预约状态分布 - 使用Map格式
            Map<String, Long> statusStats = new HashMap<>();
            statusStats.put("cancelled", safeCount(reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 0))));
            statusStats.put("reserved", safeCount(reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 1))));
            statusStats.put("checkedIn", safeCount(reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>().eq(Reservation::getStatus, 2))));
            stats.setStatusStats(statusStats);
        } else {
            // 美术馆用户：只获取本馆展览的预约统计
            if (museumId != null) {
                List<DailyTrend> trend = fillLast7DaysTrend(museumId);
                stats.setTrend(trend);
                
                // 先获取该美术馆的所有展览ID
                List<Long> exhibitionIds = exhibitionMapper.selectList(
                    new LambdaQueryWrapper<Exhibition>().eq(Exhibition::getMuseumId, museumId)
                ).stream().map(Exhibition::getId).collect(java.util.stream.Collectors.toList());
                
                // 通过展览ID列表查询预约状态分布
                Map<String, Long> statusStats = new HashMap<>();
                if (!exhibitionIds.isEmpty()) {
                    statusStats.put("cancelled", safeCount(reservationMapper.selectCount(
                        new LambdaQueryWrapper<Reservation>()
                            .eq(Reservation::getStatus, 0)
                            .in(Reservation::getExhibitionId, exhibitionIds)
                    )));
                    statusStats.put("reserved", safeCount(reservationMapper.selectCount(
                        new LambdaQueryWrapper<Reservation>()
                            .eq(Reservation::getStatus, 1)
                            .in(Reservation::getExhibitionId, exhibitionIds)
                    )));
                    statusStats.put("checkedIn", safeCount(reservationMapper.selectCount(
                        new LambdaQueryWrapper<Reservation>()
                            .eq(Reservation::getStatus, 2)
                            .in(Reservation::getExhibitionId, exhibitionIds)
                    )));
                } else {
                    statusStats.put("cancelled", 0L);
                    statusStats.put("reserved", 0L);
                    statusStats.put("checkedIn", 0L);
                }
                stats.setStatusStats(statusStats);
            } else {
                stats.setTrend(fillLast7DaysTrend(null));
                Map<String, Long> statusStats = new HashMap<>();
                statusStats.put("cancelled", 0L);
                statusStats.put("reserved", 0L);
                statusStats.put("checkedIn", 0L);
                stats.setStatusStats(statusStats);
            }
        }
        
        return stats;
    }
    
    /**
     * 填充近7日预约趋势数据，确保返回完整的7天数据
     * @param museumId 美术馆ID，null表示所有美术馆
     * @return 完整的7天趋势数据
     */
    private List<DailyTrend> fillLast7DaysTrend(Long museumId) {
        // 获取数据库中的数据
        List<DailyTrend> dbData;
        if (museumId != null) {
            dbData = reservationMapper.getLast7DaysTrendByMuseum(museumId);
        } else {
            // 超级管理员查询所有数据
            dbData = new ArrayList<>();
            LocalDate today = LocalDate.now();
            for (int i = 6; i >= 0; i--) {
                LocalDate date = today.minusDays(i);
                Long count = reservationMapper.selectCount(
                    new LambdaQueryWrapper<Reservation>()
                        .eq(Reservation::getVisitDate, date)
                );
                dbData.add(new DailyTrend(date.toString(), safeCount(count)));
            }
        }
        
        // 创建日期到数量的映射
        Map<String, Long> dataMap = new HashMap<>();
        if (dbData != null) {
            for (DailyTrend trend : dbData) {
                dataMap.put(trend.getDate(), trend.getCount());
            }
        }
        
        // 生成完整的7天数据
        List<DailyTrend> result = new ArrayList<>();
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.toString();
            Long count = dataMap.getOrDefault(dateStr, 0L);
            result.add(new DailyTrend(dateStr, count));
        }
        
        return result;
    }
    
    /**
     * 安全的计数方法，将 null 转换为 0
     */
    private Long safeCount(Long count) {
        return count != null ? count : 0L;
    }
    
    /**
     * 创建状态分布对象
     */
    private StatusDistribution createStatusDistribution(String status, Long count) {
        StatusDistribution distribution = new StatusDistribution();
        distribution.setStatus(status);
        distribution.setCount(safeCount(count));
        return distribution;
    }
}
