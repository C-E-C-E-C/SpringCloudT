package org.example.product;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cache.annotation.EnableCaching;
/**
 * 商品服务启动类。
 */
@EnableCaching(proxyTargetClass = true)
@EnableDiscoveryClient
@SpringBootApplication(scanBasePackages = {"org.example.product", "org.example.common"})
@MapperScan("org.example.product.mapper")
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}