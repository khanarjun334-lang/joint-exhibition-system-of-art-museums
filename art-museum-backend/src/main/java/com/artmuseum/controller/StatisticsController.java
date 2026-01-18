package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.common.utils.UserContext;
import com.artmuseum.service.ArtworkService;
import com.artmuseum.service.StatisticsService;
import com.artmuseum.vo.ArtworkVO;
import com.artmuseum.vo.DashboardVO;
import com.artmuseum.vo.ExhibitionStatsVO;
import com.artmuseum.vo.ReservationStatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired
    private StatisticsService statisticsService;

    @Autowired
    private ArtworkService artworkService;

    /**
     * 获取仪表盘数据
     */
    @GetMapping("/dashboard")
    public Result<DashboardVO> getDashboard() {
        DashboardVO data = statisticsService.getDashboard();
        return Result.success(data);
    }

    /**
     * 获取展览统计
     */
    @GetMapping("/exhibitions")
    public Result<ExhibitionStatsVO> getExhibitionStats() {
        ExhibitionStatsVO data = statisticsService.getExhibitionStats();
        return Result.success(data);
    }

    /**
     * 获取预约统计
     */
    @GetMapping("/reservations")
    public Result<ReservationStatsVO> getReservationStats() {
        ReservationStatsVO data = statisticsService.getReservationStats();
        return Result.success(data);
    }

    /**
     * 获取艺术品热度排行
     */
    @GetMapping("/artworks/ranking")
    public Result<List<ArtworkVO>> getArtworkRanking(@RequestParam(defaultValue = "10") Integer limit) {
        List<ArtworkVO> ranking = artworkService.ranking(limit);
        return Result.success(ranking);
    }

    /**
     * 调试端点 - 查看当前用户上下文信息
     */
    @GetMapping("/debug/user-context")
    public Result<Map<String, Object>> debugUserContext() {
        Map<String, Object> context = new HashMap<>();
        context.put("userId", UserContext.getUserId());
        context.put("username", UserContext.getUsername());
        context.put("role", UserContext.getRole());
        context.put("museumId", UserContext.getMuseumId());
        return Result.success(context);
    }
}
