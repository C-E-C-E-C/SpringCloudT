package org.example.pay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.time.LocalDateTime;
import org.example.pay.entity.PayRecord;
import org.example.pay.mapper.PayRecordMapper;
import org.example.pay.service.PayRecordService;
import org.springframework.stereotype.Service;

/**
 * 支付记录业务实现。
 */
@Service
public class PayRecordServiceImpl extends ServiceImpl<PayRecordMapper, PayRecord> implements PayRecordService {

    @Override
    public Page<PayRecord> pagePayRecord(Integer pageNum, Integer pageSize, String orderNo, Integer userId, Integer payStatus) {
        Page<PayRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PayRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(orderNo != null && !orderNo.isBlank(), PayRecord::getOrderNo, orderNo)
                .eq(userId != null, PayRecord::getUserId, userId)
                .eq(payStatus != null, PayRecord::getPayStatus, payStatus)
                .orderByDesc(PayRecord::getCreateTime)
                .orderByDesc(PayRecord::getId);
        return page(page, queryWrapper);
    }

    @Override
    public boolean save(PayRecord entity) {
        if (entity.getPayStatus() == null) {
            entity.setPayStatus(0);
        }
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(LocalDateTime.now());
        }
        return super.save(entity);
    }
}