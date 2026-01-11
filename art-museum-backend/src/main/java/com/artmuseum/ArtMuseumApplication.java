package com.artmuseum;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 美术馆联合展览系统启动类
 */
@SpringBootApplication
@MapperScan("com.artmuseum.mapper")
public class ArtMuseumApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArtMuseumApplication.class, args);
        System.out.println("===========================================");
        System.out.println("  美术馆联合展览系统启动成功!");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("===========================================");
    }
}
