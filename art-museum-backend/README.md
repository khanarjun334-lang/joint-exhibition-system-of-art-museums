# 美术馆联合展览系统 - 后端服务

<div align="center">

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-5.7+-blue)
![MyBatis Plus](https://img.shields.io/badge/MyBatis%20Plus-3.5.x-red)
![License](https://img.shields.io/badge/License-MIT-yellow)

基于 Spring Boot 的美术馆联合展览管理系统后端服务

[功能特性](#功能特性) • [技术栈](#技术栈) • [快速开始](#快速开始) • [API文档](#api文档) • [项目结构](#项目结构)

</div>

---

## 📋 目录

- [功能特性](#功能特性)
- [技术栈](#技术栈)
- [环境要求](#环境要求)
- [快速开始](#快速开始)
- [配置说明](#配置说明)
- [API文档](#api文档)
- [项目结构](#项目结构)
- [数据库设计](#数据库设计)
- [开发指南](#开发指南)
- [部署说明](#部署说明)
- [常见问题](#常见问题)

---

## ✨ 功能特性

### 核心功能模块

#### 🏛️ 美术馆管理
- 美术馆信息管理（基本信息、开放时间、设施服务）
- 展厅管理（楼层、面积、容量）
- 美术馆数据统计与分析

#### 🎨 艺术品管理
- 艺术品信息管理（作品、作者、年代、材质等）
- 艺术品分类管理
- 艺术品借出/归还记录
- 艺术品状态追踪（在库、展出、借出、维护）

#### 🖼️ 展览管理
- 展览创建与编辑
- 展览状态管理（草稿、待审核、已发布、进行中、已结束）
- 展览艺术品关联
- 展览时间与开放时间配置
- 策展人信息与寄语

#### 🤝 联合展览
- 联合展览创建与管理
- 多馆协作机制
- 成员邀请与确认
- 艺术品提交与审核
- 收益结算管理

#### 📅 预约系统
- 在线预约功能
- 时段管理与名额控制
- 预约状态管理（已预约、已取消、已签到）
- 候补队列机制
- 预约通知提醒

#### 👥 用户管理
- 用户注册与登录
- 角色权限管理（管理员、馆长、普通用户）
- 用户信息管理
- 操作日志记录

#### 📰 CMS内容管理
- 新闻公告发布
- 轮播图管理
- 页面模板系统
- 艺术品内容编辑
- 富文本编辑支持

#### 📊 统计分析
- 预约数据统计
- 展览浏览统计
- 用户行为分析
- 数据可视化支持

---

## 🛠️ 技术栈

### 核心框架
- **Spring Boot 2.7.x** - 应用框架
- **Spring Security** - 安全认证
- **Spring AOP** - 面向切面编程

### 数据访问
- **MyBatis Plus 3.5.x** - ORM框架
- **MySQL 5.7+** - 关系型数据库
- **Druid** - 数据库连接池

### 工具库
- **Lombok** - 简化Java代码
- **Hutool** - Java工具类库
- **JWT** - Token认证
- **Jackson** - JSON处理
- **Validation** - 参数校验

### 开发工具
- **Maven** - 项目管理
- **Git** - 版本控制
- **Swagger/Knife4j** - API文档

---

## 📦 环境要求

| 软件 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 17+ | 推荐使用 OpenJDK 17 |
| Maven | 3.6+ | 项目构建工具 |
| MySQL | 5.7+ | 数据库，推荐 8.0+ |
| IDE | - | 推荐 IntelliJ IDEA |

---

## 🚀 快速开始

### 1. 克隆项目

```bash
git clone <repository-url>
cd art-museum-backend
```

### 2. 配置数据库

```bash
# 创建数据库并导入表结构
mysql -u root -p < ../sql/01_schema.sql

# 导入测试数据（可选）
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
# 方式1：使用Maven
mvn spring-boot:run

# 方式2：使用IDE
# 直接运行 ArtMuseumApplication.java 主类

# 方式3：打包后运行
mvn clean package
java -jar target/art-museum-backend-1.0.0.jar
```

### 5. 访问应用

- **应用地址**: http://localhost:8080
- **API文档**: http://localhost:8080/doc.html
- **健康检查**: http://localhost:8080/actuator/health

### 6. 默认管理员账号

```
用户名: admin
密码: admin123
```

⚠️ **重要**: 生产环境请务必修改默认密码！

---

## ⚙️ 配置说明

### application.yml 配置项

```yaml
# 服务器配置
server:
  port: 8080
  servlet:
    context-path: /

# 数据源配置
spring:
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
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
  expiration: 86400000  # 24小时

# 管理员配置
admin:
  username: admin
  password: admin123
  nickname: 系统管理员

# 文件存储配置
file:
  upload-path: ./uploads
  url-prefix: /uploads
```

### 环境配置

支持多环境配置：
- `application-dev.yml` - 开发环境
- `application-test.yml` - 测试环境
- `application-prod.yml` - 生产环境

激活方式：
```bash
# 方式1：配置文件
spring.profiles.active=dev

# 方式2：启动参数
java -jar app.jar --spring.profiles.active=prod
```

---

## 📚 API文档

### 访问方式

启动项目后访问：http://localhost:8080/doc.html

### 主要API模块

#### 认证授权
- `POST /api/auth/login` - 用户登录
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/logout` - 用户登出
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
- `DELETE /api/artworks/{id}` - 删除艺术品

#### 展览管理
- `GET /api/exhibitions` - 获取展览列表
- `GET /api/exhibitions/{id}` - 获取展览详情
- `POST /api/exhibitions` - 创建展览
- `PUT /api/exhibitions/{id}` - 更新展览
- `PUT /api/exhibitions/{id}/status` - 更新展览状态

#### 预约管理
- `GET /api/reservations` - 获取预约列表
- `GET /api/reservations/my` - 获取我的预约
- `POST /api/reservations` - 创建预约
- `PUT /api/reservations/{id}/cancel` - 取消预约
- `GET /api/reservations/available-slots` - 获取可用时段

### API响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {
    // 响应数据
  }
}
```

---

## 📁 项目结构

```
art-museum-backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/artmuseum/
│   │   │       ├── common/              # 公共模块
│   │   │       │   ├── annotation/      # 自定义注解
│   │   │       │   ├── aspect/          # AOP切面
│   │   │       │   ├── config/          # 配置类
│   │   │       │   ├── exception/       # 异常处理
│   │   │       │   ├── handler/         # 处理器
│   │   │       │   ├── interceptor/     # 拦截器
│   │   │       │   ├── result/          # 统一响应
│   │   │       │   └── utils/           # 工具类
│   │   │       ├── config/              # 业务配置
│   │   │       ├── controller/          # 控制器
│   │   │       ├── dto/                 # 数据传输对象
│   │   │       ├── entity/              # 实体类
│   │   │       ├── mapper/              # MyBatis Mapper
│   │   │       ├── service/             # 服务接口
│   │   │       │   └── impl/            # 服务实现
│   │   │       ├── task/                # 定时任务
│   │   │       ├── vo/                  # 视图对象
│   │   │       └── ArtMuseumApplication.java  # 启动类
│   │   └── resources/
│   │       ├── sql/                     # SQL脚本
│   │       ├── application.yml          # 主配置文件
│   │       ├── application-dev.yml      # 开发环境配置
│   │       ├── application-prod.yml     # 生产环境配置
│   │       └── logback-spring.xml       # 日志配置
│   └── test/                            # 测试代码
├── uploads/                             # 文件上传目录
├── pom.xml                              # Maven配置
└── README.md                            # 项目说明
```

---

## 🗄️ 数据库设计

### 核心表说明

| 表名 | 说明 | 主要字段 |
|------|------|---------|
| sys_user | 用户表 | id, username, password, role |
| biz_art_museum | 美术馆表 | id, name, address, open_time |
| biz_artist | 艺术家表 | id, name, nationality, art_style |
| biz_artwork | 艺术品表 | id, name, author, museum_id |
| biz_exhibition | 展览表 | id, name, museum_id, start_date |
| biz_reservation | 预约表 | id, user_id, exhibition_id, visit_date |
| cms_news | 新闻表 | id, title, content, publish_time |
| cms_banner | 轮播图表 | id, title, image, link_type |

详细的数据库设计文档请查看 `../sql/README.md`

---

## 💻 开发指南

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

1. **创建实体类** (`entity/`)
   ```java
   @Data
   @TableName("biz_example")
   public class Example {
       @TableId(type = IdType.AUTO)
       private Long id;
       private String name;
   }
   ```

2. **创建Mapper接口** (`mapper/`)
   ```java
   public interface ExampleMapper extends BaseMapper<Example> {
   }
   ```

3. **创建DTO和VO** (`dto/`, `vo/`)
   ```java
   @Data
   public class ExampleDTO {
       @NotBlank(message = "名称不能为空")
       private String name;
   }
   ```

4. **创建Service** (`service/`, `service/impl/`)
   ```java
   public interface ExampleService {
       void create(ExampleDTO dto);
   }
   ```

5. **创建Controller** (`controller/`)
   ```java
   @RestController
   @RequestMapping("/api/examples")
   public class ExampleController {
       @PostMapping
       public Result<Void> create(@RequestBody @Validated ExampleDTO dto) {
           exampleService.create(dto);
           return Result.success();
       }
   }
   ```

### 日志使用

```java
@Slf4j
public class ExampleService {
    public void doSomething() {
        log.info("开始执行业务逻辑");
        log.error("发生错误", exception);
    }
}
```

### 异常处理

```java
// 业务异常
throw new BusinessException(ResultCode.PARAM_ERROR);

// 自定义消息
throw new BusinessException("自定义错误消息");
```

---

## 🚢 部署说明

### 打包

```bash
# 清理并打包
mvn clean package -DskipTests

# 生成的jar文件位于
target/art-museum-backend-1.0.0.jar
```

### 部署到服务器

```bash
# 1. 上传jar包到服务器
scp target/art-museum-backend-1.0.0.jar user@server:/app/

# 2. 启动应用
java -jar art-museum-backend-1.0.0.jar --spring.profiles.active=prod

# 3. 后台运行
nohup java -jar art-museum-backend-1.0.0.jar --spring.profiles.active=prod > app.log 2>&1 &
```

### Docker部署

```dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/art-museum-backend-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# 构建镜像
docker build -t art-museum-backend .

# 运行容器
docker run -d -p 8080:8080 --name art-museum art-museum-backend
```

### 系统服务配置

创建 `/etc/systemd/system/art-museum.service`：

```ini
[Unit]
Description=Art Museum Backend Service
After=network.target

[Service]
Type=simple
User=app
WorkingDirectory=/app
ExecStart=/usr/bin/java -jar /app/art-museum-backend-1.0.0.jar --spring.profiles.active=prod
Restart=on-failure

[Install]
WantedBy=multi-user.target
```

```bash
# 启动服务
systemctl start art-museum
systemctl enable art-museum
```

---

## ❓ 常见问题

### Q1: 启动时报错 "Access denied for user"
**A**: 检查数据库配置，确保用户名密码正确，并且用户有足够的权限。

### Q2: 文件上传失败
**A**: 检查 `file.upload-path` 配置，确保目录存在且有写入权限。

### Q3: JWT Token过期
**A**: 调整 `jwt.expiration` 配置，单位为毫秒。

### Q4: 跨域问题
**A**: 已配置CORS，如需调整请修改 `CorsConfig.java`。

### Q5: 如何修改管理员密码
**A**: 
```sql
UPDATE sys_user SET password = '新密码的BCrypt加密值' WHERE username = 'admin';
```

### Q6: 如何清理临时文件
**A**: 系统会自动清理7天前的临时文件，也可以手动执行：
```sql
DELETE FROM sys_file WHERE is_temp = 1 AND create_time < DATE_SUB(NOW(), INTERVAL 7 DAY);
```

---

## 📄 许可证

本项目采用 MIT 许可证。详见 [LICENSE](../LICENSE) 文件。

---

## 👥 贡献者

感谢所有为本项目做出贡献的开发者！

---

## 📞 联系方式

- **项目地址**: <repository-url>
- **问题反馈**: <issues-url>
- **技术支持**: <email>

---

<div align="center">

**[⬆ 回到顶部](#美术馆联合展览系统---后端服务)**

Made with ❤️ by Development Team

</div>
