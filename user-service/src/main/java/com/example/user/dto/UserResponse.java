package com.example.user.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class UserResponse{
 private Long id;
 private String username;
 private String email;
 private String phone;
 private String nickname;
 private String avatar;
 private Integer status;
 private LocalDateTime createdTime;
 private LocalDateTime updatedTime;
}