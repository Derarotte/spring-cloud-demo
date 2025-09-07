package com.example.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.exception.BusinessException;
import com.example.common.utils.JwtUtils;
import com.example.common.utils.RedisUtils;
import com.example.user.entity.User;
import com.example.user.mapper.UserMapper;
import com.example.user.service.UserService;
import com.example.user.dto.LoginRequest;
import com.example.user.dto.RegisterRequest;
import com.example.user.dto.UserResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper,User> implements UserService{
 
 @Autowired
 private UserMapper userMapper;
 
 @Autowired
 private JwtUtils jwtUtils;
 
 @Autowired
 private RedisUtils redisUtils;
 
 @Autowired
 private PasswordEncoder passwordEncoder;

 @Override
 public String login(LoginRequest request){
  User user=userMapper.findByUsername(request.getUsername());
  if(user==null){
   throw new BusinessException(400,"用户不存在");
  }
  
  if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
   throw new BusinessException(400,"密码错误");
  }
  
  if(user.getStatus()!=1){
   throw new BusinessException(400,"用户已被禁用");
  }
  
  String token=jwtUtils.generateToken(user.getId().toString());
  redisUtils.set("user_token_"+user.getId(),token,86400);
  
  log.info("用户登录成功,用户ID:{}",user.getId());
  return token;
 }

 @Override
 @Transactional
 public UserResponse register(RegisterRequest request){
  if(userMapper.findByUsername(request.getUsername())!=null){
   throw new BusinessException(400,"用户名已存在");
  }
  
  if(StringUtils.hasText(request.getEmail())&&userMapper.findByEmail(request.getEmail())!=null){
   throw new BusinessException(400,"邮箱已被注册");
  }
  
  User user=new User();
  user.setUsername(request.getUsername());
  user.setPassword(passwordEncoder.encode(request.getPassword()));
  user.setEmail(request.getEmail());
  user.setPhone(request.getPhone());
  user.setNickname(request.getNickname()!=null?request.getNickname():request.getUsername());
  user.setStatus(1);
  
  if(!save(user)){
   throw new BusinessException(500,"注册失败");
  }
  
  log.info("用户注册成功,用户ID:{}",user.getId());
  return convertToResponse(user);
 }

 @Override
 public UserResponse getUserById(Long id){
  User user=getById(id);
  if(user==null){
   throw new BusinessException(404,"用户不存在");
  }
  return convertToResponse(user);
 }

 @Override
 @Transactional
 public UserResponse updateUser(Long id,User updateUser){
  User user=getById(id);
  if(user==null){
   throw new BusinessException(404,"用户不存在");
  }
  
  if(StringUtils.hasText(updateUser.getNickname())){
   user.setNickname(updateUser.getNickname());
  }
  if(StringUtils.hasText(updateUser.getEmail())){
   User existUser=userMapper.findByEmail(updateUser.getEmail());
   if(existUser!=null&&!existUser.getId().equals(id)){
    throw new BusinessException(400,"邮箱已被其他用户使用");
   }
   user.setEmail(updateUser.getEmail());
  }
  if(StringUtils.hasText(updateUser.getPhone())){
   user.setPhone(updateUser.getPhone());
  }
  if(StringUtils.hasText(updateUser.getAvatar())){
   user.setAvatar(updateUser.getAvatar());
  }
  
  if(!updateById(user)){
   throw new BusinessException(500,"更新失败");
  }
  
  log.info("用户信息更新成功,用户ID:{}",id);
  return convertToResponse(user);
 }

 @Override
 @Transactional
 public boolean deleteUser(Long id){
  if(!removeById(id)){
   throw new BusinessException(500,"删除失败");
  }
  
  redisUtils.del("user_token_"+id);
  log.info("用户删除成功,用户ID:{}",id);
  return true;
 }
 
 private UserResponse convertToResponse(User user){
  UserResponse response=new UserResponse();
  response.setId(user.getId());
  response.setUsername(user.getUsername());
  response.setEmail(user.getEmail());
  response.setPhone(user.getPhone());
  response.setNickname(user.getNickname());
  response.setAvatar(user.getAvatar());
  response.setStatus(user.getStatus());
  response.setCreatedTime(user.getCreatedTime());
  response.setUpdatedTime(user.getUpdatedTime());
  return response;
 }
}