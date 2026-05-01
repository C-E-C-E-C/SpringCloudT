package org.example.common.feign;

import org.example.common.pojo.Result;
import org.example.common.pojo.dto.ProductRemoteDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", contextId = "productClient", path = "/api/product")
public interface ProductClient {

    @GetMapping("/{id}")
    Result<ProductRemoteDTO> getById(@PathVariable("id") Long id);
}
