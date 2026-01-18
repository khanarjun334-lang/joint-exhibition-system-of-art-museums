package com.artmuseum.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.common.utils.JwtUtils;
import com.artmuseum.common.utils.UserContext;
import com.artmuseum.dto.LoginDTO;
import com.artmuseum.dto.RegisterDTO;
import com.artmuseum.dto.UserDTO;
import com.artmuseum.entity.ArtMuseum;
import com.artmuseum.entity.User;
import com.artmuseum.mapper.ArtMuseumMapper;
import com.artmuseum.mapper.UserMapper;
import com.artmuseum.service.UserService;
import com.artmuseum.vo.LoginVO;
import com.artmuseum.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 用户服务实现
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ArtMuseumMapper artMuseumMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginDTO dto) {
        // 查询用户
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
        );

        // 验证用户
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            throw new BusinessException(ResultCode.USER_PASSWORD_ERROR);
        }

        // 检查状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }

        // 生成Token（包含museumId）
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole(), user.getMuseumId());

        // 构建响应
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setUser(toVO(user));

        return vo;
    }

    @Override
    @Transactional
    public void register(RegisterDTO dto) {
        // 检查用户名是否存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }

        // 创建用户
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setNickname(dto.getNickname() != null ? dto.getNickname() : dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setDeleted(0);

        userMapper.insert(user);
    }


    @Override
    public UserVO getCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return getById(userId);
    }

    @Override
    public IPage<UserVO> page(Integer pageNum, Integer pageSize, String username, String role, Long museumId) {
        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        
        if (username != null && !username.isEmpty()) {
            wrapper.like(User::getUsername, username);
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        if (museumId != null) {
            wrapper.eq(User::getMuseumId, museumId);
        }
        wrapper.orderByDesc(User::getCreateTime);

        IPage<User> userPage = userMapper.selectPage(page, wrapper);
        
        return userPage.convert(this::toVOWithMuseum);
    }

    @Override
    public UserVO getById(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return toVO(user);
    }

    @Override
    @Transactional
    public void create(UserDTO dto) {
        // 检查用户名是否存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, dto.getUsername())
        );
        if (count > 0) {
            throw new BusinessException(ResultCode.USER_EXISTS);
        }

        // 验证美术馆管理员和员工必须关联美术馆
        if (("MUSEUM_ADMIN".equals(dto.getRole()) || "MUSEUM_STAFF".equals(dto.getRole())) 
                && dto.getMuseumId() == null) {
            throw new BusinessException("美术馆管理员/员工必须关联美术馆");
        }

        User user = new User();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(BCrypt.hashpw(dto.getPassword()));
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setDeleted(0);

        userMapper.insert(user);
    }

    @Override
    @Transactional
    public void update(UserDTO dto) {
        User user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        // 检查用户名是否被其他用户使用
        if (!user.getUsername().equals(dto.getUsername())) {
            Long count = userMapper.selectCount(
                    new LambdaQueryWrapper<User>()
                            .eq(User::getUsername, dto.getUsername())
                            .ne(User::getId, dto.getId())
            );
            if (count > 0) {
                throw new BusinessException(ResultCode.USER_EXISTS);
            }
        }

        // 验证美术馆管理员和员工必须关联美术馆
        if (("MUSEUM_ADMIN".equals(dto.getRole()) || "MUSEUM_STAFF".equals(dto.getRole())) 
                && dto.getMuseumId() == null) {
            throw new BusinessException("美术馆管理员/员工必须关联美术馆");
        }

        BeanUtil.copyProperties(dto, user, "password", "createTime", "deleted");
        if (dto.getPassword() != null && !dto.getPassword().isEmpty()) {
            user.setPassword(BCrypt.hashpw(dto.getPassword()));
        }
        user.setUpdateTime(LocalDateTime.now());

        userMapper.updateById(user);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        userMapper.updateById(user);
    }

    private UserVO toVO(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }

    private UserVO toVOWithMuseum(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        
        // 如果用户关联了美术馆，查询美术馆名称
        if (user.getMuseumId() != null) {
            ArtMuseum museum = artMuseumMapper.selectById(user.getMuseumId());
            if (museum != null) {
                vo.setMuseumName(museum.getName());
            }
        }
        
        return vo;
    }
}
