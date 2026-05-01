package org.example.order.entity.dto;


import io.swagger.v3.oas.annotations.media.Schema;



public class CreateOrderRequest {
    

    /**
     * 收件人。
     */
    @Schema(description = "收件人")
    private String receiver;

    /**
     * 收件电话。
     */
    @Schema(description = "收件电话")
    private String phone;

    /**
     * 收货地址。
     */
    @Schema(description = "收货地址")
    private String address;

}
