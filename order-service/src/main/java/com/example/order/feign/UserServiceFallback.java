package com.example.order.feign;

import com.example.common.result.Result;
import com.example.order.dto.UserInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class UserServiceFallback implements UserServiceFeign{

 @Override
 public Result<UserInfo> getUserById(Long id){
  log.error("用户服务调用失败,用户ID:{}",id);
  UserInfo userInfo=new UserInfo();
  userInfo.setId(id);
  userInfo.setUsername("未知用户");
  return Result.success(userInfo);
 }
}