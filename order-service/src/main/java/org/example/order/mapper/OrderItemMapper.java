package org.example.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.order.entity.OrderItem;

/**
 * 订单项数据访问层。
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}