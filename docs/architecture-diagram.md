# SpringCloudT 架构图（Mermaid）

可在以下任一环境预览或导出为 **PNG / SVG**：

- GitHub / GitLab 仓库内直接渲染 Markdown
- [Mermaid Live Editor](https://mermaid.live)：粘贴对应代码块 → **Actions → PNG/SVG**

---

## 图 1：分层部署视图（推荐用于答辩 / 文档）

```mermaid
flowchart TB
  subgraph 接入层
    FE["mall-frontend<br/>Vue3 · Vite · dev :5173"]
  end

  subgraph 网关层
    GW["gate-service<br/>Spring Cloud Gateway<br/>:8080"]
  end

  subgraph 业务微服务
    direction LR
    U["user-service<br/>:8081"]
    P["product-service<br/>:8082"]
    C["cart-service<br/>:8083"]
    O["order-service<br/>:8084"]
    PY["pay-service<br/>:8085"]
  end

  subgraph 中间件
    direction TB
    N["Nacos<br/>注册 / 发现"]
    R[("Redis<br/>Sa-Token 会话")]
    M[("MySQL<br/>业务库拆分")]
  end

  FE -->|"HTTPS /api<br/>开发态代理→8080"| GW
  GW --> U & P & C & O & PY
  U & P & C & O & PY --> N
  GW & U & C & O -.->|"会话校验"| R
  U & P & C & O & PY --> M
```

---

## 图 2：网关路由与前端前缀对应关系

```mermaid
flowchart LR
  subgraph 浏览器请求前缀
    A["/api/**"]
  end

  subgraph gateway_service["gateway-service :8080"]
    GW["Gateway Routes"]
  end

  subgraph 下游服务
    U["user-service<br/>/api/user-info/**<br/>/api/user-address/**<br/>/api/email-code/**"]
    PR["product-service<br/>/api/product/**<br/>/api/upload/** …"]
    CA["cart-service<br/>/api/cart/**"]
    OR["order-service<br/>/api/order/**"]
    PA["pay-service<br/>/api/pay-record/**"]
  end

  A --> GW
  GW --> U
  GW --> PR
  GW --> CA
  GW --> OR
  GW --> PA
```

> 配置中以各模块 `application.yml` 与 `gate-service` 路由为准；若存在 `lb://item-service` 等路由，需对应服务注册到 Nacos。

---

## 图 3：登录态与购物车链路的简化时序

```mermaid
sequenceDiagram
  autonumber
  participant B as 浏览器
  participant G as 网关
  participant R as Redis
  participant US as user-service
  participant CS as cart-service

  B->>G: POST /api/user-info/login
  G->>US: 转发登录
  US->>R: 写入 Sa-Token 会话
  US-->>B: token + 用户信息

  B->>G: POST /api/cart + Bearer Token
  G->>R: 校验会话
  G->>CS: 转发购物车
  CS->>R: 按需读会话
  CS-->>B: 业务 Result
```

---

## 图 4：后端 Maven 模块依赖关系（示意）

```mermaid
flowchart TB
  subgraph 聚合工程 SpringCloudT
    ROOT["pom.xml<br/>BOM / 版本管理"]
    CM["common"]
    GW["gate-service"]
    US["user-service"]
    PS["product-service"]
    CS["cart-service"]
    OS["order-service"]
    PAY["pay-service"]
  end

  ROOT --> CM & GW & US & PS & CS & OS & PAY
  US --> CM
  PS --> CM
  CS --> CM
  OS --> CM
  PAY --> CM
  GW --> CM
```

> `mall-frontend` 为独立 npm 工程，不参与 Maven 聚合，运行时通过 HTTP 访问网关。
