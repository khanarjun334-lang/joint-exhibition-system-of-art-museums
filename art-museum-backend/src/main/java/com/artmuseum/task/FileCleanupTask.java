package com.artmuseum.task;

import com.artmuseum.service.SysFileService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 文件清理定时任务
 */
@Slf4j
@Component
@EnableScheduling
public class FileCleanupTask {
    
    @Autowired
    private SysFileService sysFileService;
    
    /**
     * 每天凌晨2点清理过期临时文件
     * cron表达式：秒 分 时 日 月 周
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredTempFiles() {
        log.info("========== 开始执行定时清理任务 ==========");
        try {
            int cleanedCount = sysFileService.cleanExpiredTempFiles();
            log.info("========== 定时清理任务完成，清理了 {} 个文件 ==========", cleanedCount);
        } catch (Exception e) {
            log.error("========== 定时清理任务执行失败 ==========", e);
        }
    }
    
    /**
     * 测试方法：每5分钟执行一次（用于测试，生产环境应注释掉）
     * 取消注释下面的方法可以快速测试清理功能
     */
    // @Scheduled(cron = "0 */5 * * * ?")
    // public void cleanExpiredTempFilesTest() {
    //     log.info("========== 测试：开始执行清理任务 ==========");
    //     try {
    //         int cleanedCount = sysFileService.cleanExpiredTempFiles();
    //         log.info("========== 测试：清理任务完成，清理了 {} 个文件 ==========", cleanedCount);
    //     } catch (Exception e) {
    //         log.error("========== 测试：清理任务执行失败 ==========", e);
    //     }
    // }
}
