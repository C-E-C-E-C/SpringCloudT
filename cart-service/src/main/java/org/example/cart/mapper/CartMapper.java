package org.example.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.cart.entity.Cart;

/**
 * 购物车数据访问层。
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}