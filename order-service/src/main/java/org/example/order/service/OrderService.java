package org.example.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.order.entity.Order;

/**
 * 订单业务接口。
 */
public interface OrderService extends IService<Order> {

    /**
     * 分页查询订单。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param orderNo 订单编号
     * @param userId 用户ID
     * @param status 状态
     * @return 分页结果
     */
    Page<Order> pageOrder(Integer pageNum, Integer pageSize, String orderNo, Integer userId, Integer status);

    /**
     * 按订单号与用户查询唯一订单（用于鉴权）。
     */
    Order getByOrderNoAndUserId(String orderNo, Integer userId);
}