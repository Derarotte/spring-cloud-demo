package com.example.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
@Accessors(chain=true)
@TableName("users")
public class User implements Serializable{
 private static final long serialVersionUID=1L;

 @TableId(value="id",type=IdType.ASSIGN_ID)
 private Long id;

 @NotBlank(message="用户名不能为空")
 @Size(min=3,max=20,message="用户名长度必须在3-20之间")
 @TableField("username")
 private String username;

 @NotBlank(message="密码不能为空")
 @Size(min=6,max=20,message="密码长度必须在6-20之间")
 @TableField("password")
 private String password;

 @Email(message="邮箱格式不正确")
 @TableField("email")
 private String email;

 @TableField("phone")
 private String phone;

 @TableField("nickname")
 private String nickname;

 @TableField("avatar")
 private String avatar;

 @TableField("status")
 private Integer status;

 @TableField(value="created_time",fill=FieldFill.INSERT)
 private LocalDateTime createdTime;

 @TableField(value="updated_time",fill=FieldFill.INSERT_UPDATE)
 private LocalDateTime updatedTime;

 @TableLogic
 @TableField("deleted")
 private Integer deleted;
}