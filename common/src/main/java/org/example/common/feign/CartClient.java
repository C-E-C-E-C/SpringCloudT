package org.example.common.feign;

import org.example.common.pojo.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;

@FeignClient(name = "cart-service", contextId = "cartClient", path = "/api/cart")
public interface CartClient {
    // 清空购物车
    @DeleteMapping("/clear")
    Result<Boolean> clear();
}
