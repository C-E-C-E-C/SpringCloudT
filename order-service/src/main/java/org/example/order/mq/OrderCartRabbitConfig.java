package org.example.order.mq;

import org.example.common.mq.MallOrderMqNames;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrderCartRabbitConfig {

    @Bean
    public DirectExchange mallOrderDirectExchange() {
        return new DirectExchange(MallOrderMqNames.ORDER_DIRECT_EXCHANGE, true, false);
    }

    @Bean
    public Queue cartClearAfterOrderQueue() {
        return new Queue(MallOrderMqNames.QUEUE_CART_CLEAR_AFTER_ORDER, true);
    }

    @Bean
    public Binding cartClearAfterOrderBinding(Queue cartClearAfterOrderQueue,
            DirectExchange mallOrderDirectExchange) {
        return BindingBuilder.bind(cartClearAfterOrderQueue)
                .to(mallOrderDirectExchange)
                .with(MallOrderMqNames.ROUTING_ORDER_CREATED_CLEAR_CART);
    }
}