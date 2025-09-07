package com.example.gateway.controller;

import com.example.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/fallback")
public class FallbackController{

 @GetMapping("/user")
 public Result<String> userFallback(){
  log.warn("用户服务熔断降级");
  return Result.error("用户服务暂时不可用,请稍后重试");
 }

 @GetMapping("/order")
 public Result<String> orderFallback(){
  log.warn("订单服务熔断降级");
  return Result.error("订单服务暂时不可用,请稍后重试");
 }
}