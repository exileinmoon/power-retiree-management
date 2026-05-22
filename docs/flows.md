# 核心业务流程图（Mermaid）

## 1) 登录与鉴权

```mermaid
sequenceDiagram
  autonumber
  participant U as 用户/浏览器
  participant W as Web前端
  participant G as Gateway
  participant S as system-service

  U->>W: 输入账号/密码
  W->>G: POST /system/auth/login
  G->>S: /auth/login
  S-->>G: token(Bearer)
  G-->>W: 统一响应R
  W->>W: 保存token到localStorage
  W->>G: GET /system/auth/me (携带Authorization)
  G->>S: /auth/me
  S-->>G: perms权限集合
  G-->>W: perms
  W->>W: 路由守卫按perm放行/拦截
```

## 2) 档案管理（新增/修改/归档/导出）

```mermaid
flowchart TD
  A[开始] --> B[新增/编辑离退休职工档案]
  B --> C{是否归档}
  C -- 否 --> D[保存为在管状态]
  C -- 是 --> E[归档操作]
  E --> F[写入归档记录 ar_archive_record]
  F --> G[档案状态更新为已归档]
  D --> H[列表查询/分页]
  G --> H
  H --> I[导出CSV]
  I --> J[结束]
```

## 3) 待遇核算（特殊岗位 + RabbitMQ 异步）

```mermaid
sequenceDiagram
  autonumber
  participant U as 用户/浏览器
  participant W as Web前端
  participant G as Gateway
  participant SAL as salary-service
  participant ARC as archive-service
  participant MQ as RabbitMQ
  participant RDS as Redis

  U->>W: 发起核算(离退休职工ID+YYYYMM)
  W->>G: POST /salary/calcs/request
  G->>SAL: /calcs/request
  SAL->>SAL: 创建核算记录(status=处理中)
  SAL->>MQ: 发布核算消息(salary.calc)
  MQ-->>SAL: 投递消息
  SAL->>ARC: Feign /internal/retirees/{id}/salary-base
  ARC-->>SAL: 特殊岗位标记+履历认定工龄
  SAL->>RDS: 读取/刷新待遇规则缓存
  SAL->>SAL: 按工龄区间/生效日期/特殊岗位筛选规则并计算
  SAL->>SAL: 更新核算记录(status=已核算)
  SAL-->>G: 统一响应R(首次请求已返回record)
```

## 4) 活动组织（发布/报名/签到）

```mermaid
flowchart TD
  A[创建活动] --> B[草稿状态]
  B --> C[发布活动]
  C --> D[报名]
  D --> E{人数是否已满}
  E -- 否 --> F[写入报名记录]
  E -- 是 --> G[提示已满]
  F --> H[签到]
  H --> I[更新报名状态为签到]
```

## 5) AI政策咨询（知识库检索 + 留痕）

```mermaid
flowchart TD
  A[用户提问] --> B[ai-service检索政策知识库]
  B --> C{是否命中}
  C -- 否 --> D[返回无命中提示]
  C -- 是 --> E[返回政策标题+正文片段]
  D --> F[写入问答日志ai_qa_log]
  E --> F
  F --> G[结束]
```

