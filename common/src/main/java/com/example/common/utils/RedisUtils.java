package com.example.common.utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;
import java.util.Set;
import java.util.Collection;

@Component
public class RedisUtils{
 @Autowired
 private RedisTemplate<String,Object> redisTemplate;

 public boolean expire(String key,long time){
  try{
   if(time>0){
    redisTemplate.expire(key,time,TimeUnit.SECONDS);
   }
   return true;
  }catch(Exception e){
   e.printStackTrace();
   return false;
  }
 }

 public long getExpire(String key){
  return redisTemplate.getExpire(key,TimeUnit.SECONDS);
 }

 public boolean hasKey(String key){
  try{
   return redisTemplate.hasKey(key);
  }catch(Exception e){
   e.printStackTrace();
   return false;
  }
 }

 public void del(String... key){
  if(key!=null&&key.length>0){
   if(key.length==1){
    redisTemplate.delete(key[0]);
   }else{
    redisTemplate.delete((Collection<String>)java.util.Arrays.asList(key));
   }
  }
 }

 public Object get(String key){
  return key==null?null:redisTemplate.opsForValue().get(key);
 }

 public boolean set(String key,Object value){
  try{
   redisTemplate.opsForValue().set(key,value);
   return true;
  }catch(Exception e){
   e.printStackTrace();
   return false;
  }
 }

 public boolean set(String key,Object value,long time){
  try{
   if(time>0){
    redisTemplate.opsForValue().set(key,value,time,TimeUnit.SECONDS);
   }else{
    set(key,value);
   }
   return true;
  }catch(Exception e){
   e.printStackTrace();
   return false;
  }
 }

 public long incr(String key,long delta){
  if(delta<0){
   throw new RuntimeException("递增因子必须大于0");
  }
  return redisTemplate.opsForValue().increment(key,delta);
 }

 public long decr(String key,long delta){
  if(delta<0){
   throw new RuntimeException("递减因子必须大于0");
  }
  return redisTemplate.opsForValue().increment(key,-delta);
 }
}