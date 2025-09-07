package com.example.common.exception;

import com.example.common.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler{

 @ExceptionHandler(BusinessException.class)
 public Result<String> handleBusinessException(BusinessException e){
  log.error("业务异常:",e);
  return Result.error(e.getCode(),e.getMessage());
 }

 @ExceptionHandler(MethodArgumentNotValidException.class)
 public Result<String> handleValidationException(MethodArgumentNotValidException e){
  BindingResult bindingResult=e.getBindingResult();
  StringBuilder sb=new StringBuilder();
  for(FieldError fieldError:bindingResult.getFieldErrors()){
   sb.append(fieldError.getField()).append(":").append(fieldError.getDefaultMessage()).append(";");
  }
  log.error("参数校验异常:{}",sb.toString());
  return Result.error(400,sb.toString());
 }

 @ExceptionHandler(Exception.class)
 public Result<String> handleException(Exception e){
  log.error("系统异常:",e);
  return Result.error("系统异常,请联系管理员");
 }
}