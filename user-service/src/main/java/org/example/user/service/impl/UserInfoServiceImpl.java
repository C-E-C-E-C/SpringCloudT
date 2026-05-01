package org.example.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.user.dto.UserLoginRequest;
import org.example.user.dto.UserLoginResponse;
import org.example.user.entity.UserInfo;
import org.example.user.mapper.UserInfoMapper;
import org.example.user.service.UserInfoService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import cn.dev33.satoken.stp.StpUtil;

/**
 * 用户信息业务实现。
 */
@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public Page<UserInfo> pageUserInfo(Integer pageNum, Integer pageSize, String keyword) {
        Page<UserInfo> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.and(keyword != null && !keyword.isBlank(), wrapper -> wrapper
                        .like(UserInfo::getUsername, keyword)
                        .or()
                        .like(UserInfo::getNickname, keyword)
                        .or()
                        .like(UserInfo::getPhone, keyword))
                .orderByDesc(UserInfo::getRegisterTime)
                .orderByDesc(UserInfo::getId);
        return page(page, queryWrapper);
    }

    @Override
    public boolean save(UserInfo entity) {
        if (entity.getPassword() == null || entity.getPassword().isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        entity.setPassword(passwordEncoder.encode(entity.getPassword()));
        if (entity.getRegisterTime() == null) {
            entity.setRegisterTime(LocalDateTime.now());
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (entity.getRole() == null || entity.getRole().isBlank()) {
            entity.setRole("user");
        }
        return super.save(entity);
    }

    @Override
    public boolean updateById(UserInfo entity) {
        if (entity.getPassword() != null && !entity.getPassword().isBlank()) {
            String password = entity.getPassword();
            if (!password.startsWith("$2a$") && !password.startsWith("$2b$") && !password.startsWith("$2y$")) {
                entity.setPassword(passwordEncoder.encode(password));
            }
        }
        entity.setUpdateTime(LocalDateTime.now());
        return super.updateById(entity);
    }

    @Override
    public UserLoginResponse login(UserLoginRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("登录参数不能为空");
        }
        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new IllegalArgumentException("密码不能为空");
        }

        UserInfo userInfo = getOne(new LambdaQueryWrapper<UserInfo>()
                .eq(UserInfo::getUsername, request.getUsername())
                .last("limit 1"));
        if (userInfo == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (userInfo.getStatus() != null && userInfo.getStatus() == 0) {
            throw new IllegalArgumentException("账号已被禁用");
        }
        if (!passwordEncoder.matches(request.getPassword(), userInfo.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        StpUtil.login(userInfo.getId());
        UserLoginResponse response = new UserLoginResponse();
        response.setToken(StpUtil.getTokenValue());
        response.setUserId(userInfo.getId());
        response.setUsername(userInfo.getUsername());
        response.setNickname(userInfo.getNickname());
        response.setAvatar(userInfo.getAvatar());
        response.setRole(userInfo.getRole());
        return response;
    }
}