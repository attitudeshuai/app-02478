package com.bookstore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class OrderStatusRequest {
    @NotBlank(message = "订单状态不能为空")
    @Pattern(regexp = "^(待发货|已发货|已完成)$", message = "订单状态只能是：待发货、已发货、已完成")
    private String orderStatus;
}
