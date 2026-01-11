package com.artmuseum.config;

import cn.hutool.crypto.digest.BCrypt;
import com.artmuseum.entity.User;
import com.artmuseum.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 管理员账号初始化器
 * 程序启动时检查是否存在管理员账号，如果不存在则根据配置创建
 */
@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    @Autowired
    private UserMapper userMapper;

    @Value("${admin.username:admin}")
    private String adminUsername;

    @Value("${admin.password:admin123}")
    private String adminPassword;

    @Value("${admin.nickname:系统管理员}")
    private String adminNickname;

    @Override
    public void run(String... args) {
        initAdminUser();
    }

    /**
     * 初始化管理员账号
     */
    private void initAdminUser() {
        try {
            // 检查是否存在管理员账号
            Long adminCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getRole, "ADMIN")
            );

            if (adminCount > 0) {
                log.info("管理员账号已存在，跳过初始化");
                return;
            }

            // 检查配置的用户名是否已被使用
            Long usernameCount = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, adminUsername)
            );

            if (usernameCount > 0) {
                log.warn("用户名 {} 已存在，将其角色更新为管理员", adminUsername);
                User existingUser = userMapper.selectOne(
                        new LambdaQueryWrapper<User>()
                                .eq(User::getUsername, adminUsername)
                );
                existingUser.setRole("ADMIN");
                existingUser.setUpdateTime(LocalDateTime.now());
                userMapper.updateById(existingUser);
                log.info("已将用户 {} 的角色更新为管理员", adminUsername);
                return;
            }

            // 创建管理员账号
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setPassword(BCrypt.hashpw(adminPassword));
            admin.setNickname(adminNickname);
            admin.setRole("ADMIN");
            admin.setStatus(1);
            admin.setCreateTime(LocalDateTime.now());
            admin.setDeleted(0);

            userMapper.insert(admin);
            log.info("管理员账号初始化成功: {}", adminUsername);

        } catch (Exception e) {
            log.error("管理员账号初始化失败", e);
        }
    }
}
