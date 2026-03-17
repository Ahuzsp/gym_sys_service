# gym_sys_service

健身房管理系统后端服务，基于 Spring Boot + MyBatis，提供用户、员工、课程、排课、预约等管理能力。

## 技术栈

- Java 21
- Spring Boot 3.4.4
- MyBatis 3.0.3
- MySQL（JDBC 驱动）
- Redis（Spring Data Redis）
- JWT（`java-jwt`）
- BCrypt（`jbcrypt`）

## 运行环境

- JDK 21
- Maven 3.9+（或使用 `mvnw`）
- MySQL 8+
- Redis 6+

## 快速启动

1. 配置数据库与 Redis

修改 `src/main/resources/application.yml` 中的连接信息（建议使用环境变量或外部配置覆盖）。

2. 启动服务

```bash
./mvnw spring-boot:run
```

Windows：

```bash
mvnw.cmd spring-boot:run
```

服务默认启动在 Spring Boot 默认端口（`8080`），如需调整可在 `application.yml` 中配置。

## 构建与测试

构建：

```bash
./mvnw -DskipTests package
```

测试：

```bash
./mvnw test
```

## 功能模块概览

- 用户管理：`UserController`
- 员工管理：`StaffController`
- 课程管理：`CourseController`
- 排课管理：`ScheduleController`
- 预约管理：`BookingController`
- 菜单管理：`GymSysMenuController`

## 目录结构

```
.
├─ src/main/java/com/gym
│  ├─ common          # 通用返回与错误码
│  ├─ config          # Web 配置
│  ├─ controller      # REST 控制器
│  ├─ dto             # 传输对象
│  ├─ entity          # 实体
│  ├─ exception       # 全局异常
│  ├─ handler         # MyBatis 类型处理器
│  ├─ interceptors    # 登录拦截等
│  ├─ mapper          # MyBatis Mapper 接口
│  ├─ service         # 服务接口
│  ├─ service/impl    # 服务实现
│  ├─ utils           # 工具类（JWT、加密等）
│  └─ GymSysServiceApplication.java
├─ src/main/resources
│  ├─ application.yml
│  └─ com/gym/mapper  # MyBatis XML 映射
└─ pom.xml
```

## 说明

- 项目使用 MyBatis XML 进行 SQL 映射，位于 `src/main/resources/com/gym/mapper`。
- 返回结果封装在 `common` 包中（如 `CommonResult`、`ResultCode`）。
- 鉴权相关工具位于 `utils` 包中，可按需扩展。

```
