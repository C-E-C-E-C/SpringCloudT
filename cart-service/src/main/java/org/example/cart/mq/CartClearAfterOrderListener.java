package org.example.cart.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.cart.service.CartService;
import org.example.common.mq.MallOrderMqNames;
import org.example.common.mq.dto.OrderCreatedClearCartMessage;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CartClearAfterOrderListener {

    private final CartService cartService;

    @RabbitListener(queues = MallOrderMqNames.QUEUE_CART_CLEAR_AFTER_ORDER)
    public void onOrderCreatedClearCart(OrderCreatedClearCartMessage message) {
        if (message == null || message.getUserId() == null) {
            log.warn("收到清空购物车消息但 userId 为空，忽略");
            return;
        }
        boolean ok = cartService.clearByUserId(message.getUserId());
        log.info("异步清空购物车完成 userId={}, orderNo={}, ok={}",
                message.getUserId(), message.getOrderNo(), ok);
    }
}