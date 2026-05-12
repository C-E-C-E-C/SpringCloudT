package org.example.order.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.mq.MallOrderMqNames;
import org.example.common.mq.dto.OrderCreatedClearCartMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCartClearPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publishClearCartAfterOrder(Integer userId, String orderNo) {
        if (userId == null) {
            log.warn("跳过发送清空购物车消息：userId 为空");
            return;
        }
        OrderCreatedClearCartMessage body = new OrderCreatedClearCartMessage(userId, orderNo);
        rabbitTemplate.convertAndSend(
                MallOrderMqNames.ORDER_DIRECT_EXCHANGE,
                MallOrderMqNames.ROUTING_ORDER_CREATED_CLEAR_CART,
                body);
        log.info("已投递清空购物车消息 userId={}, orderNo={}", userId, orderNo);
    }
}