# system-service 接口文档（RBAC + JWT）

统一说明：
- 网关统一前缀：`/system/**`，并在 Gateway 中配置 `StripPrefix=1`，因此 system-service 内部接口实际为下列路径。
- 统一响应结构：`R<T>`（字段：code/msg/data）。
- 登录成功后返回 `Authorization` 形式的 token 字符串：`Bearer {jwt}`，后续请求在 Header 中携带：`Authorization: Bearer {jwt}`。

## 1) 认证接口

### 1.1 登录
- URL：`POST /auth/login`
- 请求体：
```json
{
  "username": "admin",
  "password": "123456"
}
```
- 响应：
```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "token": "Bearer xxx.yyy.zzz",
    "tokenType": "Bearer"
  }
}
```

系统首次启动且数据库为空时，会自动初始化：
- 默认管理员账号：`admin`
- 默认密码：`123456`

## 2) 用户管理（sys:user:*）

### 2.1 用户分页查询
- URL：`GET /users?pageNum=1&pageSize=10&keyword=张`
- 权限：`sys:user:query`

### 2.2 用户详情
- URL：`GET /users/{id}`
- 权限：`sys:user:query`

### 2.3 新增用户
- URL：`POST /users`
- 权限：`sys:user:add`
- 请求体：
```json
{
  "username": "user01",
  "password": "123456",
  "realName": "李四",
  "phone": "13800000000",
  "email": "user01@power.com",
  "deptId": 1,
  "status": 1
}
```

### 2.4 修改用户
- URL：`PUT /users/{id}`
- 权限：`sys:user:edit`

### 2.5 删除用户
- URL：`DELETE /users/{id}`
- 权限：`sys:user:delete`

### 2.6 分配角色
- URL：`PUT /users/{id}/roles`
- 权限：`sys:user:grant`
- 请求体：
```json
{ "ids": [1001, 1002] }
```

## 3) 角色管理（sys:role:*）

### 3.1 角色分页查询
- URL：`GET /roles?pageNum=1&pageSize=10&keyword=管理员`
- 权限：`sys:role:query`

### 3.2 角色详情
- URL：`GET /roles/{id}`
- 权限：`sys:role:query`

### 3.3 新增角色
- URL：`POST /roles`
- 权限：`sys:role:add`

### 3.4 修改角色
- URL：`PUT /roles/{id}`
- 权限：`sys:role:edit`

### 3.5 删除角色
- URL：`DELETE /roles/{id}`
- 权限：`sys:role:delete`

### 3.6 分配菜单/权限
- URL：`PUT /roles/{id}/menus`
- 权限：`sys:role:grant`
- 请求体：
```json
{ "ids": [2001, 2002] }
```

## 4) 菜单管理（sys:menu:*）

### 4.1 菜单列表
- URL：`GET /menus`
- 权限：`sys:menu:query`

### 4.2 菜单树
- URL：`GET /menus/tree`
- 权限：`sys:menu:query`

### 4.3 新增菜单
- URL：`POST /menus`
- 权限：`sys:menu:add`

### 4.4 修改菜单
- URL：`PUT /menus/{id}`
- 权限：`sys:menu:edit`

### 4.5 删除菜单
- URL：`DELETE /menus/{id}`
- 权限：`sys:menu:delete`

## 5) 部门管理（sys:dept:*）

### 5.1 部门列表
- URL：`GET /depts`
- 权限：`sys:dept:query`

### 5.2 部门树
- URL：`GET /depts/tree`
- 权限：`sys:dept:query`

### 5.3 新增部门
- URL：`POST /depts`
- 权限：`sys:dept:add`

### 5.4 修改部门
- URL：`PUT /depts/{id}`
- 权限：`sys:dept:edit`

### 5.5 删除部门
- URL：`DELETE /depts/{id}`
- 权限：`sys:dept:delete`

