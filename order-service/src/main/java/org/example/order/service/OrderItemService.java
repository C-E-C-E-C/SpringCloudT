package org.example.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.order.entity.OrderItem;

/**
 * 订单项业务接口。
 */
public interface OrderItemService extends IService<OrderItem> {

    /**
     * 分页查询订单项。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param orderNo 订单编号
     * @param orderId 订单ID
     * @return 分页结果
     */
    Page<OrderItem> pageOrderItem(Integer pageNum, Integer pageSize, String orderNo, Long orderId);
}