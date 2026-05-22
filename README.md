# 电力公司离退休职工管理系统

> 本科毕业设计项目 · 2026

## 项目简介

面向国网电力公司离退休工作部的业务管理系统，实现离退休职工**档案管理 → 特殊岗位认定 → 多规则待遇核算 → 活动组织报名 → AI政策咨询**的全生命周期数字化管理。

系统采用 **前后端分离 + 微服务架构**，管理端与退休职工用户端双端独立，引入大模型（DeepSeek）实现 **RAG 模式政策智能问答**。

---

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端框架 | Spring Boot 2.7.12, Spring Cloud Alibaba 2021.0.4 |
| 微服务组件 | Nacos（注册发现/配置中心）, Spring Cloud Gateway, OpenFeign |
| 持久层 | MyBatis-Plus 3.5, MySQL 8.0 |
| 安全 | Spring Security + JWT 无状态认证, BCrypt 密码加密 |
| 消息队列 | RabbitMQ 3.12（待遇核算异步消费） |
| 缓存 | Redis 7.x（政策检索缓存 / LLM运行时配置持久化） |
| AI 大模型 | DeepSeek API（OpenAI 兼容接口，模型 deepseek-chat） |
| 前端 | Vue 3 (Composition API), Element Plus, Pinia, Axios, Vite |
| 构建 | Maven 多模块, Spring Boot Maven Plugin |

---

## 架构设计

```
┌────────────────────────────────────────────────────────────┐
│                      前端层                                  │
│  管理端 (/)         退休职工端 (/u)                          │
│  Vue 3 + Element Plus    Vue 3 + Element Plus               │
│  Vite Dev Server :5173                                      │
└────────────────────────┬───────────────────────────────────┘
                         │ /api/ → Vite Proxy → :8080
┌────────────────────────▼───────────────────────────────────┐
│                   Spring Cloud Gateway :8080                 │
│        JWT 统一鉴权 · 路由转发 · CORS · 请求日志              │
└───────┬──────────┬──────────┬──────────┬──────────┬────────┘
        │          │          │          │          │
   :9001│     :9002│     :9003│     :9004│     :9005│
┌───────▼──┐ ┌────▼────┐ ┌───▼────┐ ┌───▼────┐ ┌───▼──────┐
│ system   │ │archive  │ │salary  │ │activity│ │ai        │
│ 系统管理  │ │档案管理  │ │待遇核算 │ │活动管理 │ │智能服务   │
│ 用户/角色 │ │职工/家属 │ │规则/核算│ │报名/签到│ │政策问答   │
└──────────┘ └─────────┘ └────┬────┘ └────────┘ └────┬─────┘
                              │                       │
                     RabbitMQ │              DeepSeek │
                     异步核算  │               API    │
                    ┌─────────▼──┐                    │
                    │ SalaryCalc │                    │
                    │  Consumer  │                    │
                    └────────────┘                    │
                         Redis ←─────────────────────┘
                    缓存 / 运行时配置
```

### 微服务职责

| 服务 | 端口 | 核心职责 |
|------|------|---------|
| **gateway** | 8080 | 统一入口、JWT 鉴权、路由转发、CORS |
| **system-service** | 9001 | 用户/角色/菜单管理、登录认证、操作日志 |
| **archive-service** | 9002 | 退休职工档案、履历认定、家属信息、归档记录 |
| **salary-service** | 9003 | 多规则待遇核算引擎、核算记录、规则配置 |
| **activity-service** | 9004 | 活动发布管理、报名/签到/取消 |
| **ai-service** | 9005 | 政策知识库、RAG智能问答、智能助手 |

---

## 核心功能

### 1. 档案管理（archive-service）

- 25 位退休职工完整档案（基本信息 / 履历 / 家属关系）
- **特殊岗位认定链**：履历 → 标注 `is_special_post` → 认定依据 → 关联待遇核算系数
- 家属信息管理（配偶/子女，关联医保和抚恤金）
- 归档/取消归档/更新操作记录

### 2. 待遇核算（salary-service）

- **11 条核算规则**，分三类：
  - 基础养老金：按工龄 3 档（<30年 / 30-34年 / 35年+）
  - 特殊岗位补贴：带电作业 ×1.5 / 高温 ×1.4 / 高空 ×1.3
  - 各类津贴：高龄 / 工龄 / 山区 / 独生子女 / 劳模
- 每条规则 `baseAmount × coefficient = subTotal` 叠加汇总
- 核算结果 `calc_detail` 存完整 JSON，前端结构化展示每笔构成
- **RabbitMQ 异步消费**：生产端创建记录 → 消费端计算落库 → 状态回写

### 3. 活动管理（activity-service）

- 10 个活动（茶话会 / 健康讲座 / 书画展 / 体检 / 运动会 / 郊游等）
- 报名签到生命周期：已报名(0) → 已签到(1) → 已取消(2)
- 人数上限校验，取消报名后支持重新报名（状态恢复）
- 退休职工端独立报名入口，与后台管理端分离

### 4. AI 智能服务（ai-service）

#### 子系统 A：政策知识库 + RAG 问答
```
用户提问 → Redis 缓存检索 → MySQL LIKE 匹配政策 → 拼接上下文 → DeepSeek 生成回答
         ← 三次降级：LLM 失败 → 政策原文摘要 → 硬编码提示
```
- 8 篇政策文档覆盖医疗、养老金、特殊工种、活动经费等
- 问答日志可追溯（命中政策、置信度）
- 检索结果 Redis 缓存 10 分钟

#### 子系统 B：智能助手
- 关键词意图识别（档案查询 / 政策查询 / 通用问答）
- 档案查询：按姓名/职工编号/身份证号检索，身份证号自动脱敏
- 运行时配置热更新（API Key / Model 多级优先级）

### 5. 双端界面

#### 管理端
- 仪表盘（统计卡片 + ECharts 图表）
- 档案/家属/待遇/活动/政策/系统管理
- RBAC 权限控制（ADMIN / HR / RETIREE）

#### 退休职工端（/u）
- 首页（个人信息 + 快捷入口 + 最新政策/活动）
- 我的档案 / 我的待遇（结构化明细）/ 活动报名 / 政策咨询
- 数据隔离：只能查看自己的档案和待遇

---

## 安全设计

| 层次 | 机制 |
|------|------|
| 接入层 | 网关 JWT 全局过滤器，白名单放行登录接口 |
| 接口层 | `@PreAuthorize("hasAuthority('sys:user:query')")` 方法级权限 |
| 数据层 | 退休职工端查询强制过滤 `retireeId`（通过请求上下文自动注入） |
| 传输层 | JWT 无状态 Token，2 小时过期 |
| 存储层 | BCrypt 加盐哈希存储密码，不可逆 |
| 异常处理 | 全局异常拦截，不暴露堆栈细节 |
| 输入校验 | `@NotBlank` + `@Validated` 参数校验 |

---

## 数据设计

| 表 | 数据量 | 说明 |
|----|--------|------|
| ar_retiree | 25 | 覆盖不同退休类型/岗位/工龄/特殊岗位 |
| ar_retiree_family | 50 | 每名职工 2 条家属记录 |
| ar_retiree_resume | ~60 | 每名职工 2-3 条履历（含特殊岗位认定） |
| ar_archive_record | 6 | 归档/取消归档/更新操作记录 |
| sa_salary_rule | 11 | 基础养老金 + 特殊岗位补贴 + 津贴 |
| sa_salary_calc_record | 92 | 25人×当月 + 历史季度数据 + 异常记录 |
| ac_activity | 10 | 各种类型活动 |
| ac_activity_signup | 43 | 报名/签到/取消完整覆盖 |
| ai_policy_doc | 8 | 国家和电力行业离退休政策 |
| ai_qa_log | 20 | 管理员+退休职工的问答历史 |
| sys_login_log | 16 | 各用户多时段登录（含失败记录） |
| sys_operation_log | 8 | 管理员和HR操作日志 |

---

## AI 层详解

### RAG 检索增强生成

```
检索(Retrieval) → 增强(Augmentation) → 生成(Generation)
     ↓                    ↓                    ↓
MySQL LIKE        buildContext()        DeepSeek API
关键词匹配         截断拼接政策原文         temperature=0.2
Top 3            系统提示词注入           引用政策来源
```

### 系统提示词（System Prompt）

模型被限定为「电力公司离退休职工管理系统」的智能助手，包含：
- **系统背景**：档案/待遇/活动/政策四大业务域
- **领域知识**：特殊岗位类型、养老金构成、补贴标准、家属关联
- **回答要求**：紧扣场景、引述政策原文+编号、分步计算、简洁清晰、诚实说明

### 降级策略

1. LLM 正常回答 → 返回带政策引用的回答
2. LLM 调用失败 → 回退到政策原文摘要
3. 摘要也失败 → 硬编码友好提示，置信度 0.0

### LLM 配置多级优先级

```
application.yml 属性 → DEEPSEEK_API_KEY 环境变量 → AI_LLM_API_KEY
→ ARK_API_KEY → 内存运行时设置 → Redis 持久化
```

---

## 快速启动

### 环境要求

- JDK 11+
- Maven 3.8+
- MySQL 8.0
- Redis 7.x
- RabbitMQ 3.12
- Nacos 2.2.x
- Node.js 18+

### 1. 初始化数据库

```bash
mysql -uroot -p < db/power_retiree_mgmt.sql
mysql -uroot -p --default-character-set=utf8mb4 < db/init_data.sql
```

### 2. 启动 Nacos

```bash
# 单机模式启动（Windows）
startup.cmd -m standalone
```

### 3. 构建并启动微服务

```bash
# 安装公共模块
mvn clean install -pl power-common

# 构建全部服务
mvn clean package -DskipTests

# 按顺序启动（每个在独立终端）
java -jar gateway/target/gateway-1.0.0.jar
java -jar system-service/target/system-service-1.0.0.jar
java -jar archive-service/target/archive-service-1.0.0.jar
java -jar salary-service/target/salary-service-1.0.0.jar
java -jar activity-service/target/activity-service-1.0.0.jar
java -jar ai-service/target/ai-service-1.0.0.jar
```

### 4. 启动前端

```bash
cd web
npm install
npm run dev
```

### 5. 访问系统

| 端点 | 地址 |
|------|------|
| 管理端 | http://localhost:5173 |
| 退休职工端 | http://localhost:5173/u/home |
| 网关 | http://localhost:8080 |
| Nacos 控制台 | http://localhost:8848/nacos (nacos/nacos) |

### 测试账号

| 账号 | 密码 | 角色 |
|------|------|------|
| admin | 123456 | 超级管理员 |
| hr01 | 123456 | 人事管理员 |
| retiree01 | 123456 | 退休职工（张建国） |
| retiree02 | 123456 | 退休职工（李秀兰） |
| ... | ... | retiree03 ~ retiree25 |

---

## 项目目录

```
a:\biyesheji
├── gateway/                     # Spring Cloud Gateway 网关
├── system-service/              # 系统管理服务（认证/用户/角色/菜单/日志）
├── archive-service/             # 档案管理服务（职工/家属/履历/归档）
├── salary-service/              # 待遇核算服务（规则/核算/MQ消费）
├── activity-service/            # 活动管理服务（活动/报名/签到）
├── ai-service/                  # AI 智能服务（政策知识库/RAG问答/智能助手）
├── power-common/                # 公共模块（实体/工具/异常/JWT）
├── web/                         # Vue 3 前端
│   ├── src/api/                 #   API 接口封装
│   ├── src/stores/              #   Pinia 状态管理（auth/权限）
│   ├── src/router/              #   路由配置（管理端+用户端）
│   ├── src/views/admin/         #   管理端页面
│   ├── src/views/user/          #   退休职工端页面
│   └── src/components/          #   公共组件
└── db/                          # 数据库脚本
    ├── power_retiree_mgmt.sql   #   建表 DDL
    └── init_data.sql            #   初始化测试数据
```

---

## 不足之处与改进方向

| 当前实现 | 改进方向 |
|---------|---------|
| SQL LIKE 关键词检索 | 向量嵌入 + Milvus/PGVector 语义检索 |
| 共享数据库 | 每服务独立数据库 + Seata 分布式事务 |
| 活动报名无并发控制 | Redis 分布式锁 / 乐观锁 |
| 无消息通知 | 短信/邮件/站内信通知 |
| 前端仅桌面端适配 | 移动端响应式或小程序 |
| API Key 硬编码默认值 | CI/CD 环境变量注入 |
| 单体 WebSocket 无 | 实时推送助手回答（SSE 流式） |

---

## 答辩要点

1. **业务闭环**：档案→认定→核算→活动→AI，数据跨模块联动
2. **微服务落地**：5 服务 + Nacos + Gateway + OpenFeign，非伪微服务
3. **RAG 问答**：检索→增强→生成完整链路，含降级策略
4. **多规则核算引擎**：11 条规则分三类叠加，含特殊岗位系数
5. **安全设计**：JWT + RBAC + 数据隔离，三层防御
6. **双端分离**：管理端与用户端独立路由、独立权限模型

---

*Generated for Graduation Defense 2026*
