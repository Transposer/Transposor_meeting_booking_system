# 会议预约管理系统

基于 Spring Boot + Vue 3 的会议室预约管理平台，支持用户预约、管理员审核、会议室管理等功能。

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7 + MyBatis Plus 3.5 |
| 安全认证 | Spring Security + JWT |
| 数据库 | MySQL 5.6+ |
| 前端框架 | Vue 3 (Composition API) |
| UI 组件库 | Element Plus 2.3 |
| 状态管理 | Pinia 2 |
| 构建工具 | Vite 4 |
| 开发环境 | Java 17 / Node.js 22 |

## 项目结构

```
├── src/                              # 后端源码
│   └── main/java/com/meeting/
│       ├── controller/               # API 控制器
│       ├── service/                  # 业务逻辑层
│       ├── mapper/                   # MyBatis Mapper
│       ├── entity/                   # 数据实体
│       ├── dto/                      # 数据传输对象
│       ├── config/                   # Spring 配置
│       ├── common/                   # 通用类 (Result)
│       └── util/                     # 工具类 (JWT)
├── frontend-user/                    # 用户端 (端口 3200)
│   └── src/
│       ├── views/                    # 页面组件
│       ├── layouts/                  # 布局组件
│       ├── components/               # 通用组件
│       ├── router/                   # 路由
│       ├── stores/                   # Pinia 状态
│       ├── utils/                    # 工具函数
│       └── styles/                   # 设计系统
├── frontend-admin/                   # 管理后台 (端口 3201)
│   └── src/（结构同用户端）
├── database/init.sql                 # 数据库初始化脚本
└── pom.xml                           # Maven 配置
```

## 快速开始

### 环境要求

- Java 11+
- Node.js 16+
- MySQL 5.6+
- Maven 3.6+

### 1. 数据库初始化

```sql
CREATE DATABASE meeting_management;
USE meeting_management;
SOURCE database/init.sql;
```

### 2. 配置

编辑 `src/main/resources/application.yml`，修改数据库连接信息，或通过环境变量覆盖：

| 环境变量 | 默认值 | 说明 |
|----------|--------|------|
| `DB_URL` | `jdbc:mysql://localhost:3306/meeting_management` | 数据库地址 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `123456` | 数据库密码 |
| `JWT_SECRET` | (内置默认值) | JWT 签名密钥 |
| `FILE_UPLOAD_PATH` | `./uploads/images/meeting-rooms` | 文件上传路径 |

### 3. 启动后端

```bash
mvn spring-boot:run
# 后端运行在 http://localhost:8080
```

### 4. 启动前端

```bash
# 用户端 (端口 3200)
cd frontend-user
npm install
npm run dev

# 管理后台 (端口 3201)
cd frontend-admin
npm install
npm run dev
```

## 功能

### 用户端
- 用户注册 / 登录
- 浏览会议室列表，按名称搜索
- 创建会议预约（选会议室、时间、参会人数）
- 查看我的预约记录，取消待审核预约
- 个人资料修改、密码修改

### 管理后台
- 仪表盘：统计卡片 + 最近预约 + 会议室使用统计
- 会议室管理：增删改查、图片上传、启用/禁用
- 预约管理：列表查看、多条件筛选、审核通过/拒绝
- 用户管理：查看用户列表、启用/禁用账号

## 默认账号

| 角色 | 用户名 | 密码 |
|------|--------|------|
| 管理员 | `admin` | `123456` |
| 普通用户 | `user` | `123456` |

首次启动时系统会自动创建管理员账号。

## API 概览

### 用户模块 `/api/user`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/login` | 用户登录 |
| POST | `/register` | 用户注册 |
| GET | `/current` | 获取当前用户信息 |
| GET | `/list` | 获取用户列表 |
| PUT | `/update-info` | 更新个人资料 |
| PUT | `/change-password` | 修改密码 |
| PUT | `/update-status` | 启用/禁用用户 |

### 会议室模块 `/api/room`
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/list` | 获取可用会议室 |
| GET | `/all` | 获取全部会议室 |
| GET | `/{id}` | 获取会议室详情 |
| POST | `/create` | 创建会议室 |
| PUT | `/update` | 更新会议室 |
| DELETE | `/{id}` | 删除会议室 |
| POST | `/upload-image` | 上传会议室图片 |

### 预约模块 `/api/reservation`
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/create` | 创建预约 |
| GET | `/my` | 我的预约列表 |
| GET | `/all` | 全部预约列表 |
| POST | `/audit` | 审核预约 |
| POST | `/cancel` | 取消预约 |

## 数据库表

| 表名 | 说明 |
|------|------|
| `sys_user` | 用户表（用户名、密码、邮箱、手机、角色） |
| `meeting_room` | 会议室表（名称、位置、容量、设备、图片） |
| `meeting_reservation` | 预约表（会议室、用户、时间、状态、备注） |

预约状态码：0-待审核 / 1-已通过 / 2-已拒绝 / 3-已取消

## Docker 部署

无需本地安装 Java/Node/MySQL，一条命令拉起全部服务（MySQL + 后端 + 两个前端）。

### 前置条件

- 安装 [Docker Desktop](https://www.docker.com/products/docker-desktop/) 并启动

### 一键启动 (Windows)

```bat
docker-start.bat    # 构建并启动
docker-stop.bat     # 停止 (数据卷保留)
```

或手动执行：

```bash
# 构建并后台启动 (首次构建需下载镜像和依赖, 约 5-10 分钟)
docker compose up -d --build

# 查看日志
docker compose logs -f

# 停止
docker compose down
```

### 服务与端口

| 服务 | 容器端口 | 宿主机端口 | 说明 |
|------|----------|-----------|------|
| mysql | 3306 | 3307 | 避免与本机 MySQL(3306) 冲突；首次启动自动执行 `database/init.sql` |
| backend | 8080 | 8080 | Spring Boot 后端 |
| frontend-user | 80 | 3200 | 用户端 (Nginx) |
| frontend-admin | 80 | 3201 | 管理后台 (Nginx) |

> 前端使用 3200/3201 而非 3000/3001，是因为 Windows Hyper-V 动态端口排除范围 (2902-3101) 会占用后者。

### 数据持久化

- MySQL 数据保存在 `mysql-data` 卷，图片上传保存在 `uploads-data` 卷；`docker compose down` 不会丢失数据
- 如需彻底删除： `docker compose down -v`

### 配置覆盖 (环境变量)

| 变量 | 默认值 | 说明 |
|------|--------|------|
| `MYSQL_ROOT_PASSWORD` | `123456` | 数据库密码 (后端自动同步) |
| `JWT_SECRET` | 内置默认值 | JWT 签名密钥，生产环境务必覆盖 |

示例：

```bash
MYSQL_ROOT_PASSWORD=你的密码 docker compose up -d --build
```

## 部署

```bash
# 后端打包
mvn clean package -DskipTests
java -jar target/meeting-management-1.0.0.jar

# 前端构建
cd frontend-user && npm run build   # 输出到 dist/
cd frontend-admin && npm run build  # 输出到 dist/
```

生产环境建议通过环境变量设置数据库密码和 JWT 密钥。
