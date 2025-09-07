package com.example.gateway.filter;

import com.example.common.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import java.util.List;
import java.util.Arrays;

@Slf4j
@Component
public class AuthGlobalFilter implements GlobalFilter,Ordered{
 
 @Autowired
 private JwtUtils jwtUtils;
 
 private static final List<String> SKIP_URLS=Arrays.asList(
  "/user-service/auth/login",
  "/user-service/auth/register",
  "/eureka",
  "/actuator"
 );

 @Override
 public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain){
  ServerHttpRequest request=exchange.getRequest();
  ServerHttpResponse response=exchange.getResponse();
  
  String path=request.getURI().getPath();
  log.info("请求路径:{}",path);
  
  if(isSkipUrl(path)){
   return chain.filter(exchange);
  }
  
  String token=getTokenFromRequest(request);
  if(token==null||!jwtUtils.validateToken(token)){
   log.warn("无效的token:{}",token);
   response.setStatusCode(HttpStatus.UNAUTHORIZED);
   return response.setComplete();
  }
  
  String userId=jwtUtils.getSubject(token);
  ServerHttpRequest mutatedRequest=request.mutate()
   .header("X-User-Id",userId)
   .build();
   
  return chain.filter(exchange.mutate().request(mutatedRequest).build());
 }
 
 private boolean isSkipUrl(String path){
  return SKIP_URLS.stream().anyMatch(path::contains);
 }
 
 private String getTokenFromRequest(ServerHttpRequest request){
  String authHeader=request.getHeaders().getFirst("Authorization");
  if(authHeader!=null&&authHeader.startsWith("Bearer ")){
   return authHeader.substring(7);
  }
  return null;
 }

 @Override
 public int getOrder(){
  return -100;
 }
}