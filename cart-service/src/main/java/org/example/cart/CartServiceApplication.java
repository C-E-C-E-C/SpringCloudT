package org.example.cart;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * 购物车服务启动类。
 */
@EnableDiscoveryClient
@EnableRabbit
@SpringBootApplication(scanBasePackages = {"org.example.cart", "org.example.common"})
@MapperScan("org.example.cart.mapper")
public class CartServiceApplication {

    public static void main(String[] args) {


        ConfigurableApplicationContext context = SpringApplication.run(CartServiceApplication.class, args);
        Environment env = context.getEnvironment();

        String redisHost = env.getProperty("spring.data.redis.host");
        String redisPort = env.getProperty("spring.data.redis.port");
        String redisPassword = env.getProperty("spring.data.redis.password");

//        String redisHost = env.getProperty("spring.redis.host");
//        String redisPort = env.getProperty("spring.redis.port");
//        String redisPassword = env.getProperty("spring.redis.password");

        System.out.println("=== redis 配置 ===");
        System.out.println("redisHost: " + redisHost);
        System.out.println("redisPort: " + redisPort);
        System.out.println("redisPassword: " + redisPassword);
    }
}