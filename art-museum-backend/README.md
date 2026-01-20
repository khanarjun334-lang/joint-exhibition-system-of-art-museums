# 美术馆联合展览系统 - 后端服务

基于 Spring Boot 的美术馆联合展览管理系统后端服务。

## 技术栈

### 核心框架
- Spring Boot 2.7.x
- Spring Security
- Spring AOP

### 数据访问
- MyBatis Plus 3.5.x
- MySQL 5.7+
- Druid

### 工具库
- Lombok
- Hutool
- JWT
- Jackson
- Validation

## 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+

## 快速开始

## 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd art-museum-backend
```

### 2. 配置数据库

```bash
# 创建数据库并导入表结构
mysql -u root -p < ../sql/01_schema.sql

# 导入测试数据
mysql -u root -p art_museum < ../sql/02_test_data.sql
```

### 3. 修改配置文件

编辑 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/art_museum?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: your_password
```

### 4. 启动项目

```bash
# 使用Maven启动
mvn spring-boot:run

# 或打包后运行
mvn clean package
java -jar target/art-museum-backend-1.0.0.jar
```

### 5. 访问应用

- 应用地址: http://localhost:8080
- API文档: http://localhost:8080/doc.html

### 6. 默认管理员账号

```
用户名: admin
密码: admin123
```

注意：生产环境请务必修改默认密码。

## 配置说明

### 主要配置项

```yaml
# 服务器配置
server:
  port: 8080

# 数据源配置
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/art_museum
    username: root
    password: your_password
    
# 文件上传配置
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 50MB

# JWT配置
jwt:
  secret: your-secret-key
  expiration: 86400000

# 文件存储配置
file:
  upload-path: ./uploads
  url-prefix: /uploads
```

### 多环境配置

- `application-dev.yml` - 开发环境
- `application-test.yml` - 测试环境
- `application-prod.yml` - 生产环境

激活方式：

```bash
java -jar app.jar --spring.profiles.active=prod
```

## API文档

启动项目后访问：http://localhost:8080/doc.html

### 主要API模块

#### 认证授权
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `GET /api/auth/info` - 获取当前用户信息

#### 美术馆管理
- `GET /api/museums` - 获取美术馆列表
- `GET /api/museums/{id}` - 获取美术馆详情
- `POST /api/museums` - 创建美术馆
- `PUT /api/museums/{id}` - 更新美术馆
- `DELETE /api/museums/{id}` - 删除美术馆

#### 艺术品管理
- `GET /api/artworks` - 获取艺术品列表
- `GET /api/artworks/{id}` - 获取艺术品详情
- `POST /api/artworks` - 创建艺术品
- `PUT /api/artworks/{id}` - 更新艺术品

#### 展览管理
- `GET /api/exhibitions` - 获取展览列表
- `GET /api/exhibitions/{id}` - 获取展览详情
- `POST /api/exhibitions` - 创建展览
- `PUT /api/exhibitions/{id}` - 更新展览

#### 预约管理
- `GET /api/reservations` - 获取预约列表
- `POST /api/reservations` - 创建预约
- `PUT /api/reservations/{id}/cancel` - 取消预约
- `GET /api/reservations/available-slots` - 获取可用时段

### API响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 项目结构

```
art-museum-backend/
├── src/
│   ├── main/
│   │   ├── java/com/artmuseum/
│   │   │   ├── common/              # 公共模块
│   │   │   │   ├── annotation/      # 自定义注解
│   │   │   │   ├── aspect/          # AOP切面
│   │   │   │   ├── config/          # 配置类
│   │   │   │   ├── exception/       # 异常处理
│   │   │   │   ├── interceptor/     # 拦截器
│   │   │   │   ├── result/          # 统一响应
│   │   │   │   └── utils/           # 工具类
│   │   │   ├── controller/          # 控制器
│   │   │   ├── dto/                 # 数据传输对象
│   │   │   ├── entity/              # 实体类
│   │   │   ├── mapper/              # MyBatis Mapper
│   │   │   ├── service/             # 服务接口
│   │   │   │   └── impl/            # 服务实现
│   │   │   └── vo/                  # 视图对象
│   │   └── resources/
│   │       ├── application.yml      # 配置文件
│   │       └── mapper/              # MyBatis XML
│   └── test/                        # 测试代码
├── pom.xml                          # Maven配置
└── README.md                        # 项目说明
```

## 数据库设计

### 核心表说明

- `sys_user` - 用户表
- `biz_art_museum` - 美术馆表
- `biz_artist` - 艺术家表
- `biz_artwork` - 艺术品表
- `biz_exhibition` - 展览表
- `biz_reservation` - 预约表
- `cms_news` - 新闻表
- `cms_banner` - 轮播图表

详细的数据库设计文档请查看 `../sql/README.md`

## 开发指南

### 代码规范

- 遵循阿里巴巴Java开发手册
- 使用Lombok简化代码
- 统一使用RESTful API风格
- 所有接口返回统一的Result对象

### 分层架构

```
Controller (控制层)
    ↓
Service (业务层)
    ↓
Mapper (数据访问层)
    ↓
Database (数据库)
```

### 新增功能开发流程

1. 创建实体类 (entity/)
2. 创建Mapper接口 (mapper/)
3. 创建DTO和VO (dto/, vo/)
4. 创建Service (service/, service/impl/)
5. 创建Controller (controller/)

## 部署说明

### 打包

```bash
mvn clean package
```

### 部署到服务器

```bash
# 上传jar包到服务器
scp target/art-museum-backend-1.0.0.jar user@server:/app/

# 启动应用
java -jar art-museum-backend-1.0.0.jar --spring.profiles.active=prod

# 后台运行
nohup java -jar art-museum-backend-1.0.0.jar --spring.profiles.active=prod > app.log 2>&1 &
```

### Docker部署

```dockerfile
FROM openjdk:8-jdk-slim
WORKDIR /app
COPY target/art-museum-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# 构建镜像
docker build -t art-museum-backend .

# 运行容器
docker run -d -p 8080:8080 art-museum-backend
```

## 常见问题

### Q1: 启动时报错 "Access denied for user"
检查数据库配置，确保用户名密码正确，并且用户有足够的权限。

### Q2: 文件上传失败
检查 `file.upload-path` 配置，确保目录存在且有写入权限。

### Q3: JWT Token过期
调整 `jwt.expiration` 配置，单位为毫秒。

### Q4: 如何修改管理员密码
```sql
UPDATE sys_user SET password = '新密码的BCrypt加密值' WHERE username = 'admin';
```

## 许可证

本项目采用 MIT 许可证。
