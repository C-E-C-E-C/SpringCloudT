package org.example.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.user.entity.UserAddress;
import org.example.user.mapper.UserAddressMapper;
import org.example.user.service.UserAddressService;
import org.springframework.stereotype.Service;

/**
 * 用户收货地址业务实现。
 */
@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {

    @Override
    public Page<UserAddress> pageUserAddress(Integer pageNum, Integer pageSize, Integer userId) {
        Page<UserAddress> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<UserAddress> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userId != null, UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getCreateTime)
                .orderByDesc(UserAddress::getId);
        return page(page, queryWrapper);
    }

    @Override
    public boolean save(UserAddress entity) {
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(LocalDateTime.now());
        }
        if (entity.getIsDefault() == null) {
            entity.setIsDefault(0);
        }
        return super.save(entity);
    }
}