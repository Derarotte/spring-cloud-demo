package com.example.user.controller;

import com.example.common.result.Result;
import com.example.user.dto.UserResponse;
import com.example.user.entity.User;
import com.example.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/users")
@Tag(name="用户管理",description="用户信息管理接口")
public class UserController{
 
 @Autowired
 private UserService userService;

 @GetMapping("/{id}")
 @Operation(summary="根据ID获取用户信息")
 public Result<UserResponse> getUserById(@PathVariable Long id){
  UserResponse user=userService.getUserById(id);
  return Result.success(user);
 }

 @PutMapping("/{id}")
 @Operation(summary="更新用户信息")
 public Result<UserResponse> updateUser(@PathVariable Long id,@RequestBody User user){
  UserResponse updatedUser=userService.updateUser(id,user);
  return Result.success("更新成功",updatedUser);
 }

 @DeleteMapping("/{id}")
 @Operation(summary="删除用户")
 public Result<String> deleteUser(@PathVariable Long id){
  userService.deleteUser(id);
  return Result.success("删除成功");
 }

 @GetMapping("/current")
 @Operation(summary="获取当前用户信息")
 public Result<UserResponse> getCurrentUser(@RequestHeader("X-User-Id") Long userId){
  UserResponse user=userService.getUserById(userId);
  return Result.success(user);
 }
}