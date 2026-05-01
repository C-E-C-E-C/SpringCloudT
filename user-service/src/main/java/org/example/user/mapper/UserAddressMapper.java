package org.example.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.user.entity.UserAddress;

/**
 * 用户收货地址数据访问层。
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
}