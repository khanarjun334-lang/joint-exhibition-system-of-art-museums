package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.service.ArtworkService;
import com.artmuseum.service.StatisticsService;
import com.artmuseum.vo.ArtworkVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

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
    public Result<Map<String, Object>> getDashboard() {
        Map<String, Object> data = statisticsService.getDashboard();
        return Result.success(data);
    }

    /**
     * 获取展览统计
     */
    @GetMapping("/exhibitions")
    public Result<Map<String, Object>> getExhibitionStats() {
        Map<String, Object> data = statisticsService.getExhibitionStats();
        return Result.success(data);
    }

    /**
     * 获取预约统计
     */
    @GetMapping("/reservations")
    public Result<Map<String, Object>> getReservationStats() {
        Map<String, Object> data = statisticsService.getReservationStats();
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
}
