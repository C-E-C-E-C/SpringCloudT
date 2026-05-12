package org.example.common.mq.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 订单创建成功后，通知购物车服务清空对应用户购物车。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedClearCartMessage {

    private Integer userId;

    /** 便于日志与后续幂等扩展，可为 null */
    private String orderNo;
}