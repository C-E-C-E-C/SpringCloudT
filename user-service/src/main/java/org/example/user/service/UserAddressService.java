package org.example.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.user.entity.UserAddress;

/**
 * 用户收货地址业务接口。
 */
public interface UserAddressService extends IService<UserAddress> {

    /**
     * 分页查询用户收货地址。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param userId 用户ID，传空表示不过滤
     * @return 分页结果
     */
    Page<UserAddress> pageUserAddress(Integer pageNum, Integer pageSize, Integer userId);
}