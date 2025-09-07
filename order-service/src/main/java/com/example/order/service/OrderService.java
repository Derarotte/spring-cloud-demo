package com.example.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.order.entity.Order;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.dto.OrderResponse;
import java.util.List;

public interface OrderService extends IService<Order>{
 
 OrderResponse createOrder(Long userId,CreateOrderRequest request);
 
 OrderResponse getOrderById(Long id);
 
 List<OrderResponse> getOrdersByUserId(Long userId);
 
 OrderResponse updateOrderStatus(Long id,Integer status);
 
 boolean deleteOrder(Long id);
 
 List<OrderResponse> getOrdersByStatus(Integer status);
}