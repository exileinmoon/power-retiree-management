# 微服务架构图（Mermaid）

```mermaid
flowchart LR
  subgraph Client[前端]
    WEB[Vue3 + Element Plus + Pinia]
  end

  subgraph Gateway[网关层]
    GW[Spring Cloud Gateway :8080]
  end

  subgraph Registry[Nacos 2.3]
    NACOS[(Nacos 注册中心/配置中心 :8848)]
  end

  subgraph Services[业务微服务]
    SYS[system-service :9001]
    ARC[archive-service :9002]
    SAL[salary-service :9003]
    ACT[activity-service :9004]
    AI[ai-service :9005]
  end

  subgraph Middleware[中间件]
    MYSQL[(MySQL 8.0)]
    REDIS[(Redis 7.x)]
    MQ[(RabbitMQ 3.12)]
  end

  WEB -->|HTTP| GW
  GW -->|/system/**| SYS
  GW -->|/archive/**| ARC
  GW -->|/salary/**| SAL
  GW -->|/activity/**| ACT
  GW -->|/ai/**| AI

  SYS <--> NACOS
  ARC <--> NACOS
  SAL <--> NACOS
  ACT <--> NACOS
  AI <--> NACOS
  GW <--> NACOS

  SYS --> MYSQL
  ARC --> MYSQL
  SAL --> MYSQL
  ACT --> MYSQL
  AI --> MYSQL

  SYS --> REDIS
  SAL --> REDIS
  ACT --> REDIS
  AI --> REDIS

  SAL --> MQ
  MQ --> SAL
  ACT --> MQ
```

