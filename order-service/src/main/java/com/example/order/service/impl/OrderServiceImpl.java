package com.example.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.exception.BusinessException;
import com.example.common.result.Result;
import com.example.order.entity.Order;
import com.example.order.mapper.OrderMapper;
import com.example.order.service.OrderService;
import com.example.order.dto.CreateOrderRequest;
import com.example.order.dto.OrderResponse;
import com.example.order.dto.UserInfo;
import com.example.order.feign.UserServiceFeign;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper,Order> implements OrderService{
 
 @Autowired
 private OrderMapper orderMapper;
 
 @Autowired
 private UserServiceFeign userServiceFeign;
 
 private static final Map<Integer,String> STATUS_MAP=new HashMap<>();
 static{
  STATUS_MAP.put(0,"待支付");
  STATUS_MAP.put(1,"已支付");
  STATUS_MAP.put(2,"已发货");
  STATUS_MAP.put(3,"已完成");
  STATUS_MAP.put(4,"已取消");
 }

 @Override
 @Transactional
 public OrderResponse createOrder(Long userId,CreateOrderRequest request){
  Result<UserInfo> userResult=userServiceFeign.getUserById(userId);
  if(userResult.getCode()!=200||userResult.getData()==null){
   throw new BusinessException(400,"用户信息获取失败");
  }
  
  Order order=new Order();
  order.setUserId(userId);
  order.setOrderNo(generateOrderNo());
  order.setProductName(request.getProductName());
  order.setProductPrice(request.getProductPrice());
  order.setQuantity(request.getQuantity());
  order.setTotalAmount(request.getProductPrice().multiply(new BigDecimal(request.getQuantity())));
  order.setStatus(0);
  order.setRemark(request.getRemark());
  
  if(!save(order)){
   throw new BusinessException(500,"订单创建失败");
  }
  
  log.info("订单创建成功,订单ID:{}",order.getId());
  return convertToResponse(order);
 }

 @Override
 public OrderResponse getOrderById(Long id){
  Order order=getById(id);
  if(order==null){
   throw new BusinessException(404,"订单不存在");
  }
  return convertToResponse(order);
 }

 @Override
 public List<OrderResponse> getOrdersByUserId(Long userId){
  List<Order> orders=orderMapper.findByUserId(userId);
  return orders.stream().map(this::convertToResponse).collect(Collectors.toList());
 }

 @Override
 @Transactional
 public OrderResponse updateOrderStatus(Long id,Integer status){
  Order order=getById(id);
  if(order==null){
   throw new BusinessException(404,"订单不存在");
  }
  
  if(!isValidStatusTransition(order.getStatus(),status)){
   throw new BusinessException(400,"订单状态流转不合法");
  }
  
  order.setStatus(status);
  if(!updateById(order)){
   throw new BusinessException(500,"状态更新失败");
  }
  
  log.info("订单状态更新成功,订单ID:{},新状态:{}",id,status);
  return convertToResponse(order);
 }

 @Override
 @Transactional
 public boolean deleteOrder(Long id){
  Order order=getById(id);
  if(order==null){
   throw new BusinessException(404,"订单不存在");
  }
  
  if(order.getStatus()!=0&&order.getStatus()!=4){
   throw new BusinessException(400,"只能删除待支付或已取消的订单");
  }
  
  if(!removeById(id)){
   throw new BusinessException(500,"删除失败");
  }
  
  log.info("订单删除成功,订单ID:{}",id);
  return true;
 }

 @Override
 public List<OrderResponse> getOrdersByStatus(Integer status){
  List<Order> orders=orderMapper.findByStatus(status);
  return orders.stream().map(this::convertToResponse).collect(Collectors.toList());
 }
 
 private OrderResponse convertToResponse(Order order){
  OrderResponse response=new OrderResponse();
  response.setId(order.getId());
  response.setUserId(order.getUserId());
  response.setOrderNo(order.getOrderNo());
  response.setProductName(order.getProductName());
  response.setProductPrice(order.getProductPrice());
  response.setQuantity(order.getQuantity());
  response.setTotalAmount(order.getTotalAmount());
  response.setStatus(order.getStatus());
  response.setStatusDesc(STATUS_MAP.get(order.getStatus()));
  response.setRemark(order.getRemark());
  response.setCreatedTime(order.getCreatedTime());
  response.setUpdatedTime(order.getUpdatedTime());
  return response;
 }
 
 private String generateOrderNo(){
  return "ORD"+System.currentTimeMillis()+
   LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
 }
 
 private boolean isValidStatusTransition(Integer currentStatus,Integer newStatus){
  if(currentStatus.equals(newStatus))return false;
  switch(currentStatus){
   case 0:return newStatus==1||newStatus==4;
   case 1:return newStatus==2||newStatus==4;
   case 2:return newStatus==3;
   case 3:case 4:return false;
   default:return false;
  }
 }
}