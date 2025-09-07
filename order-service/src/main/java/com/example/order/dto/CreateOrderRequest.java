package com.example.order.dto;

import lombok.Data;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class CreateOrderRequest{
 @NotBlank(message="商品名称不能为空")
 private String productName;
 
 @NotNull(message="商品价格不能为空")
 @DecimalMin(value="0.01",message="商品价格必须大于0")
 private BigDecimal productPrice;
 
 @NotNull(message="购买数量不能为空")
 private Integer quantity;
 
 private String remark;
}