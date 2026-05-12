package org.example.user.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.common.pojo.Result;
import org.example.user.dto.UserLoginRequest;
import org.example.user.dto.UserLoginResponse;
import org.example.user.dto.UserRegisterRequest;
import org.example.user.dto.UserResetPasswordRequest;
import org.example.user.entity.UserInfo;
import org.example.user.service.UserInfoService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.data.redis.core.StringRedisTemplate;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
@Slf4j
/**
 * 用户信息控制层。
 */
@RestController
@RequestMapping("/api/user-info")
@Tag(name = "用户信息管理")
public class UserInfoController {

    private final UserInfoService userInfoService;
    private final StringRedisTemplate redisTemplate;

    public UserInfoController(UserInfoService userInfoService, StringRedisTemplate redisTemplate) {
        this.userInfoService = userInfoService;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 新增用户信息。
     */
    @PostMapping
    @Operation(summary = "新增用户信息")
    public Result<Boolean> save(@RequestBody UserInfo userInfo) {
        return Result.success(userInfoService.save(userInfo));
    }

    //查看用户登录状态
    @GetMapping("/status")
    @Operation(summary = "查看用户登录状态")
    public Result<Boolean> status() {
        return Result.success(StpUtil.isLogin());
    }

    //退出登录
    @GetMapping("/logout")
    @Operation(summary = "退出登录")
    public Result<Boolean> logout() {
        StpUtil.logout();
        return Result.success(true);
    }

    /**
     * 用户登录。
     */
    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<UserLoginResponse> login(@RequestBody UserLoginRequest request) {
        log.info("用户登录请求参数: {}", request);

        return Result.success(userInfoService.login(request));
    }

    /**
     * 用户注册。
     */
    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public Result<Boolean> register(@RequestBody UserRegisterRequest request) {
        log.info("用户注册请求参数: {}", request);

        // 验证邮箱验证码
        String key = "email:code:" + request.getEmail();
        String storedCode = redisTemplate.opsForValue().get(key);
        if (storedCode == null || !storedCode.equals(request.getCode())) {
            return Result.fail("验证码错误或已过期");
        }

        // 验证码使用后删除
        redisTemplate.delete(key);

        // 注册用户
        UserInfo userInfo = new UserInfo();
        userInfo.setUsername(request.getUsername());
        userInfo.setPassword(request.getPassword());
        userInfo.setEmail(request.getEmail());
        userInfo.setNickname(request.getUsername());

        return Result.success(userInfoService.save(userInfo));
    }

    /**
     * 忘记密码：校验邮箱验证码后重置为新密码（与注册共用邮件验证码通道）。
     */
    @PostMapping("/reset-password")
    @Operation(summary = "重置密码")
    public Result<Boolean> resetPassword(@RequestBody UserResetPasswordRequest request) {
        if (request == null) {
            return Result.fail("参数不能为空");
        }
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return Result.fail("邮箱不能为空");
        }
        if (request.getCode() == null || request.getCode().isBlank()) {
            return Result.fail("验证码不能为空");
        }
        if (request.getNewPassword() == null || request.getNewPassword().isBlank()) {
            return Result.fail("新密码不能为空");
        }
        String pwd = request.getNewPassword().trim();
        if (pwd.length() < 6 || pwd.length() > 20) {
            return Result.fail("密码长度为6-20个字符");
        }
        String email = request.getEmail().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+[A-Za-z]{2,}$")) {
            return Result.fail("邮箱格式不正确");
        }

        String key = "email:code:" + email;
        String storedCode = redisTemplate.opsForValue().get(key);
        if (storedCode == null || !storedCode.equals(request.getCode().trim())) {
            return Result.fail("验证码错误或已过期");
        }
        redisTemplate.delete(key);
        redisTemplate.delete(key + ":time");

        UserInfo user = userInfoService.getOne(
                new LambdaQueryWrapper<UserInfo>().eq(UserInfo::getEmail, email).last("limit 1"));
        if (user == null) {
            return Result.fail("该邮箱未注册");
        }

        user.setPassword(pwd);
        return Result.success(userInfoService.updateById(user));
    }

    /**
     * 修改用户信息。
     */
    @PutMapping
    @Operation(summary = "修改用户信息")
    public Result<Boolean> update(@RequestBody UserInfo userInfo) {
        if (userInfo.getId() == null) {
            return Result.fail("用户ID不能为空");
        }
        return Result.success(userInfoService.updateById(userInfo));
    }

    /**
     * 根据ID查询用户信息。
     */
    @GetMapping("/{id}")
    @Operation(summary = "根据ID查询用户信息")
    public Result<UserInfo> getById(@PathVariable(name = "id") Integer id) {
        return Result.success(userInfoService.getById(id));
    }

    /**
     * 分页查询用户信息。
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询用户信息")
    public Result<Page<UserInfo>> page(
            @RequestParam(name = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(name = "keyword", required = false) String keyword) {
        return Result.success(userInfoService.pageUserInfo(pageNum, pageSize, keyword));
    }

    /**
     * 删除用户信息。
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除用户信息")
    public Result<Boolean> delete(@PathVariable(name = "id") Integer id) {
        return Result.success(userInfoService.removeById(id));
    }
}