package com.example.user.controller;

import com.example.common.result.Result;
import com.example.user.dto.LoginRequest;
import com.example.user.dto.RegisterRequest;
import com.example.user.dto.UserResponse;
import com.example.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name="认证接口",description="用户登录注册相关接口")
public class AuthController{
 
 @Autowired
 private UserService userService;

 @PostMapping("/login")
 @Operation(summary="用户登录")
 public Result<Map<String,String>> login(@Valid @RequestBody LoginRequest request){
  String token=userService.login(request);
  Map<String,String> data=new HashMap<>();
  data.put("token",token);
  data.put("tokenType","Bearer");
  return Result.success("登录成功",data);
 }

 @PostMapping("/register")
 @Operation(summary="用户注册")
 public Result<UserResponse> register(@Valid @RequestBody RegisterRequest request){
  UserResponse user=userService.register(request);
  return Result.success("注册成功",user);
 }
}