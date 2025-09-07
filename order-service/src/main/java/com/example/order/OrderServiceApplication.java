package com.example.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication(scanBasePackages = {"com.example.order", "com.example.common"})
@EnableFeignClients
@MapperScan("com.example.order.mapper")
public class OrderServiceApplication{
 public static void main(String[] args){
  SpringApplication.run(OrderServiceApplication.class,args);
 }
}