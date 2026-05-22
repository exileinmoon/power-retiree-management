# 项目运行手册（可直接联调）

## 1. 环境依赖

- MySQL 8.0（数据库：`power_retiree_mgmt`）
- Nacos 2.3（默认端口：8848）
- Redis 7.x（默认端口：6379）
- RabbitMQ 3.12（默认端口：5672，管理台通常：15672）
- Node.js 18+（用于前端）
- JDK 8（Spring Boot 2.7.12）

## 2. 初始化数据库

- 执行建表脚本：[power_retiree_mgmt.sql](file:///a:/biyesheji/db/power_retiree_mgmt.sql)

## 3. 启动顺序（后端）

1) 启动 Nacos（8848）  
2) 启动 Redis（6379）  
3) 启动 RabbitMQ（5672）  
4) 启动 `system-service`（9001）  
5) 启动 `archive-service`（9002）  
6) 启动 `salary-service`（9003）  
7) 启动 `activity-service`（9004）  
8) 启动 `ai-service`（9005）  
9) 启动 `gateway`（8080）

## 4. 前端启动

- 前端目录：[web](file:///a:/biyesheji/web)
- 命令：
  - `npm install`
  - `npm run dev`
- 默认访问地址：
  - Web：`http://localhost:5173`
  - 网关：`http://localhost:8080`

## 5. 测试账号

- 账号：`admin`
- 密码：`123456`

system-service 首次启动且数据库为空时，会自动初始化管理员、角色与权限（便于答辩直接演示）。

## 6. 关键联调接口（经网关）

- 登录：`POST http://localhost:8080/system/auth/login`
- 获取权限：`GET http://localhost:8080/system/auth/me`

- 用户管理：`/system/users`
- 档案管理：`/archive/retirees`，家属管理：`/archive/retirees/{retireeId}/families`
- 待遇规则：`/salary/rules`，待遇核算：`/salary/calcs`
- 活动管理：`/activity/activities`，报名/签到：`/activity/activities/{activityId}/signups`
- 政策库：`/ai/policies`，AI问答：`/ai/qa/ask`

## 7. 文档与图示

- 微服务架构图：[architecture.md](file:///a:/biyesheji/docs/architecture.md)
- 数据库 E-R 图说明：[er.md](file:///a:/biyesheji/docs/er.md)
- 核心业务流程图：[flows.md](file:///a:/biyesheji/docs/flows.md)

