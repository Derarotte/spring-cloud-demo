# Spring Cloud微服务架构

生产级别的Spring Cloud微服务项目，包含完整的微服务治理功能。

## 项目架构

```
spring-cloud-microservices/
├── eureka-server/          # 注册中心
├── config-server/          # 配置中心
├── gateway/               # API网关
├── user-service/          # 用户服务
├── order-service/         # 订单服务
├── common/               # 公共模块
├── docker-compose.yml    # Docker编排文件
└── init.sql             # 数据库初始化脚本
```

## 技术栈

- **框架版本**: Spring Boot 3.1.5 + Spring Cloud 2022.0.4
- **注册中心**: Eureka Server
- **配置中心**: Spring Cloud Config
- **API网关**: Spring Cloud Gateway
- **服务调用**: OpenFeign
- **熔断器**: Resilience4j
- **数据库**: MySQL 8.0 + MyBatis-Plus
- **缓存**: Redis 7.x
- **连接池**: Druid
- **监控**: Micrometer + Actuator
- **文档**: SpringDoc OpenAPI 3
- **容器化**: Docker + Docker Compose

## 功能特性

### 服务治理
- [x] 服务注册与发现 (Eureka)
- [x] 配置中心统一管理
- [x] API网关路由转发
- [x] 负载均衡 (Ribbon)
- [x] 服务熔断降级 (Resilience4j)
- [x] 服务限流 (Gateway Filter)

### 安全认证
- [x] JWT Token认证
- [x] 网关统一鉴权
- [x] 用户状态管理

### 数据处理
- [x] MyBatis-Plus ORM
- [x] 数据库连接池 (Druid)
- [x] Redis缓存
- [x] 分页查询
- [x] 逻辑删除

### 监控运维
- [x] 健康检查 (Actuator)
- [x] 指标监控 (Micrometer)
- [x] 日志管理
- [x] Docker容器化
- [x] 优雅启动关闭

## 快速开始

### 环境要求
- Java 17+
- Maven 3.6+
- Docker & Docker Compose

### 本地开发启动

1. **启动基础服务**
```bash
# 启动MySQL和Redis
docker-compose up -d mysql redis

# 等待数据库初始化完成
docker-compose logs -f mysql
```

2. **启动微服务**
```bash
# 1.启动注册中心
cd eureka-server && mvn spring-boot:run

# 2.启动配置中心
cd config-server && mvn spring-boot:run

# 3.启动网关
cd gateway && mvn spring-boot:run

# 4.启动用户服务
cd user-service && mvn spring-boot:run

# 5.启动订单服务
cd order-service && mvn spring-boot:run
```

### Docker容器化启动

```bash
# 编译打包所有服务
mvn clean package -DskipTests

# 启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看服务日志
docker-compose logs -f gateway
```

## 服务端口

| 服务 | 端口 | 访问地址 |
|-----|-----|---------|
| Eureka Server | 8761 | http://localhost:8761 |
| Config Server | 8888 | http://localhost:8888 |
| API Gateway | 8080 | http://localhost:8080 |
| User Service | 8081 | http://localhost:8081 |
| Order Service | 8082 | http://localhost:8082 |
| MySQL | 3306 | localhost:3306 |
| Redis | 6379 | localhost:6379 |

## API文档

各服务的Swagger文档地址:
- 用户服务: http://localhost:8081/swagger-ui.html
- 订单服务: http://localhost:8082/swagger-ui.html

## 测试用例

### 用户注册登录
```bash
# 用户注册
curl -X POST http://localhost:8080/user-service/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456",
    "email": "test@example.com",
    "nickname": "测试用户"
  }'

# 用户登录
curl -X POST http://localhost:8080/user-service/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "123456"
  }'
```

### 订单管理
```bash
# 创建订单 (需要token)
curl -X POST http://localhost:8080/order-service/orders \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "productName": "测试商品",
    "productPrice": 99.99,
    "quantity": 2,
    "remark": "测试订单"
  }'

# 查询订单列表
curl -X GET http://localhost:8080/order-service/orders/my \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## 监控面板

- **Eureka控制台**: http://localhost:8761 (admin/admin123)
- **Druid监控**: http://localhost:8081/druid (admin/admin123)
- **Actuator健康检查**: http://localhost:8080/actuator/health

## 配置说明

### 数据库配置
- 用户: root/root123
- 数据库: microservices
- 编码: utf8mb4

### Redis配置
- 密码: redis123
- 用户服务使用DB0
- 订单服务使用DB1

### JWT配置
- 过期时间: 24小时
- 密钥: SpringCloudMicroservicesSecretKeyForProductionEnvironment

## 性能优化

### JVM参数
```
-Xmx1g -Xms512m
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:+HeapDumpOnOutOfMemoryError
```

### 连接池配置
- 初始连接数: 5
- 最小空闲连接数: 5  
- 最大活跃连接数: 20
- 最大等待时间: 60秒

## 故障排查

### 常见问题

1. **服务启动失败**
   - 检查端口占用: `netstat -tulpn | grep :8761`
   - 查看日志: `docker-compose logs service-name`

2. **数据库连接失败**
   - 确保MySQL服务正常: `docker-compose ps mysql`
   - 检查数据库配置和网络连接

3. **Redis连接失败**
   - 检查Redis服务状态
   - 验证密码配置

4. **服务调用失败**
   - 检查Eureka注册状态
   - 查看网关路由配置
   - 验证服务间网络连通性

## 扩展功能

项目预留了以下扩展接口:
- [ ] 分布式事务 (Seata)
- [ ] 链路追踪 (Sleuth + Zipkin)
- [ ] 消息队列 (RabbitMQ/RocketMQ)
- [ ] 配置加密解密
- [ ] 多环境配置管理
- [ ] 自动化部署 (Jenkins/GitHub Actions)