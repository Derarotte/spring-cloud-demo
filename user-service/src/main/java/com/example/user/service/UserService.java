package com.example.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.user.entity.User;
import com.example.user.dto.LoginRequest;
import com.example.user.dto.RegisterRequest;
import com.example.user.dto.UserResponse;

public interface UserService extends IService<User>{
 
 String login(LoginRequest request);
 
 UserResponse register(RegisterRequest request);
 
 UserResponse getUserById(Long id);
 
 UserResponse updateUser(Long id,User user);
 
 boolean deleteUser(Long id);
}