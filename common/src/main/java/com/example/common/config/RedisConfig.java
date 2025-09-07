package com.example.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import io.lettuce.core.ClientOptions;
import io.lettuce.core.protocol.ProtocolVersion;

@Configuration
public class RedisConfig{

 @Value("${spring.redis.host}")
 private String host;
 
 @Value("${spring.redis.port}")
 private int port;
 
 @Value("${spring.redis.username}")
 private String username;
 
 @Value("${spring.redis.password}")
 private String password;
 
 @Value("${spring.redis.database}")
 private int database;

 @Bean
 public LettuceConnectionFactory lettuceConnectionFactory(){
  RedisStandaloneConfiguration redisStandaloneConfiguration=new RedisStandaloneConfiguration();
  redisStandaloneConfiguration.setHostName(host);
  redisStandaloneConfiguration.setPort(port);
  redisStandaloneConfiguration.setUsername(username);
  redisStandaloneConfiguration.setPassword(password);
  redisStandaloneConfiguration.setDatabase(database);
  
  ClientOptions clientOptions=ClientOptions.builder()
   .protocolVersion(ProtocolVersion.RESP2)
   .build();
  
  LettuceClientConfiguration clientConfiguration=LettuceClientConfiguration.builder()
   .clientOptions(clientOptions)
   .build();
  
  return new LettuceConnectionFactory(redisStandaloneConfiguration,clientConfiguration);
 }

 @Bean
 public RedisTemplate<String,Object> redisTemplate(RedisConnectionFactory connectionFactory){
  RedisTemplate<String,Object> template=new RedisTemplate<>();
  template.setConnectionFactory(connectionFactory);
  
  Jackson2JsonRedisSerializer<Object> jackson2JsonRedisSerializer=new Jackson2JsonRedisSerializer<>(Object.class);
  ObjectMapper om=new ObjectMapper();
  om.setVisibility(PropertyAccessor.ALL,JsonAutoDetect.Visibility.ANY);
  om.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,ObjectMapper.DefaultTyping.NON_FINAL);
  jackson2JsonRedisSerializer.setObjectMapper(om);
  
  StringRedisSerializer stringRedisSerializer=new StringRedisSerializer();
  
  template.setKeySerializer(stringRedisSerializer);
  template.setHashKeySerializer(stringRedisSerializer);
  template.setValueSerializer(jackson2JsonRedisSerializer);
  template.setHashValueSerializer(jackson2JsonRedisSerializer);
  template.afterPropertiesSet();
  
  return template;
 }
}