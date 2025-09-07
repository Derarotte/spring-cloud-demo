package com.example.common.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Slf4j
@Component
public class JwtUtils{
 private static final String SECRET_KEY="SpringCloudMicroservicesSecretKeyForProductionEnvironment";
 private static final long EXPIRATION_TIME=86400000L;
 private static final SecretKey key=Keys.hmacShaKeyFor(SECRET_KEY.getBytes());

 public String generateToken(String subject){
  return Jwts.builder()
   .setSubject(subject)
   .setIssuedAt(new Date())
   .setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
   .signWith(key,SignatureAlgorithm.HS256)
   .compact();
 }

 public String generateToken(String subject,Map<String,Object> claims){
  return Jwts.builder()
   .setClaims(claims)
   .setSubject(subject)
   .setIssuedAt(new Date())
   .setExpiration(new Date(System.currentTimeMillis()+EXPIRATION_TIME))
   .signWith(key,SignatureAlgorithm.HS256)
   .compact();
 }

 public Claims parseToken(String token){
  try{
   return Jwts.parserBuilder()
    .setSigningKey(key)
    .build()
    .parseClaimsJws(token)
    .getBody();
  }catch(JwtException e){
   log.error("JWT解析失败:{}",e.getMessage());
   throw new RuntimeException("Token无效");
  }
 }

 public String getSubject(String token){
  return parseToken(token).getSubject();
 }

 public boolean isTokenExpired(String token){
  try{
   Date expiration=parseToken(token).getExpiration();
   return expiration.before(new Date());
  }catch(Exception e){
   return true;
  }
 }

 public boolean validateToken(String token){
  try{
   parseToken(token);
   return !isTokenExpired(token);
  }catch(Exception e){
   return false;
  }
 }
}