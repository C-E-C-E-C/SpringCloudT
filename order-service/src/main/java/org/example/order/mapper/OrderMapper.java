package org.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.order.entity.Order;

/**
 * 订单数据访问层。
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}