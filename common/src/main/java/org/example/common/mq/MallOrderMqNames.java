package org.example.common.mq;

public class MallOrderMqNames {
    private MallOrderMqNames() {

    }

     /** 直连交换机：订单侧发、购物车侧绑队列 */
     public static final String ORDER_DIRECT_EXCHANGE = "mall.order.direct";
     /** 路由键：下单成功后异步清空购物车 */
     public static final String ROUTING_ORDER_CREATED_CLEAR_CART = "order.created.clear-cart";
     /** 队列：购物车服务消费 */
     public static final String QUEUE_CART_CLEAR_AFTER_ORDER = "q.cart.clear-after-order";
    
}
