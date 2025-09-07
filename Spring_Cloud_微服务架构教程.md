# Spring Cloud 微服务架构完整教程

## 目录
1. [什么是 Spring Cloud](#什么是-spring-cloud)
2. [为什么使用 Spring Cloud](#为什么使用-spring-cloud)
3. [核心组件介绍](#核心组件介绍)
4. [项目架构概览](#项目架构概览)
5. [环境搭建](#环境搭建)
6. [服务注册中心 - Eureka](#服务注册中心---eureka)
7. [配置中心 - Config Server](#配置中心---config-server)
8. [API 网关 - Spring Cloud Gateway](#api-网关---spring-cloud-gateway)
9. [微服务实现 - 用户服务](#微服务实现---用户服务)
10. [服务间通信 - OpenFeign](#服务间通信---openfeign)
11. [熔断器 - Resilience4j](#熔断器---resilience4j)
12. [Redis 缓存集成](#redis-缓存集成)
13. [数据库集成 - MyBatis-Plus](#数据库集成---mybatis-plus)
14. [JWT 认证与授权](#jwt-认证与授权)
15. [Docker 容器化部署](#docker-容器化部署)
16. [测试与监控](#测试与监控)
17. [常见问题解决](#常见问题解决)

---

## 什么是 Spring Cloud

Spring Cloud 是基于 Spring Boot 实现的微服务架构开发工具集，它提供了在分布式系统（如配置管理、服务发现、熔断器、智能路由、微代理、控制总线、一次性令牌、全局锁、领导选举、分布式会话、集群状态）环境中服务治理的解决方案。

### 核心特点：
- **分布式/版本化配置**
- **服务注册和发现**
- **路由**
- **服务间调用**
- **负载均衡**
- **熔断器**
- **全局锁**
- **领导选举与集群状态**
- **分布式消息传递**

---

## 为什么使用 Spring Cloud

### 1. 微服务架构的优势

#### 传统单体应用的问题：
```
┌─────────────────────────────────┐
│                                 │
│        单体应用                  │
│                                 │
│  ┌─────────┐ ┌─────────────────┐ │
│  │  用户   │ │    订单管理      │ │
│  │  管理   │ │                │ │
│  └─────────┘ └─────────────────┘ │
│  ┌─────────┐ ┌─────────────────┐ │
│  │  商品   │ │    支付处理      │ │
│  │  管理   │ │                │ │
│  └─────────┘ └─────────────────┘ │
│                                 │
└─────────────────────────────────┘
        │
        ▼
   单一数据库
```

**问题：**
- 部署困难（整个应用需要重新部署）
- 技术栈单一
- 扩展性差
- 容错性低（一个模块出错影响整个系统）

#### 微服务架构解决方案：
```
┌─────────────────────────────────────────────────────┐
│                  API Gateway                        │
│                 (统一入口)                          │
└─────────────────┬───────────────────────────────────┘
                  │
     ┌────────────┼────────────┐
     │            │            │
┌────▼────┐  ┌────▼────┐  ┌────▼────┐
│ 用户服务 │  │ 订单服务 │  │ 商品服务 │
│         │  │         │  │         │
│ MySQL   │  │ MySQL   │  │ MySQL   │
└─────────┘  └─────────┘  └─────────┘
     │            │            │
     └────────────┼────────────┘
                  │
        ┌─────────▼─────────┐
        │   服务注册中心     │
        │    (Eureka)       │
        └───────────────────┘
```

### 2. Spring Cloud 的价值

- **开箱即用**：提供完整的微服务解决方案
- **生态完整**：与 Spring 生态系统无缝集成
- **企业级**：经过大规模生产环境验证
- **社区活跃**：持续更新和维护

---

## 核心组件介绍

### 1. 服务注册与发现
- **Eureka Server**: 服务注册中心
- **Eureka Client**: 服务注册客户端

### 2. 配置管理
- **Config Server**: 配置中心服务端
- **Config Client**: 配置中心客户端

### 3. API 网关
- **Spring Cloud Gateway**: 新一代网关
- **路由、过滤、限流、认证**

### 4. 服务调用
- **OpenFeign**: 声明式服务调用
- **LoadBalancer**: 负载均衡

### 5. 熔断器
- **Resilience4j**: 熔断、重试、限流
- **Hystrix**: 已不推荐使用

### 6. 链路追踪
- **Sleuth**: 分布式链路追踪
- **Zipkin**: 链路追踪 UI

---

## 项目架构概览

本项目采用以下架构：

```
├── spring/                          # 根目录
│   ├── pom.xml                     # 父级 Maven 配置
│   ├── eureka-server/              # 服务注册中心
│   ├── config-server/              # 配置中心
│   ├── gateway/                    # API 网关
│   ├── user-service/               # 用户服务
│   ├── order-service/              # 订单服务
│   ├── common/                     # 通用组件
│   └── docker-compose.yml          # Docker 编排文件
```

### 技术栈：
- **Spring Boot 3.1.5**
- **Spring Cloud 2022.0.4**
- **Java 17**
- **MySQL 8.0**
- **Redis 7.4.5**
- **MyBatis-Plus 3.5.4**
- **JWT 认证**
- **Docker 容器化**

---

## 环境搭建

### 1. 系统要求
```bash
# Java 版本
java -version
# 输出：openjdk version "17.0.16" 2024-07-16

# Maven 版本
mvn -version
# 输出：Apache Maven 3.6.3

# Docker 版本
docker --version
# 输出：Docker version 24.0.5

# MySQL 8.0
mysql --version
# 输出：mysql  Ver 8.0.35

# Redis 7.4.5
redis-server --version
# 输出：Redis server v=7.4.5
```

### 2. 基础服务启动

#### MySQL 服务
```bash
# 启动 MySQL 服务
sudo systemctl start mysql

# 创建数据库
mysql -u root -p
CREATE DATABASE microservices;
USE microservices;

# 创建用户表
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(20),
    status TINYINT DEFAULT 1,
    created_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
);
```

#### Redis 服务
```bash
# 启动 Redis 服务
redis-server --daemonize yes --port 6379 --requirepass redis123

# 测试连接
redis-cli -p 6379 -a redis123
127.0.0.1:6379> ping
PONG
```

---

## 服务注册中心 - Eureka

### 1. Eureka Server 配置

#### Maven 依赖 (eureka-server/pom.xml)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <parent>
        <artifactId>spring-cloud-microservices</artifactId>
        <groupId>com.example</groupId>
        <version>1.0.0</version>
    </parent>
    <modelVersion>4.0.0</modelVersion>

    <artifactId>eureka-server</artifactId>

    <dependencies>
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
    </dependencies>
</project>
```

#### 主启动类
```java
package com.example.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication{
 public static void main(String[] args){
  SpringApplication.run(EurekaServerApplication.class,args);
 }
}
```

#### 配置文件 (application.yml)
```yaml
server:
  port: 8761

spring:
  application:
    name: eureka-server
  security:
    user:
      name: admin
      password: admin123

eureka:
  instance:
    hostname: localhost
  client:
    register-with-eureka: false    # 不注册自己
    fetch-registry: false          # 不拉取注册信息
    service-url:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
  server:
    enable-self-preservation: false # 关闭自我保护模式
    eviction-interval-timer-in-ms: 60000 # 清理间隔
```

### 2. 启动服务
```bash
cd eureka-server
mvn spring-boot:run

# 访问 Eureka 控制台
# http://localhost:8761
# 用户名：admin，密码：admin123
```

---

## 配置中心 - Config Server

### 1. Config Server 实现

#### Maven 依赖
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-config-server</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

#### 主启动类
```java
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication{
 public static void main(String[] args){
  SpringApplication.run(ConfigServerApplication.class,args);
 }
}
```

#### 配置文件
```yaml
server:
  port: 8888

spring:
  application:
    name: config-server
  cloud:
    config:
      server:
        git:
          uri: file:///${user.home}/config-repo
          search-paths: config
          default-label: main
        native:
          search-locations: classpath:/config/

eureka:
  client:
    service-url:
      defaultZone: http://admin:admin123@localhost:8761/eureka/
```

### 2. 创建配置文件

在 `src/main/resources/config/` 目录下创建配置文件：

```yaml
# user-service-dev.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/microservices
    username: root
    password: root123
  redis:
    host: localhost
    port: 6379
    password: redis123

jwt:
  secret: mySecretKey
  expiration: 86400
```

---

## API 网关 - Spring Cloud Gateway

### 1. Gateway 配置

#### Maven 依赖
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-gateway</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-netflix-eureka-client</artifactId>
</dependency>
```

#### 路由配置
```yaml
server:
  port: 8080

spring:
  application:
    name: gateway
  cloud:
    gateway:
      routes:
        - id: user-service
          uri: lb://user-service
          predicates:
            - Path=/api/users/**
          filters:
            - StripPrefix=1
        - id: order-service
          uri: lb://order-service
          predicates:
            - Path=/api/orders/**
          filters:
            - StripPrefix=1
      default-filters:
        - DedupeResponseHeader=Access-Control-Allow-Credentials Access-Control-Allow-Origin
      globalcors:
        corsConfigurations:
          '[/**]':
            allowedOrigins: "*"
            allowedMethods: "*"
            allowedHeaders: "*"
```

### 2. 自定义过滤器

#### JWT 认证过滤器
```java
@Component
public class JwtAuthenticationFilter implements GlobalFilter,Ordered{

 @Override
 public Mono<Void> filter(ServerWebExchange exchange,GatewayFilterChain chain){
  ServerHttpRequest request=exchange.getRequest();
  
  // 排除不需要认证的路径
  if(isExcludedPath(request.getPath().value())){
   return chain.filter(exchange);
  }
  
  String token=extractToken(request);
  if(token==null||!validateToken(token)){
   return unauthorized(exchange);
  }
  
  return chain.filter(exchange);
 }
 
 private boolean isExcludedPath(String path){
  return path.startsWith("/auth/")||path.startsWith("/public/");
 }
 
 @Override
 public int getOrder(){
  return -100;
 }
}
```

---

## 微服务实现 - 用户服务

### 1. 项目结构
```
user-service/
├── src/main/java/
│   └── com/example/user/
│       ├── UserServiceApplication.java    # 启动类
│       ├── controller/                    # 控制器层
│       │   ├── AuthController.java        # 认证控制器
│       │   └── UserController.java        # 用户控制器
│       ├── service/                       # 业务逻辑层
│       │   ├── UserService.java           # 服务接口
│       │   └── impl/
│       │       └── UserServiceImpl.java   # 服务实现
│       ├── entity/                        # 实体类
│       │   └── User.java                  # 用户实体
│       ├── dto/                           # 数据传输对象
│       │   ├── LoginRequest.java          # 登录请求
│       │   ├── RegisterRequest.java       # 注册请求
│       │   └── UserResponse.java          # 用户响应
│       ├── mapper/                        # 数据访问层
│       │   └── UserMapper.java            # 用户Mapper
│       └── config/                        # 配置类
│           └── SecurityConfig.java        # 安全配置
└── src/main/resources/
    ├── application.yml                    # 配置文件
    └── mapper/
        └── UserMapper.xml                 # MyBatis映射文件
```

### 2. 核心代码实现

#### 用户实体类
```java
@Data
@TableName("users")
public class User{
 @TableId(type=IdType.ASSIGN_ID)
 private Long id;
 
 @NotBlank(message="用户名不能为空")
 private String username;
 
 @JsonIgnore
 private String password;
 
 @Email(message="邮箱格式不正确")
 private String email;
 
 private String phone;
 private Integer status;
 
 @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
 @TableField("created_time")
 private LocalDateTime createdTime;
 
 @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
 @TableField("updated_time")
 private LocalDateTime updatedTime;
 
 @TableLogic
 private Integer deleted;
}
```

#### 认证控制器
```java
@RestController
@RequestMapping("/auth")
@Tag(name="认证接口",description="用户登录注册相关接口")
public class AuthController{
 
 @Autowired
 private UserService userService;

 @PostMapping("/login")
 @Operation(summary="用户登录")
 public Result<Map<String,String>> login(@Valid @RequestBody LoginRequest request){
  String token=userService.login(request);
  Map<String,String> data=new HashMap<>();
  data.put("token",token);
  data.put("tokenType","Bearer");
  return Result.success("登录成功",data);
 }

 @PostMapping("/register")
 @Operation(summary="用户注册")
 public Result<UserResponse> register(@Valid @RequestBody RegisterRequest request){
  UserResponse user=userService.register(request);
  return Result.success("注册成功",user);
 }
}
```

#### 用户服务实现
```java
@Service
@Transactional
public class UserServiceImpl implements UserService{
 
 @Autowired
 private UserMapper userMapper;
 
 @Autowired
 private PasswordEncoder passwordEncoder;
 
 @Autowired
 private JwtUtils jwtUtils;
 
 @Autowired
 private RedisTemplate<String,Object> redisTemplate;

 @Override
 public String login(LoginRequest request){
  // 查询用户
  User user=userMapper.selectOne(
   new LambdaQueryWrapper<User>()
    .eq(User::getUsername,request.getUsername())
    .eq(User::getDeleted,0)
  );
  
  if(user==null){
   throw new BusinessException("用户不存在");
  }
  
  // 验证密码
  if(!passwordEncoder.matches(request.getPassword(),user.getPassword())){
   throw new BusinessException("密码错误");
  }
  
  // 检查用户状态
  if(user.getStatus()!=1){
   throw new BusinessException("用户已被禁用");
  }
  
  // 生成JWT令牌
  String token=jwtUtils.generateToken(user.getId(),user.getUsername());
  
  // 存储用户信息到Redis（可选）
  String userKey="user:"+user.getId();
  redisTemplate.opsForValue().set(userKey,user,Duration.ofHours(24));
  
  return token;
 }

 @Override
 public UserResponse register(RegisterRequest request){
  // 检查用户名是否已存在
  User existUser=userMapper.selectOne(
   new LambdaQueryWrapper<User>()
    .eq(User::getUsername,request.getUsername())
    .eq(User::getDeleted,0)
  );
  
  if(existUser!=null){
   throw new BusinessException("用户名已存在");
  }
  
  // 创建新用户
  User user=new User();
  user.setUsername(request.getUsername());
  user.setPassword(passwordEncoder.encode(request.getPassword()));
  user.setEmail(request.getEmail());
  user.setPhone(request.getPhone());
  user.setStatus(1);
  user.setCreatedTime(LocalDateTime.now());
  user.setUpdatedTime(LocalDateTime.now());
  
  userMapper.insert(user);
  
  return convertToResponse(user);
 }
}
```

---

## 服务间通信 - OpenFeign

### 1. Feign 客户端配置

#### Maven 依赖
```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-openfeign</artifactId>
</dependency>
```

#### 启用 Feign
```java
@SpringBootApplication
@EnableFeignClients
public class OrderServiceApplication{
 public static void main(String[] args){
  SpringApplication.run(OrderServiceApplication.class,args);
 }
}
```

### 2. Feign 接口定义

#### 用户服务 Feign 接口
```java
@FeignClient(name="user-service",fallback=UserServiceFallback.class)
public interface UserServiceClient{
 
 @GetMapping("/users/{id}")
 Result<UserResponse> getUserById(@PathVariable("id") Long id);
 
 @GetMapping("/users/current")
 Result<UserResponse> getCurrentUser(@RequestHeader("X-User-Id") Long userId);
}
```

#### 降级处理
```java
@Component
public class UserServiceFallback implements UserServiceClient{
 
 @Override
 public Result<UserResponse> getUserById(Long id){
  log.warn("调用用户服务失败，返回默认用户信息");
  UserResponse defaultUser=new UserResponse();
  defaultUser.setId(id);
  defaultUser.setUsername("默认用户");
  return Result.success(defaultUser);
 }
}
```

### 3. Feign 配置

#### 全局配置
```yaml
feign:
  client:
    config:
      default:
        connectTimeout: 5000
        readTimeout: 10000
        loggerLevel: basic
  hystrix:
    enabled: true
  compression:
    request:
      enabled: true
    response:
      enabled: true
```

---

## 熔断器 - Resilience4j

### 1. 依赖配置

```xml
<dependency>
    <groupId>org.springframework.cloud</groupId>
    <artifactId>spring-cloud-starter-circuitbreaker-resilience4j</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

### 2. 熔断器配置

```yaml
resilience4j:
  circuitbreaker:
    instances:
      userService:
        slidingWindowSize: 10                    # 滑动窗口大小
        failureRateThreshold: 50                 # 失败率阈值
        waitDurationInOpenState: 30s             # 熔断器打开后等待时间
        permittedNumberOfCallsInHalfOpenState: 5 # 半开状态允许调用数
        slowCallRateThreshold: 100               # 慢调用率阈值
        slowCallDurationThreshold: 2s            # 慢调用时间阈值
  retry:
    instances:
      userService:
        maxAttempts: 3                           # 最大重试次数
        waitDuration: 1s                         # 重试间隔
  timelimiter:
    instances:
      userService:
        timeoutDuration: 5s                      # 超时时间
```

### 3. 熔断器使用

#### 注解方式
```java
@Service
public class OrderService{
 
 @Autowired
 private UserServiceClient userServiceClient;
 
 @CircuitBreaker(name="userService",fallbackMethod="getUserByIdFallback")
 @Retry(name="userService")
 @TimeLimiter(name="userService")
 public CompletableFuture<UserResponse> getUserById(Long userId){
  return CompletableFuture.supplyAsync(()->
   userServiceClient.getUserById(userId).getData()
  );
 }
 
 public CompletableFuture<UserResponse> getUserByIdFallback(Long userId,Exception ex){
  log.warn("获取用户信息失败，执行降级逻辑: {}",ex.getMessage());
  UserResponse defaultUser=new UserResponse();
  defaultUser.setId(userId);
  defaultUser.setUsername("默认用户");
  return CompletableFuture.completedFuture(defaultUser);
 }
}
```

---

## Redis 缓存集成

### 1. Redis 配置类

```java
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
  
  // 重要：使用 RESP2 协议解决 Redis 7 认证问题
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
  
  // JSON 序列化配置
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
```

### 2. Redis 配置文件

```yaml
spring:
  redis:
    host: localhost
    port: 6379
    username: default      # Redis 7 需要设置用户名
    password: redis123
    timeout: 6000ms
    database: 0
    client-type: lettuce
    lettuce:
      pool:
        max-active: 8
        max-wait: -1ms
        max-idle: 8
        min-idle: 0

# 禁用 Redis 健康检查（避免启动时连接错误）
management:
  health:
    redis:
      enabled: false
```

### 3. 缓存使用示例

```java
@Service
public class UserServiceImpl implements UserService{
 
 @Autowired
 private RedisTemplate<String,Object> redisTemplate;
 
 @Override
 @Cacheable(value="users",key="#id")
 public UserResponse getUserById(Long id){
  // 先从缓存获取
  String cacheKey="user:"+id;
  UserResponse cached=(UserResponse)redisTemplate.opsForValue().get(cacheKey);
  if(cached!=null){
   return cached;
  }
  
  // 数据库查询
  User user=userMapper.selectById(id);
  if(user==null){
   throw new BusinessException("用户不存在");
  }
  
  UserResponse response=convertToResponse(user);
  
  // 存入缓存，过期时间1小时
  redisTemplate.opsForValue().set(cacheKey,response,Duration.ofHours(1));
  
  return response;
 }
}
```

---

## 数据库集成 - MyBatis-Plus

### 1. 依赖配置

```xml
<dependency>
    <groupId>com.baomidou</groupId>
    <artifactId>mybatis-plus-boot-starter</artifactId>
    <version>3.5.4.1</version>
</dependency>
<dependency>
    <groupId>mysql</groupId>
    <artifactId>mysql-connector-java</artifactId>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>com.alibaba</groupId>
    <artifactId>druid-spring-boot-starter</artifactId>
    <version>1.2.20</version>
</dependency>
```

### 2. 数据库配置

```yaml
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://localhost:3306/microservices?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&useSSL=false&allowPublicKeyRetrieval=true
    username: root
    password: root123
    type: com.alibaba.druid.pool.DruidDataSource
    druid:
      initial-size: 5
      min-idle: 5
      max-active: 20
      max-wait: 60000
      filters: stat,wall
      web-stat-filter:
        enabled: true
        url-pattern: /*
        exclusions: "*.js,*.gif,*.jpg,*.png,*.css,*.ico,/druid/*"
      stat-view-servlet:
        enabled: true
        url-pattern: /druid/*
        login-username: admin
        login-password: admin123

mybatis-plus:
  configuration:
    map-underscore-to-camel-case: true
    cache-enabled: false
    call-setters-on-nulls: true
    jdbc-type-for-null: 'null'
    log-impl: org.apache.ibatis.logging.stdout.StdOutImpl
  global-config:
    db-config:
      id-type: ASSIGN_ID
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
  mapper-locations: classpath*:/mapper/*.xml
```

### 3. Mapper 接口

```java
@Mapper
public interface UserMapper extends BaseMapper<User>{
 
 // 自定义查询方法
 @Select("SELECT * FROM users WHERE username = #{username} AND deleted = 0")
 User findByUsername(@Param("username") String username);
 
 // 复杂查询
 IPage<User> selectUserPage(IPage<User> page,@Param("keyword") String keyword);
}
```

---

## JWT 认证与授权

### 1. JWT 工具类

```java
@Component
public class JwtUtils{
 
 @Value("${jwt.secret}")
 private String secret;
 
 @Value("${jwt.expiration}")
 private Long expiration;
 
 // 生成JWT令牌
 public String generateToken(Long userId,String username){
  Map<String,Object> claims=new HashMap<>();
  claims.put("userId",userId);
  claims.put("username",username);
  return createToken(claims,username);
 }
 
 private String createToken(Map<String,Object> claims,String subject){
  return Jwts.builder()
   .setClaims(claims)
   .setSubject(subject)
   .setIssuedAt(new Date(System.currentTimeMillis()))
   .setExpiration(new Date(System.currentTimeMillis()+expiration*1000))
   .signWith(SignatureAlgorithm.HS512,secret)
   .compact();
 }
 
 // 从令牌中获取用户名
 public String getUsernameFromToken(String token){
  return getClaimFromToken(token,Claims::getSubject);
 }
 
 // 从令牌中获取用户ID
 public Long getUserIdFromToken(String token){
  Claims claims=getAllClaimsFromToken(token);
  return Long.valueOf(claims.get("userId").toString());
 }
 
 // 验证令牌
 public Boolean validateToken(String token,String username){
  String tokenUsername=getUsernameFromToken(token);
  return tokenUsername.equals(username)&&!isTokenExpired(token);
 }
 
 private Boolean isTokenExpired(String token){
  Date expiration=getExpirationDateFromToken(token);
  return expiration.before(new Date());
 }
}
```

### 2. 安全配置

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig{

 @Bean
 public PasswordEncoder passwordEncoder(){
  return new BCryptPasswordEncoder();
 }

 @Bean
 public SecurityFilterChain filterChain(HttpSecurity http) throws Exception{
  http.csrf().disable()
   .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
   .and()
   .authorizeHttpRequests(authz->authz
    .requestMatchers("/auth/**").permitAll()
    .requestMatchers("/actuator/**").permitAll()
    .requestMatchers("/swagger-ui/**","/v3/api-docs/**").permitAll()
    .anyRequest().authenticated()
   );
  return http.build();
 }
}
```

---

## Docker 容器化部署

### 1. Dockerfile 示例

#### Eureka Server
```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app
COPY target/eureka-server-1.0.0.jar app.jar

EXPOSE 8761
ENTRYPOINT ["java","-jar","app.jar"]
```

#### User Service
```dockerfile
FROM openjdk:17-jdk-slim

WORKDIR /app
COPY target/user-service-1.0.0.jar app.jar
COPY wait-for-it.sh .
RUN chmod +x wait-for-it.sh

EXPOSE 8081
ENTRYPOINT ["./wait-for-it.sh","mysql:3306","--","java","-jar","app.jar"]
```

### 2. Docker Compose 配置

```yaml
version: '3.8'

services:
  mysql:
    image: mysql:8.0
    container_name: mysql-microservices
    environment:
      MYSQL_ROOT_PASSWORD: root123
      MYSQL_DATABASE: microservices
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql
    networks:
      - microservices-network

  redis:
    image: redis:7.4.5
    container_name: redis-microservices
    command: redis-server --requirepass redis123 --appendonly yes
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - microservices-network

  eureka-server:
    build: ./eureka-server
    container_name: eureka-server
    ports:
      - "8761:8761"
    networks:
      - microservices-network
    healthcheck:
      test: ["CMD","curl","-f","http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3

  config-server:
    build: ./config-server
    container_name: config-server
    ports:
      - "8888:8888"
    depends_on:
      - eureka-server
    networks:
      - microservices-network

  user-service:
    build: ./user-service
    container_name: user-service
    ports:
      - "8081:8081"
    depends_on:
      - mysql
      - redis
      - eureka-server
    environment:
      - SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/microservices?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&useSSL=false&allowPublicKeyRetrieval=true
      - SPRING_REDIS_HOST=redis
    networks:
      - microservices-network

  gateway:
    build: ./gateway
    container_name: gateway
    ports:
      - "8080:8080"
    depends_on:
      - eureka-server
      - user-service
    networks:
      - microservices-network

volumes:
  mysql_data:
  redis_data:

networks:
  microservices-network:
    driver: bridge
```

### 3. 部署脚本

```bash
#!/bin/bash

# 构建项目
echo "构建项目..."
mvn clean package -DskipTests

# 构建Docker镜像
echo "构建Docker镜像..."
docker-compose build

# 启动服务
echo "启动微服务..."
docker-compose up -d

# 检查服务状态
echo "检查服务状态..."
docker-compose ps

echo "部署完成！"
echo "Eureka Server: http://localhost:8761"
echo "API Gateway: http://localhost:8080"
echo "用户服务: http://localhost:8081"
```

---

## 测试与监控

### 1. API 测试

#### 用户注册
```bash
curl -X POST http://localhost:8080/api/users/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "phone": "13800138000"
  }'
```

#### 用户登录
```bash
curl -X POST http://localhost:8080/api/users/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456"
  }'
```

#### 获取用户信息
```bash
curl -X GET http://localhost:8080/api/users/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 2. 监控配置

#### Actuator 监控
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  metrics:
    export:
      prometheus:
        enabled: true
```

#### 健康检查
```bash
# 检查服务健康状态
curl http://localhost:8081/actuator/health

# 检查指标信息
curl http://localhost:8081/actuator/metrics
```

---

## 常见问题解决

### 1. Redis 认证问题

**问题**：`NOAUTH HELLO must be called with the client already authenticated`

**解决方案**：
```java
// 在 RedisConfig 中使用 RESP2 协议
ClientOptions clientOptions=ClientOptions.builder()
 .protocolVersion(ProtocolVersion.RESP2)
 .build();
```

```yaml
# 在 application.yml 中配置用户名
spring:
  redis:
    host: localhost
    port: 6379
    username: default  # Redis 7 需要设置用户名
    password: redis123
```

### 2. Spring Boot 3.x 兼容性

**问题**：`javax.validation` 包不存在

**解决方案**：
```java
// 替换导入
import javax.validation.Valid;           // 旧版本
import jakarta.validation.Valid;         // 新版本

import javax.servlet.http.HttpServlet;   // 旧版本  
import jakarta.servlet.http.HttpServlet; // 新版本
```

### 3. Eureka 自动注册

**问题**：Spring Boot 3.x 中 `@EnableEurekaClient` 已过时

**解决方案**：
```java
// 删除 @EnableEurekaClient 注解，Spring Boot 3.x 会自动启用
@SpringBootApplication
// @EnableEurekaClient  // 删除此注解
public class UserServiceApplication{
 public static void main(String[] args){
  SpringApplication.run(UserServiceApplication.class,args);
 }
}
```

### 4. JWT 配置

**问题**：JWT 密钥配置不当导致签名验证失败

**解决方案**：
```yaml
jwt:
  secret: myVerySecretKeyThatShouldBeAtLeast256BitsLong  # 至少256位
  expiration: 86400  # 24小时，单位：秒
```

### 5. 数据库连接问题

**问题**：MySQL 8.0 连接认证问题

**解决方案**：
```sql
-- 修改用户认证方式
ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'root123';
FLUSH PRIVILEGES;
```

```yaml
# 在连接URL中添加参数
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/microservices?useUnicode=true&characterEncoding=utf8&serverTimezone=GMT%2B8&useSSL=false&allowPublicKeyRetrieval=true
```

---

## 总结

本教程详细介绍了基于 Spring Cloud 的微服务架构实现，包括：

1. **核心组件**：Eureka、Config Server、Gateway、Feign、Resilience4j
2. **数据层**：MyBatis-Plus + MySQL + Redis
3. **安全认证**：JWT + Spring Security
4. **容器化**：Docker + Docker Compose
5. **监控运维**：Actuator + Prometheus

### 关键技术点：
- ✅ **服务注册发现**：实现服务自动注册和发现
- ✅ **配置中心**：统一管理所有服务配置
- ✅ **API 网关**：统一入口，路由、认证、限流
- ✅ **服务调用**：Feign 声明式调用
- ✅ **容错处理**：熔断器、重试、超时控制
- ✅ **缓存集成**：Redis 分布式缓存
- ✅ **安全认证**：JWT 无状态认证
- ✅ **数据访问**：MyBatis-Plus ORM
- ✅ **容器化部署**：Docker 一键部署

### 生产环境建议：
1. **配置外部化**：使用配置中心管理敏感信息
2. **日志集中化**：集成 ELK 或类似日志系统
3. **链路追踪**：集成 Sleuth + Zipkin
4. **API 文档**：使用 Swagger/OpenAPI
5. **性能监控**：集成 Micrometer + Prometheus
6. **持续集成**：Jenkins + GitLab CI/CD

这个项目为构建生产级微服务系统提供了完整的参考实现，可以根据实际需求进行扩展和定制。