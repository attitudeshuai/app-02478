package com.bookstore.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AddressRequest {
    @NotBlank(message = "收件人不能为空")
    @Size(max = 20, message = "收件人姓名最多20个字符")
    private String recipient;
    
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @NotBlank(message = "详细地址不能为空")
    @Size(max = 255, message = "地址最多255个字符")
    private String address;
    
    private Boolean isDefault = false;
}
