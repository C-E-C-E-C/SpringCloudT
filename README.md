# SpringCloudT · 甜谧时分商城

基于 **Spring Boot 3 + Spring Cloud Alibaba** 的微服务示例工程，配套 **Vue 3 + Vite** 商城前台（`mall-frontend`）。用于学习 / 演示：服务注册发现、API 网关、分布式会话（Sa-Token + Redis）、MySQL 业务库拆分等。

---

## 技术栈

| 层级 | 技术 |
|------|------|
| 网关 | Spring Cloud Gateway、`gate-service` |
| 注册发现 | Nacos Discovery |
| 限流（可选） | Sentinel（购物车服务已引入 starter） |
| 认证 | Sa-Token，会话持久化 **Redis**（网关 / 用户 / 购物车 / 订单等服务需共用同一 Redis 逻辑库） |
| 持久化 | MySQL + MyBatis-Plus |
| 前台 | Vue 3、Vue Router、Pinia、Axios、Element Plus |
| 构建 | JDK 17、Maven、Node.js（前端） |

---

## 系统架构图

独立大图（多张 Mermaid，可复制到 [mermaid.live](https://mermaid.live) 导出 PNG/SVG）：[`docs/architecture-diagram.md`](./docs/architecture-diagram.md)。

### 总体拓扑

```mermaid
flowchart TB
  subgraph Client["客户端"]
    Browser["浏览器\nmall-frontend :5173"]
  end

  subgraph GW["网关层"]
    Gateway["gate-service\n:8080"]
  end

  subgraph MS["微服务（示例端口）"]
    User["user-service\n:8081"]
    Product["product-service\n:8082"]
    Cart["cart-service\n:8083"]
    Order["order-service\n:8084"]
    Pay["pay-service\n:8085"]
  end

  subgraph Infra["基础设施"]
    Nacos["Nacos\n注册中心"]
    Redis[("Redis\n会话 / 业务缓存")]
    MySQL[("MySQL\n多库拆分")]
  end

  Browser -->|"开发环境 /api → 代理到 8080"| Gateway
  Gateway --> Nacos
  User --> Nacos
  Product --> Nacos
  Cart --> Nacos
  Order --> Nacos
  Pay --> Nacos

  Gateway --> User
  Gateway --> Product
  Gateway --> Cart
  Gateway --> Order
  Gateway --> Pay

  User --> Redis
  Gateway --> Redis
  Cart --> Redis
  Order --> Redis

  User --> MySQL
  Product --> MySQL
  Cart --> MySQL
  Order --> MySQL
  Pay --> MySQL
```

### 典型请求链路（登录后访问购物车）

```mermaid
sequenceDiagram
  participant FE as mall-frontend
  participant GW as Gateway :8080
  participant Redis as Redis
  participant Cart as cart-service :8083

  FE->>GW: POST /api/cart + Authorization Bearer
  GW->>Redis: Sa-Token 校验会话
  GW->>Cart: 转发 /api/cart
  Cart->>Redis: 如需校验登录态
  Cart-->>FE: JSON Result
```

> 说明：网关与业务服务上的 Sa-Token 需使用 **同一套 Redis 连接信息**（host/port/db/password），否则会出现「用户服务已登录、网关判未登录」等问题。

---

## 模块与端口一览

| Maven 模块 | 应用名（示例） | HTTP 端口 | 说明 |
|------------|----------------|-----------|------|
| `gate-service` | gateway-service | **8080** | 统一入口，路由到各服务 |
| `user-service` | user-service | 8081 | 登录注册、用户信息 |
| `product-service` | product-service | 8082 | 商品、分类、上传等 |
| `cart-service` | cart-service | 8083 | 购物车 |
| `order-service` | order-service | 8084 | 订单 |
| `pay-service` | pay-service | 8085 | 支付记录 |
| `common` | — | — | 公共依赖（Feign、通用类等） |
| `mall-frontend` | — | **5173**（dev） | 商城前台，见下文 |

网关路由前缀均为 **`/api/...`**，与前端 `axios` 的 `baseURL: '/api'` 一致。

---

## 环境变量（建议）

各 Spring Boot 服务的运行配置或操作系统环境中建议配置（名称以各模块 `application.yml` 为准）：

| 变量 | 含义 |
|------|------|
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` / `MYSQL_USERNAME` / `MYSQL_PASSWORD` | MySQL 连接 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis |
| `REDIS_USERNAME` | 可选，Redis 6+ ACL |
| `REDIS_DATABASE` | 可选，默认 `0`，**多服务会话需一致** |

Nacos 地址当前在配置文件中为示例 IP，生产环境建议改为环境变量或配置中心统一管理。

---

## 本地运行

### 1. 基础设施

先启动 **MySQL**（按各服务 `MYSQL_DB` 建库）、**Redis**、**Nacos**（默认端口一般为 `8848`，与配置一致）。

### 2. 后端

在项目根目录：

```bash
mvn clean install -DskipTests
```

在 IDE 中分别启动（或使用 Spring Boot 插件）：

- `GatewayServiceApplication`（`gate-service`）
- `UserServiceApplication`、`ProductServiceApplication`、`CartServiceApplication`、`OrderServiceApplication`、`PayServiceApplication` 等

至少保证：**网关 + 用户 + 商品 + 购物车** 及对应数据库可用，前台核心链路才可完整调试。

### 3. 前台 `mall-frontend`

```bash
cd mall-frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。开发环境下 Vite 将 **`/api`** 代理到 **`http://localhost:8080`**（网关），见 `mall-frontend/vite.config.ts`。

生产构建：

```bash
cd mall-frontend
npm run build
```

静态资源需由 Nginx 等反代 **`/api`** 至网关，勿直接使用开发代理上线。

---

## 仓库结构（简要）

```
SpringCloudT/
├── common/                 # 公共模块
├── gate-service/           # 网关
├── user-service/
├── product-service/
├── cart-service/
├── order-service/
├── pay-service/
├── mall-frontend/          # Vue 商城前台
├── pom.xml
└── README.md
```

---

## 测试（示例）

部分模块含 JUnit 示例，例如：

```bash
mvn -pl common,user-service test
```

---

## 许可证与声明

本项目用于学习与面试作品展示；若用于生产环境，请另行补齐安全、监控、备份与合规要求。
