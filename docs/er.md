# E-R 图说明（文本/Markdown）

本文件以“实体-关系”的方式描述《电力公司离退休职工管理系统》核心数据模型，覆盖：系统管理、离退休职工档案、待遇核算、活动组织、政策知识库与咨询。

## 1. E-R 关系总览

```mermaid
erDiagram
  SYS_DEPT ||--o{ SYS_USER : "dept_id"
  SYS_USER ||--o{ SYS_USER_ROLE : "user_id"
  SYS_ROLE ||--o{ SYS_USER_ROLE : "role_id"
  SYS_ROLE ||--o{ SYS_ROLE_MENU : "role_id"
  SYS_MENU ||--o{ SYS_ROLE_MENU : "menu_id"

  AR_RETIREE ||--o{ AR_RETIREE_FAMILY : "retiree_id"
  AR_RETIREE ||--o{ AR_RETIREE_RESUME : "retiree_id"
  AR_RETIREE ||--o{ AR_ARCHIVE_RECORD : "retiree_id"

  AR_RETIREE ||--o{ SA_SALARY_CALC_RECORD : "retiree_id"

  AC_ACTIVITY ||--o{ AC_ACTIVITY_SIGNUP : "activity_id"
  AR_RETIREE ||--o{ AC_ACTIVITY_SIGNUP : "retiree_id"
```

## 2. 系统管理（RBAC + 组织架构）

- 部门（sys_dept）与用户（sys_user）为 1:N：一个部门包含多个用户，用户可为空部门（用于历史数据迁移/临时账号）。
- 用户（sys_user）与角色（sys_role）为 N:N，通过 sys_user_role 关联。
- 角色（sys_role）与菜单/权限（sys_menu）为 N:N，通过 sys_role_menu 关联。
- 菜单表同时承载：目录/菜单/按钮三种类型，其中按钮通常配置 perms 用于细粒度权限控制（接口/按钮级）。
- 登录日志（sys_login_log）用于安全审计，可按账号、时间追溯登录事件，符合国企数据安全审计要求。

## 3. 档案管理（离退休职工档案 + 家属 + 履历认定 + 归档记录）

- 离退休职工档案主表（ar_retiree）为核心实体。
- 家属信息（ar_retiree_family）与离退休职工为 1:N：用于供养亲属、紧急联系人、医疗报销关联等场景。
- 履历信息（ar_retiree_resume）与离退休职工为 1:N：记录工作起止时间、岗位与单位等；其中 recognize_status / recognize_basis / evidence_* 体现“履历认定标准”，用于电力行业岗位履历认定与后续待遇核算的依据留痕。
- 归档记录（ar_archive_record）与离退休职工为 1:N：对“归档/解档/变更”等关键动作进行留痕，满足审计需求。

## 4. 待遇核算（规则 + 核算记录）

- 待遇规则（sa_salary_rule）描述政策落地规则：基础金额、适用工龄区间、特殊岗位标记与系数等。
- 核算记录（sa_salary_calc_record）与离退休职工为 1:N：按月（YYYYMM）生成核算结果；calc_detail 使用 JSON 存明细，便于扩展多项补贴/扣款。
- 电力行业专属规则：通过 special_post_flag + special_coefficient 实现“特殊岗位待遇核算”。

## 5. 活动组织（活动 + 报名）

- 活动（ac_activity）为核心实体：标题、类型、时间、人数上限、状态等。
- 活动报名（ac_activity_signup）连接活动与离退休职工，为 N:N：同一职工可报名多个活动，同一活动可有多个报名。

## 6. 智能服务（政策知识库 + 咨询记录）

- 政策知识库（ai_policy_doc）承载政策正文，可用于后续“切分/向量化/检索增强”等 AI 实现。
- 咨询日志（ai_qa_log）记录用户问答，支持命中文档编号与置信度，为“政策咨询”可解释性与效果评估提供数据支撑。

