package org.example.cart.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.cart.entity.Cart;

/**
 * 购物车业务接口。
 */
public interface CartService extends IService<Cart> {

    /**
     * 分页查询购物车。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param userId 用户ID
     * @param selected 是否选中
     * @return 分页结果
     */
    Page<Cart> pageCart(Integer pageNum, Integer pageSize, Integer userId, Integer selected);

    /**
     * 按用户 ID 删除该用户全部购物车行。
     *
     * @param userId 用户 ID
     * @return 是否执行成功
     */
    boolean clearByUserId(Integer userId);
}
