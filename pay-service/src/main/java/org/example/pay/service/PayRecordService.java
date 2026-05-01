package org.example.pay.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import org.example.pay.entity.PayRecord;

/**
 * 支付记录业务接口。
 */
public interface PayRecordService extends IService<PayRecord> {

    /**
     * 分页查询支付记录。
     *
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param orderNo 订单编号
     * @param userId 用户ID
     * @param payStatus 支付状态
     * @return 分页结果
     */
    Page<PayRecord> pagePayRecord(Integer pageNum, Integer pageSize, String orderNo, Integer userId, Integer payStatus);
}