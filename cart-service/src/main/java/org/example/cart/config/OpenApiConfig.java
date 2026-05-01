package org.example.cart.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI cartServiceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Cart Service API")
                .description("购物车服务接口文档")
                .version("v1.0")
                .license(new License().name("Apache 2.0")));
    }

    @Bean
    public GroupedOpenApi cartApiGroup() {
        return GroupedOpenApi.builder()
                .group("cart-service")
                .pathsToMatch("/api/**")
                .build();
    }
}
