package com.example.order.controller;

import com.example.common.result.Result;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/orders")
@Tag(name="订单管理",description="订单管理相关接口")
public class OrderController{
 
 @Autowired
 private OrderService orderService;

 @PostMapping
 @Operation(summary="创建订单")
 public Result<OrderResponse> createOrder(
  @RequestHeader("X-User-Id") Long userId,
  @Valid @RequestBody CreateOrderRequest request){
  OrderResponse order=orderService.createOrder(userId,request);
  return Result.success("订单创建成功",order);
 }

 @GetMapping("/{id}")
 @Operation(summary="根据ID获取订单")
 public Result<OrderResponse> getOrderById(@PathVariable Long id){
  OrderResponse order=orderService.getOrderById(id);
  return Result.success(order);
 }

 @GetMapping("/user/{userId}")
 @Operation(summary="获取用户订单列表")
 public Result<List<OrderResponse>> getOrdersByUserId(@PathVariable Long userId){
  List<OrderResponse> orders=orderService.getOrdersByUserId(userId);
  return Result.success(orders);
 }

 @GetMapping("/my")
 @Operation(summary="获取当前用户订单列表")
 public Result<List<OrderResponse>> getMyOrders(@RequestHeader("X-User-Id") Long userId){
  List<OrderResponse> orders=orderService.getOrdersByUserId(userId);
  return Result.success(orders);
 }

 @PutMapping("/{id}/status")
 @Operation(summary="更新订单状态")
 public Result<OrderResponse> updateOrderStatus(
  @PathVariable Long id,
  @RequestParam Integer status){
  OrderResponse order=orderService.updateOrderStatus(id,status);
  return Result.success("状态更新成功",order);
 }

 @DeleteMapping("/{id}")
 @Operation(summary="删除订单")
 public Result<String> deleteOrder(@PathVariable Long id){
  orderService.deleteOrder(id);
  return Result.success("删除成功");
 }

 @GetMapping("/status/{status}")
 @Operation(summary="根据状态获取订单列表")
 public Result<List<OrderResponse>> getOrdersByStatus(@PathVariable Integer status){
  List<OrderResponse> orders=orderService.getOrdersByStatus(status);
  return Result.success(orders);
 }
}