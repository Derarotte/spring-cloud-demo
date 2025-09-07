package com.example.order.feign;

import com.example.common.result.Result;
import com.example.order.dto.UserInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(value="user-service",fallback=UserServiceFallback.class)
public interface UserServiceFeign{
 
 @GetMapping("/users/{id}")
 Result<UserInfo> getUserById(@PathVariable("id") Long id);
}