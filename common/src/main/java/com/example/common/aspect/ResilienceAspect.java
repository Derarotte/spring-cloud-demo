package com.example.common.aspect;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class ResilienceAspect{

 @Around("@annotation(circuitBreaker)")
 public Object circuitBreakerAround(ProceedingJoinPoint joinPoint,CircuitBreaker circuitBreaker) throws Throwable{
  String methodName=joinPoint.getSignature().getName();
  log.debug("执行熔断器方法:{}",methodName);
  try{
   return joinPoint.proceed();
  }catch(Exception e){
   log.error("熔断器方法{}执行失败:{}",methodName,e.getMessage());
   throw e;
  }
 }

 @Around("@annotation(retry)")
 public Object retryAround(ProceedingJoinPoint joinPoint,Retry retry) throws Throwable{
  String methodName=joinPoint.getSignature().getName();
  log.debug("执行重试方法:{}",methodName);
  try{
   return joinPoint.proceed();
  }catch(Exception e){
   log.warn("重试方法{}执行失败:{}",methodName,e.getMessage());
   throw e;
  }
 }
}