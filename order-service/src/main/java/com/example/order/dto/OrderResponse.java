package com.example.order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class OrderResponse{
 private Long id;
 private Long userId;
 private String orderNo;
 private String productName;
 private BigDecimal productPrice;
 private Integer quantity;
 private BigDecimal totalAmount;
 private Integer status;
 private String statusDesc;
 private String remark;
 private LocalDateTime createdTime;
 private LocalDateTime updatedTime;
}