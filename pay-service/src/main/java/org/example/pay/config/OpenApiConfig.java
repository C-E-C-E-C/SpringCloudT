package org.example.pay.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI payServiceOpenAPI() {
        return new OpenAPI().info(new Info()
                .title("Pay Service API")
                .description("支付服务接口文档")
                .version("v1.0")
                .license(new License().name("Apache 2.0")));
    }

    @Bean
    public GroupedOpenApi payApiGroup() {
        return GroupedOpenApi.builder()
                .group("pay-service")
                .pathsToMatch("/api/**")
                .build();
    }
}
