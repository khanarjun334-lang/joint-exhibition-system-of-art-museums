package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.LoginDTO;
import com.artmuseum.dto.RegisterDTO;
import com.artmuseum.service.UserService;
import com.artmuseum.vo.LoginVO;
import com.artmuseum.vo.UserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Validated LoginDTO dto) {
        LoginVO vo = userService.login(dto);
        return Result.success(vo);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated RegisterDTO dto) {
        userService.register(dto);
        return Result.success();
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<UserVO> info() {
        UserVO vo = userService.getCurrentUser();
        return Result.success(vo);
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT无状态，客户端删除Token即可
        return Result.success();
    }
}
