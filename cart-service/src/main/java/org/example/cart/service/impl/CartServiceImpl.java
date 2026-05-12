package org.example.cart.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.cart.entity.Cart;
import org.example.cart.mapper.CartMapper;
import org.example.cart.service.CartService;
import org.springframework.stereotype.Service;

/**
 * 购物车业务实现。
 */
@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Override
    public Page<Cart> pageCart(Integer pageNum, Integer pageSize, Integer userId, Integer selected) {
        Page<Cart> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(userId != null, Cart::getUserId, userId)
                .eq(selected != null, Cart::getSelected, selected)
                .orderByDesc(Cart::getUpdateTime)
                .orderByDesc(Cart::getCreateTime)
                .orderByDesc(Cart::getId);
        return page(page, queryWrapper);
    }

    @Override
    public boolean save(Cart entity) {
        if (entity.getUserId() == null || entity.getProductId() == null) {
            throw new IllegalArgumentException("用户ID与商品ID不能为空");
        }
        int addQty = entity.getQuantity() == null ? 1 : entity.getQuantity();
        if (addQty < 1) {
            throw new IllegalArgumentException("数量无效");
        }
        LambdaQueryWrapper<Cart> one = new LambdaQueryWrapper<>();
        one.eq(Cart::getUserId, entity.getUserId()).eq(Cart::getProductId, entity.getProductId()).last("LIMIT 1");
        Cart existing = getOne(one);
        if (existing != null) {
            int baseQty = existing.getQuantity() == null ? 0 : existing.getQuantity();
            existing.setQuantity(baseQty + addQty);
            if (entity.getProductName() != null) {
                existing.setProductName(entity.getProductName());
            }
            if (entity.getProductImage() != null) {
                existing.setProductImage(entity.getProductImage());
            }
            if (entity.getPrice() != null) {
                existing.setPrice(entity.getPrice());
            }
            if (entity.getSelected() != null) {
                existing.setSelected(entity.getSelected());
            }
            existing.setUpdateTime(LocalDateTime.now());
            return updateById(existing);
        }
        entity.setQuantity(addQty);
        if (entity.getSelected() == null) {
            entity.setSelected(1);
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(LocalDateTime.now());
        }
        entity.setUpdateTime(LocalDateTime.now());
        return super.save(entity);
    }

    @Override
    public boolean updateById(Cart entity) {
        entity.setUpdateTime(LocalDateTime.now());
        return super.updateById(entity);
    }
    
    // 清空购物车
    @Override
    public boolean clearByUserId(Integer userId) {
        if(userId == null){
            return false;
        }
        return remove(new LambdaQueryWrapper<Cart>().eq(Cart::getUserId, userId));
    }
}