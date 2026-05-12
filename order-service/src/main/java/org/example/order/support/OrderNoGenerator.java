package org.example.order.support;

import java.security.SecureRandom;

/**
 * 订单号生成（服务端生成，与前端旧格式保持相近：M + 毫秒时间戳 + 随机后缀）。
 */
public final class OrderNoGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private OrderNoGenerator() {}

    /**
     * 形如 M1739xxxxxxxxxx123456，客户端传入的 orderNo 会被忽略。
     */
    public static String next() {
        long ms = System.currentTimeMillis();
        int suffix = RANDOM.nextInt(1_000_000);
        return "M" + ms + String.format("%06d", suffix);
    }
}