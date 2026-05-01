package org.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.user.entity.UserInfo;
import org.example.user.dto.UserLoginRequest;
import org.example.user.dto.UserLoginResponse;

/**
 * 用户信息业务接口。
 */
public interface UserInfoService extends IService<UserInfo> {

    /**
     * 分页查询用户信息。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param keyword 关键词，匹配用户名、昵称、手机号
     * @return 分页结果
     */
    Page<UserInfo> pageUserInfo(Integer pageNum, Integer pageSize, String keyword);

    /**
     * 用户登录。
     *
     * @param request 登录参数
     * @return 登录结果
     */
    UserLoginResponse login(UserLoginRequest request);
}