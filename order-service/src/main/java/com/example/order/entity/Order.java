package com.example.order.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
@Accessors(chain=true)
@TableName("orders")
public class Order implements Serializable{
 private static final long serialVersionUID=1L;

 @TableId(value="id",type=IdType.ASSIGN_ID)
 private Long id;

 @NotNull(message="用户ID不能为空")
 @TableField("user_id")
 private Long userId;

 @TableField("order_no")
 private String orderNo;

 @NotNull(message="商品名称不能为空")
 @TableField("product_name")
 private String productName;

 @NotNull(message="商品价格不能为空")
 @DecimalMin(value="0.01",message="商品价格必须大于0")
 @TableField("product_price")
 private BigDecimal productPrice;

 @NotNull(message="购买数量不能为空")
 @TableField("quantity")
 private Integer quantity;

 @TableField("total_amount")
 private BigDecimal totalAmount;

 @TableField("status")
 private Integer status;

 @TableField("remark")
 private String remark;

 @TableField(value="created_time",fill=FieldFill.INSERT)
 private LocalDateTime createdTime;

 @TableField(value="updated_time",fill=FieldFill.INSERT_UPDATE)
 private LocalDateTime updatedTime;

 @TableLogic
 @TableField("deleted")
 private Integer deleted;
}