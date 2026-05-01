package org.example.user.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.example.user.dto.UserLoginRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Service 层示例：只测「入参校验」分支，不连库、不 mock Mapper（在调用 getOne 之前就抛异常）。
 * 若要测完整登录成功，需 mock {@code UserInfoMapper} 并对 {@code StpUtil} 做静态 Mock（mockito-inline）。
 */
@ExtendWith(MockitoExtension.class)
class UserInfoServiceImplTest {

    @InjectMocks
    private UserInfoServiceImpl userInfoService;

    @Test
    void login_rejectsNullRequest() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userInfoService.login(null));
        assertEquals("登录参数不能为空", ex.getMessage());
    }

    @Test
    void login_rejectsBlankPassword() {
        UserLoginRequest req = new UserLoginRequest();
        req.setUsername("alice");
        req.setPassword("  ");
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> userInfoService.login(req));
        assertEquals("密码不能为空", ex.getMessage());
    }
}
