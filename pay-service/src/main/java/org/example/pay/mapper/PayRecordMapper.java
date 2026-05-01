package org.example.pay.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.example.pay.entity.PayRecord;

/**
 * 支付记录数据访问层。
 */
@Mapper
public interface PayRecordMapper extends BaseMapper<PayRecord> {
}