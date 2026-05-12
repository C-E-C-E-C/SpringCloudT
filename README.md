# SpringCloudT · 甜谧时分商城

基于 **Spring Boot 3 + Spring Cloud Alibaba** 的微服务商城示例工程，配套 **Vue 3** 商城前台（`mall-frontend`）、**Vue 3** 管理端（`mall-admin`）与 **uni-app** 小程序端（`mall-mp`）。适用于学习 / 演示：服务注册发现、API 网关、OpenFeign 服务调用、**Sa-Token + Redis** 分布式会话、**RabbitMQ** 异步解耦、MySQL 多库拆分、商品侧缓存与对象存储等。

---

## 技术栈

### 后端（Maven 多模块）

| 类别 | 技术 |
|------|------|
| 运行时 | **JDK 17** |
| 核心 | **Spring Boot 3.2.x**、**Spring Cloud 2023.0.x**、**Spring Cloud Alibaba 2023.0.x** |
| 网关 | **Spring Cloud Gateway**（`gate-service`） |
| 注册发现 | **Nacos Discovery**（各业务服务） |
| 配置中心 | **Nacos Config**（`product-service`，配合 `bootstrap.yml`） |
| 服务调用 | **OpenFeign**、**Spring Cloud LoadBalancer** |
| 认证与会话 | **Sa-Token**（网关 WebFlux + 业务 MVC），会话持久化 **Redis** |
| 持久化 | **MySQL**、**MyBatis-Plus** |
| 缓存 | **Spring Data Redis**、**Spring Cache**（商品等） |
| 消息 | **Spring AMQP**（**RabbitMQ**：如下单后异步通知购物车清空） |
| 限流（可选） | **Sentinel**（`cart-service` 已引入 starter，可对接 Dashboard） |
| 文档 | **Knife4j**（OpenAPI 3 / Jakarta） |
| 其他 | **阿里云 OSS**（商品上传）、**Spring Mail**（用户服务邮件）、**Spring Security Crypto**（密码哈希等） |

### 前端

| 项目 | 技术 |
|------|------|
| `mall-frontend` | Vue 3、Vite、Vue Router、Pinia、Axios、Element Plus |
| `mall-admin` | Vue 3、Vite、Pinia、Axios、Element Plus、ECharts |
| `mall-mp` | **uni-app**（Vue 3 + TypeScript，支持微信小程序等多端构建） |

---

## 核心能力概览

- **统一入口**：浏览器 / 小程序请求经网关 **`/api/**`** 路由到各微服务（与前台 `baseURL` 一致）。
- **登录态**：网关与业务服务共用 **同一 Redis** 连接信息（host / port / db / password），Header 使用 **`Authorization: Bearer {token}`**。
- **服务间调用**：`common` 模块提供 **Feign 客户端**；订单 / 购物车等服务含 **Token 透传**配置，保证链路上下文一致。
- **下单与购物车**：订单服务在合适时机向 **RabbitMQ** 发布消息，购物车服务异步消费（交换机 / 路由键 / 队列名见 `common` 中 `MallOrderMqNames`）。
- **商品服务**：支持 **Nacos 远程配置** 覆盖本地缓存与 Redis 等；可选 **OSS** 上传（密钥通过环境变量注入，勿写入仓库）。

更细的 Mermaid 架构图见：[`docs/architecture-diagram.md`](./docs/architecture-diagram.md)（可复制到 [mermaid.live](https://mermaid.live) 导出 PNG/SVG）。

### 总体拓扑（简图）

```mermaid
flowchart TB
  subgraph Client["客户端"]
    Browser["浏览器\nmall-frontend :5173"]
    Admin["管理端\nmall-admin :5174"]
    MP["uni-app 小程序\nmall-mp"]
  end

  subgraph GW["网关层"]
    Gateway["gate-service\n:8080"]
  end

  subgraph MS["微服务"]
    User["user-service\n:8081"]
    Product["product-service\n:8082"]
    Cart["cart-service\n:8083"]
    Order["order-service\n:8084"]
    Pay["pay-service\n:8085"]
  end

  subgraph Infra["基础设施"]
    Nacos["Nacos\n注册 / 发现"]
    Redis[("Redis\nSa-Token / 缓存")]
    MySQL[("MySQL\n多库拆分")]
    MQ[("RabbitMQ\n异步消息")]
  end

  Browser -->|"dev: /api → 代理 8080"| Gateway
  Admin -->|"dev: 分路径代理各端口或 8080"| Gateway
  MP -->|"VITE_API_BASE → 网关 /api"| Gateway
  Gateway --> Nacos
  User & Product & Cart & Order & Pay --> Nacos

  Gateway --> User & Product & Cart & Order & Pay

  User & Gateway & Cart & Order --> Redis
  User & Product & Cart & Order & Pay --> MySQL
  Cart & Order --> MQ
```

### 典型链路（登录后访问购物车）

```mermaid
sequenceDiagram
  participant FE as 前端 / 小程序
  participant GW as Gateway :8080
  participant Redis as Redis
  participant Cart as cart-service :8083

  FE->>GW: 请求 /api/cart + Authorization Bearer
  GW->>Redis: Sa-Token 校验会话
  GW->>Cart: 转发 /api/cart
  Cart->>Redis: 业务侧如需校验登录态
  Cart-->>FE: JSON 响应
```

---

## 模块与端口一览

| Maven / 目录 | Spring 应用名（示例） | HTTP 端口 | 说明 |
|----------------|----------------------|-----------|------|
| `gate-service` | gateway-service | **8080** | 统一入口，路由到各服务 |
| `user-service` | user-service | 8081 | 登录注册、用户信息、地址、邮件验证码等 |
| `product-service` | product-service | 8082 | 商品、分类、子图、上传（OSS）等 |
| `cart-service` | cart-service | 8083 | 购物车；RabbitMQ 消费者 |
| `order-service` | order-service | 8084 | 订单、订单项；RabbitMQ 生产者 |
| `pay-service` | pay-service | 8085 | 支付记录 |
| `common` | — | — | Feign、MQ 常量、DTO 等公共代码 |
| `mall-frontend` | — | **5173**（dev） | 商城前台；`/api` 代理到网关 |
| `mall-admin` | — | **5174**（dev） | 后台管理；开发代理按路径分发到各服务或网关 |
| `mall-mp` | — | 依平台 | 小程序 / H5；通过 `VITE_API_BASE` 指向网关 **`/api`** |

网关路由前缀均为 **`/api/...`**。网关中另预留 **`lb://item-service`** 路由（`/api/items/**` 等），需对应服务注册到 Nacos 后生效。

---

## 环境变量（建议）

各模块以 `application.yml` / `bootstrap.yml` 为准，生产环境建议全部改为注入，避免在仓库中写死内网 IP 与口令。

| 变量 | 含义 |
|------|------|
| `MYSQL_HOST` / `MYSQL_PORT` / `MYSQL_DB` / `MYSQL_USERNAME` / `MYSQL_PASSWORD` | MySQL |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` / `REDIS_USERNAME`（可选） / `REDIS_DATABASE`（可选） | Redis；**会话相关服务须使用同一 database** |
| `RABBITMQ_HOST` / `RABBITMQ_PORT` / `RABBITMQ_USERNAME` / `RABBITMQ_PASSWORD` | RabbitMQ（`cart-service`、`order-service`） |
| `OSS_ENDPOINT` / `OSS_ACCESS_KEY` / `OSS_SECRET` / `OSS_BUCKET` 等 | 阿里云 OSS（`product-service`） |
| `MAIL_HOST` / `MAIL_PORT` / `MAIL_USERNAME` / `MAIL_PASSWORD` 等 | 邮件（`user-service`） |

Nacos 地址当前在部分 `application.yml` 中为示例写法，上线请改为环境变量或配置中心统一管理。

---

## 本地运行

### 1. 基础设施

启动 **MySQL**（按各服务 `MYSQL_DB` 建库）、**Redis**、**Nacos**（常用 **8848**）、**RabbitMQ**（若需跑订单清购物车链路）。可选：**Sentinel Dashboard**（购物车已配置示例 transport 地址时需自行对齐）。

### 2. 后端

在项目根目录：

```bash
mvn clean install -DskipTests
```

在 IDE 中依次或并行启动：

- `GatewayServiceApplication`（`gate-service`）
- `UserServiceApplication`、`ProductServiceApplication`、`CartServiceApplication`、`OrderServiceApplication`、`PayServiceApplication`

至少保证：**网关 + 用户 + 商品 + 购物车**（及对应库）可用，前台主购物流程可完整调试；订单与 MQ 相关功能需启动 **order-service、RabbitMQ**。

### 3. 前台 `mall-frontend`

```bash
cd mall-frontend
npm install
npm run dev
```

浏览器访问 `http://localhost:5173`。开发环境下 Vite 将 **`/api`** 代理到 **`http://localhost:8080`**（网关），见 `mall-frontend/vite.config.ts`。

生产构建后，需由 Nginx 等将 **`/api`** 反代至网关，勿依赖开发代理上线。

### 4. 管理端 `mall-admin`

```bash
cd mall-admin
npm install
npm run dev
```

默认开发端口 **5174**，代理规则见 `mall-admin/vite.config.ts`。

### 5. 小程序 `mall-mp`

```bash
cd mall-mp
npm install
```

- 微信小程序开发：`npm run dev:mp-weixin`（需在 `mall-mp/.env.development` 中配置 **`VITE_API_BASE`** 指向可访问的网关地址，真机勿用 `localhost`）。
- 生产构建默认读 `.env.production`；敏感或本机 IP 可放在 **`.env.production.local`**（勿提交）。

---

## 仓库结构（简要）

```
SpringCloudT/
├── common/                 # 公共模块（Feign、MQ 名、DTO 等）
├── gate-service/           # Spring Cloud Gateway
├── user-service/
├── product-service/        # 含 Nacos Config、bootstrap、OSS、缓存等
├── cart-service/
├── order-service/
├── pay-service/
├── mall-frontend/          # Vue 商城前台
├── mall-admin/             # Vue 管理后台
├── mall-mp/                # uni-app 商城小程序
├── docs/                   # 架构图等文档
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
