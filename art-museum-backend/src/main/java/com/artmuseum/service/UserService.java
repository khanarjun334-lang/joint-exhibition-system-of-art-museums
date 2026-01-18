package com.artmuseum.service;

import com.artmuseum.dto.LoginDTO;
import com.artmuseum.dto.RegisterDTO;
import com.artmuseum.dto.UserDTO;
import com.artmuseum.vo.LoginVO;
import com.artmuseum.vo.UserVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO dto);

    /**
     * 用户注册
     */
    void register(RegisterDTO dto);

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser();

    /**
     * 分页查询用户
     */
    IPage<UserVO> page(Integer pageNum, Integer pageSize, String username, String role, Long museumId);

    /**
     * 根据ID查询用户
     */
    UserVO getById(Long id);

    /**
     * 创建用户
     */
    void create(UserDTO dto);

    /**
     * 更新用户
     */
    void update(UserDTO dto);

    /**
     * 删除用户
     */
    void delete(Long id);

    /**
     * 更新用户状态
     */
    void updateStatus(Long id, Integer status);
}
