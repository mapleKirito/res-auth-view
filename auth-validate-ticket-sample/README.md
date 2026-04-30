# 制票验票认证服务说明文档

## 1. 项目概述

本项目是一个基于Spring Boot开发的制票验票认证服务，主要用于生成和验证访问票据，结合nginx预览镜像实现资源的安全预览。项目包含以下核心组件：
- 制票验票服务：基于Spring Boot开发，提供制票和验票接口
- Nginx预览镜像：整合了第三方kkfileview预览功能和资源请求的认证验票流程
- 辅助工具：用于生成一次性预览链接的测试工具

## 2. 目录结构

```
auth-validate-ticket-sample/
├── .devops/                #  DevOps相关配置
│   ├── dev/               # 开发环境配置
│   ├── Dockerfile         # 构建镜像的Dockerfile
│   └── pipeline-params.yaml # 流水线参数配置
├── .mvn/                  # Maven包装器配置
├── docker-local/          # 本地启动认证服务镜像的docker-compose配置
│   └── docker-compose.yml # Docker Compose配置文件
├── nginx-preview/         # Nginx预览镜像打包配置
│   ├── deploy/            # 部署相关文件
│   │   └── nginx/         # Nginx配置
│   ├── Dockerfile         # Nginx镜像构建文件
│   └── docker-entrypoint.sh # 容器启动脚本
├── resource_link_converter/ # 生成一次性预览链接的辅助工具
│   ├── config.json        # 配置文件
│   ├── convert_resources.py # 资源转换脚本
│   ├── data.xlsx          # 测试数据
│   ├── debug_converter.py # 调试脚本
│   ├── generate_test_data.py # 测试数据生成脚本
│   └── preview_generator_gui.py # GUI预览生成工具
├── rsc/                   # 资源文件
│   └── fonts/             # 字体文件
├── sql/                   # SQL脚本
│   └── init.sql           # 初始化SQL
├── src/                   # 源代码
│   └── main/              # 主代码
│       ├── java/          # Java代码
│       │   └── com/myzhouye/avt/ # 包路径
│       │       ├── config/ # 配置类
│       │       ├── controller/ # 控制器
│       │       ├── entity/ # 实体类
│       │       ├── event/ # 事件类
│       │       ├── listener/ # 事件监听器
│       │       ├── mapper/ # 数据访问层
│       │       ├── schedule/ # 定时任务
│       │       ├── service/ # 服务层
│       │       └── RunApplication.java # 应用启动类
│       └── resources/      # 资源文件
│           └── application.yml # 应用配置文件
├── 压测反馈/               # 压测结果
├── .gitattributes         # Git属性配置
├── .gitignore             # Git忽略配置
├── mvnw                   # Maven包装器脚本（Linux）
├── mvnw.cmd               # Maven包装器脚本（Windows）
└── pom.xml                # Maven项目配置文件
```

## 3. 制票验票服务

### 3.1 核心功能

制票验票服务基于Spring Boot开发，核心提供了以下功能：
- **制票接口**：生成唯一的访问票据
- **验票接口**：验证票据的有效性

### 3.2 技术实现

#### 3.2.1 依赖项

项目使用以下主要依赖：
- Spring Boot 3.5.13
- Spring Web
- Spring Data Redis
- MyBatis
- MySQL Connector
- Lombok
- SpringDoc OpenAPI
- Spring Boot Actuator

#### 3.2.2 制票流程

制票流程由`TicketService`类实现，具体步骤如下：
1. 生成UUID作为票据的基础部分
2. 生成6位随机数
3. 将UUID和随机数拼接成最终票据，结构为：随机数前2位+UUID+随机数后4位
4. 将UUID作为Redis键，存储生成的6位随机数，设置5分钟过期时间
5. 发布`TicketGenerateEvent`事件，记录制票日志

#### 3.2.3 验票流程

验票流程由`TicketService`类实现，具体步骤如下：
1. 验证票据长度是否为38位
2. 从票据中提取UUID和随机数
3. 使用Lua脚本从Redis中原子性地获取并删除票据信息
4. 验证提取的随机数与Redis中存储的是否一致
5. 发布`TicketConsumeEvent`事件，记录验票结果

#### 3.2.4 API接口

| 接口路径 | 方法 | 功能描述 | 请求参数 | 响应 |
|---------|------|---------|---------|------|
| `/api/ticket/generate` | GET | 生成票据 | 无 | 200 OK，返回票据字符串 |
| `/api/ticket/consumeTicket` | GET | 验证票据 | ticket: 票据字符串 | 200 OK（验证成功）或 403 Forbidden（验证失败） |

### 3.3 配置信息

制票验票服务的配置主要在`application.yml`文件中定义，包括：
- 数据源配置（MySQL）
- Redis配置
- 服务器配置（端口、线程数等）
- MyBatis配置
- Actuator监控配置
- 日志配置

### 3.4 性能优化

项目采用了以下性能优化措施：
- 使用虚拟线程（Spring Boot 3.5+特性）
- 增加Redis连接池大小（最大500）
- 增加Tomcat线程数（最大800）
- 优化日志级别，减少日志输出
- 使用Lua脚本保证Redis操作的原子性

## 4. Nginx预览镜像

### 4.1 功能说明

Nginx预览镜像整合了第三方kkfileview预览功能和资源请求的认证验票流程，主要功能包括：
- 代理kkfileview预览服务
- 对资源预览请求进行鉴权验证
- 处理静态资源请求

### 4.2 技术实现

#### 4.2.1 镜像构建

Nginx镜像构建过程：
1. 使用`nginx:stable`作为基础镜像
2. 安装编译依赖
3. 下载并编译nginx源码
4. 克隆并编译ngx_devel_kit和set-misc-nginx-module模块
5. 将编译好的模块复制到最终镜像
6. 加载模块并配置模板

#### 4.2.2 配置规则

Nginx配置规则主要包括：
- 代理kkfileview预览服务的请求
- 处理静态资源请求
- 对外预览接口（带鉴权）
- 鉴权验证接口

### 4.3 鉴权流程

当用户请求预览资源时，Nginx的鉴权流程如下：
1. 解析请求中的base64编码的URL和票据
2. 调用`/auth-validate-ticket`接口验证票据
3. 验证通过后，构建完整的资源URL并代理到kkfileview服务
4. 验证失败则返回403错误

## 5. 辅助工具

### 5.1 资源链接转换工具

`resource_link_converter`目录下的工具用于生成一次性预览链接，主要包括：
- `convert_resources.py`：资源转换脚本
- `preview_generator_gui.py`：GUI预览生成工具
- `generate_test_data.py`：测试数据生成脚本
- `debug_converter.py`：调试脚本

这些工具可以帮助测试环境生成包含票据的一次性预览链接，方便进行功能测试。

## 6. 部署说明

### 6.1 制票验票服务部署

#### 6.1.1 使用Docker Compose本地部署

使用`docker-local`目录下的`docker-compose.yml`文件可以在本地启动认证服务：

1. 确保Docker环境已安装
2. 进入`docker-local`目录
3. 运行`docker-compose up -d`启动服务
4. 服务将在`http://localhost:8080`上运行

#### 6.1.2 环境变量配置

制票验票服务需要以下环境变量（在`docker-local/docker-compose.yml`中配置）：

| 环境变量 | 说明 | 示例值 |
|---------|------|--------|
| `DB_HOST` | 数据库主机地址 | 192.168.1.100 |
| `DB_PORT` | 数据库端口 | 3306 |
| `DB_NAME` | 数据库名称 | ticket_db |
| `DB_USERNAME` | 数据库用户名 | db_user |
| `DB_PASSWORD` | 数据库密码 | db_password_123 |
| `REDIS_HOST` | Redis主机地址 | 192.168.1.101 |
| `REDIS_PORT` | Redis端口 | 6379 |
| `REDIS_DATABASE` | Redis数据库编号 | 12 |
| `REDIS_PASSWORD` | Redis密码 | redis_password_123 |
| `SERVER_PORT` | 服务端口 | 8080 |

#### 6.1.3 资源限制

Docker Compose配置中已设置资源限制，与K8s配置一致：
- CPU限制：2个核心
- 内存限制：2GB
- CPU保留：0.5个核心
- 内存保留：1GB

#### 6.1.4 健康检查

服务配置了健康检查机制：
- 检查端点：`/actuator/health/liveness`
- 检查间隔：15秒
- 超时时间：3秒
- 重试次数：3次
- 启动等待时间：90秒

### 6.2 Nginx预览镜像部署

#### 6.2.1 使用Docker Compose本地部署

使用`nginx-preview`目录下的`docker-compose.yml`文件可以部署Nginx预览服务：

1. 确保Docker环境已安装
2. 进入`nginx-preview`目录
3. 根据实际环境修改`docker-compose.yml`中的环境变量
4. 运行`docker-compose up -d`启动服务
5. 服务将在`http://localhost:80`上运行

#### 6.2.2 环境变量配置

Nginx预览镜像需要以下环境变量（在`nginx-preview/docker-compose.yml`中配置）：

| 环境变量 | 说明 | 示例值 | 必填 |
|---------|------|--------|------|
| `KK_ADDR` | kkFileView服务地址 | 192.168.1.102:8012 | 是 |
| `TICKET_API_HOST` | 票据验证API地址 | avt.example.com/api/ticket | 是 |
| `FILE_DOMAIN` | 文件存储域名 | https://cdn.example.com/files/ | 是 |

**环境变量详细说明：**

- **KK_ADDR**：kkFileView文件预览服务的地址
  - 格式：`host:port`
  - 示例：`192.168.1.102:8012` 或 `kkfileview.example.com:8012`
  - 用途：指定用于文件预览的kkFileView服务地址

- **TICKET_API_HOST**：票据验证API的完整路径
  - 格式：完整的API路径，必须包含`/api/ticket`
  - 示例：
    - 使用本地服务：`localhost:8080/api/ticket`
    - 使用远程服务：`avt.example.com/api/ticket`
  - 用途：用于鉴权的票据验证API地址

- **FILE_DOMAIN**：文件存储的完整域名路径
  - 格式：完整的URL路径，必须以`/`结尾
  - 示例：`https://cdn.example.com/files/`
  - 用途：用于拼接文件的完整URL

#### 6.2.3 端口配置

- 容器端口：80
- 主机端口：80
- 如需修改主机端口，可在`docker-compose.yml`中调整`ports`配置

#### 6.2.4 日志配置

Nginx镜像使用json-file驱动，限制日志文件大小和数量：
- 单个日志文件最大：10MB
- 日志文件数量：3个

### 6.3 完整部署流程

如需单独部署资源预览鉴权功能，需要同时部署制票验票服务和Nginx预览镜像：

#### 6.3.1 部署步骤

1. **部署制票验票服务**
   ```bash
   cd docker-local
   # 修改docker-compose.yml中的环境变量（数据库、Redis等）
   docker-compose up -d
   # 查看服务状态
   docker-compose ps
   # 查看日志
   docker-compose logs -f
   ```

2. **部署Nginx预览镜像**
   ```bash
   cd nginx-preview
   # 修改docker-compose.yml中的环境变量（KK_ADDR、TICKET_API_HOST、FILE_DOMAIN）
   docker-compose up -d
   # 查看服务状态
   docker-compose ps
   # 查看日志
   docker-compose logs -f
   ```

3. **验证部署**
   - 访问制票验票服务健康检查：`http://localhost:8080/actuator/health`
   - 访问Nginx预览服务：`http://localhost:80`

#### 6.3.2 环境变量关联

Nginx预览镜像的`TICKET_API_HOST`需要指向制票验票服务的地址：
- 如果两个服务在同一台机器上，使用：`localhost:8080/api/ticket`
- 如果在不同机器上，使用制票验票服务的实际IP或域名

#### 6.3.3 停止服务

```bash
# 停止制票验票服务
cd docker-local
docker-compose down

# 停止Nginx预览服务
cd nginx-preview
docker-compose down
```

### 6.4 常见问题

#### 6.4.1 制票验票服务无法启动

- 检查数据库和Redis连接是否正常
- 确认环境变量配置正确
- 查看容器日志：`docker-compose logs`

#### 6.4.2 Nginx预览鉴权失败

- 确认`TICKET_API_HOST`配置正确，且制票验票服务正常运行
- 检查票据是否已过期（默认5分钟）
- 查看Nginx日志：`docker-compose logs`

#### 6.4.3 文件预览失败

- 确认`KK_ADDR`配置正确，且kkFileView服务可访问
- 确认`FILE_DOMAIN`配置正确，文件URL可访问
- 检查Nginx日志和kkFileView日志

## 7. 监控与维护

### 7.1 健康检查

制票验票服务提供了以下健康检查端点：
- `/actuator/health/liveness`：存活检查
- `/actuator/health/readiness`：就绪检查
- `/actuator/health`：综合健康状态

Docker Compose配置中已集成了健康检查，与K8s探针配置一致。

### 7.2 日志管理

- 制票验票服务：使用Spring Boot默认日志系统，日志级别可在`application.yml`中配置
- Nginx镜像：使用json-file驱动，限制日志文件大小和数量

## 8. 安全考虑

1. **票据安全**：票据使用UUID和随机数生成，具有足够的随机性
2. **过期时间**：票据默认5分钟过期，减少被滥用的风险
3. **原子操作**：使用Lua脚本保证Redis操作的原子性，防止票据被重复使用
4. **IP记录**：验票时记录客户端IP，便于审计和追踪
5. **Nginx鉴权**：通过Nginx的auth_request模块进行鉴权，确保只有持有有效票据的请求才能访问资源

## 9. 总结

本项目实现了一个完整的制票验票认证服务，结合Nginx预览镜像，为资源预览提供了安全的访问控制机制。主要特点包括：
- 基于Spring Boot和Redis的高效制票验票实现
- 结合Nginx的鉴权流程，实现资源的安全预览
- 提供了辅助工具，方便测试和使用
- 性能优化和监控机制，确保服务的稳定运行

该服务可以应用于需要临时访问权限控制的场景，如文档预览、资源分享等。
