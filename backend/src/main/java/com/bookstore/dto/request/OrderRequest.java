package com.bookstore.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class OrderRequest {
    @NotNull(message = "地址ID不能为空")
    private Long addressId;
}
