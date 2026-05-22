-- 电力公司离退休职工管理系统（MySQL 8.0）
-- 建议字符集：utf8mb4，排序规则：utf8mb4_0900_ai_ci

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS power_retiree_mgmt;
CREATE DATABASE power_retiree_mgmt DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE power_retiree_mgmt;

-- =========================
-- 1) 系统管理（RBAC + 组织架构）
-- =========================

DROP TABLE IF EXISTS sys_dept;
CREATE TABLE sys_dept (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    parent_id       BIGINT          NOT NULL DEFAULT 0 COMMENT '父部门ID（0为根）',
    dept_name       VARCHAR(100)    NOT NULL COMMENT '部门名称',
    leader          VARCHAR(50)     NULL COMMENT '部门负责人',
    phone           VARCHAR(30)     NULL COMMENT '联系电话',
    sort            INT             NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（1启用 0停用）',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_dept_parent (parent_id),
    KEY idx_dept_status (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='部门表';

DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    username        VARCHAR(50)     NOT NULL COMMENT '登录账号（唯一）',
    password        VARCHAR(100)    NOT NULL COMMENT '密码（BCrypt）',
    real_name       VARCHAR(50)     NULL COMMENT '姓名',
    phone           VARCHAR(30)     NULL COMMENT '手机号',
    email           VARCHAR(100)    NULL COMMENT '邮箱',
    dept_id         BIGINT          NULL COMMENT '所属部门ID',
    retiree_id      BIGINT          NULL COMMENT '关联离退休职工ID（用户端）',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（1启用 0停用）',
    last_login_time DATETIME        NULL COMMENT '最后登录时间',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_username (username),
    KEY idx_user_dept (dept_id),
    KEY idx_user_status (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    role_code       VARCHAR(50)     NOT NULL COMMENT '角色编码（唯一）',
    role_name       VARCHAR(50)     NOT NULL COMMENT '角色名称',
    role_level      INT             NOT NULL DEFAULT 3 COMMENT '权限等级（1公司级 2单位级 3部门级）',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（1启用 0停用）',
    remark          VARCHAR(200)    NULL COMMENT '备注',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_code (role_code),
    KEY idx_role_status (status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色表';

DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    parent_id       BIGINT          NOT NULL DEFAULT 0 COMMENT '父菜单ID（0为根）',
    menu_name       VARCHAR(80)     NOT NULL COMMENT '菜单名称',
    type            TINYINT         NOT NULL COMMENT '类型（0目录 1菜单 2按钮）',
    path            VARCHAR(200)    NULL COMMENT '前端路由路径',
    component       VARCHAR(200)    NULL COMMENT '前端组件路径',
    perms           VARCHAR(200)    NULL COMMENT '权限标识（按钮/接口权限）',
    icon            VARCHAR(100)    NULL COMMENT '图标',
    sort            INT             NOT NULL DEFAULT 0 COMMENT '排序（越小越靠前）',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（1启用 0停用）',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_menu_parent (parent_id),
    KEY idx_menu_type (type),
    KEY idx_menu_status (status, deleted),
    KEY idx_menu_perms (perms)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='菜单/权限表';

DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id              BIGINT      NOT NULL COMMENT '主键ID',
    user_id         BIGINT      NOT NULL COMMENT '用户ID',
    role_id         BIGINT      NOT NULL COMMENT '角色ID',
    create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_ur_user (user_id),
    KEY idx_ur_role (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户-角色关联表';

DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id              BIGINT      NOT NULL COMMENT '主键ID',
    role_id         BIGINT      NOT NULL COMMENT '角色ID',
    menu_id         BIGINT      NOT NULL COMMENT '菜单ID',
    create_time     DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_menu (role_id, menu_id),
    KEY idx_rm_role (role_id),
    KEY idx_rm_menu (menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='角色-菜单关联表';

DROP TABLE IF EXISTS sys_login_log;
CREATE TABLE sys_login_log (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    username        VARCHAR(50)     NOT NULL COMMENT '账号',
    ip              VARCHAR(50)     NULL COMMENT '登录IP',
    user_agent      VARCHAR(500)    NULL COMMENT 'User-Agent',
    success         TINYINT         NOT NULL COMMENT '是否成功（1成功 0失败）',
    msg             VARCHAR(200)    NULL COMMENT '提示信息',
    login_time      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    PRIMARY KEY (id),
    KEY idx_login_username (username),
    KEY idx_login_time (login_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='登录日志表';

-- =========================
-- 2) 档案管理（离退休职工档案 + 家属 + 履历认定 + 归档记录）
-- =========================

DROP TABLE IF EXISTS ar_retiree;
CREATE TABLE ar_retiree (
    id                  BIGINT          NOT NULL COMMENT '主键ID',
    emp_no              VARCHAR(50)     NOT NULL COMMENT '职工编号（唯一）',
    name                VARCHAR(50)     NOT NULL COMMENT '姓名',
    gender              TINYINT         NOT NULL COMMENT '性别（1男 2女 0未知）',
    id_card             VARCHAR(30)     NOT NULL COMMENT '身份证号（唯一）',
    birth_date          DATE            NULL COMMENT '出生日期',
    phone               VARCHAR(30)     NULL COMMENT '联系电话',
    address             VARCHAR(255)    NULL COMMENT '现居住地址',
    retire_type         TINYINT         NOT NULL COMMENT '退休类型（1正常退休 2病退 3内退 4退职）',
    retire_date         DATE            NULL COMMENT '退休日期',
    work_unit           VARCHAR(100)    NULL COMMENT '原工作单位/部门',
    post_type           TINYINT         NOT NULL COMMENT '岗位类型（1管理 2生产运行 3检修 4营销 5调度 6其他）',
    special_post_flag   TINYINT         NOT NULL DEFAULT 0 COMMENT '是否特殊岗位（1是 0否，用于待遇核算）',
    archive_status      TINYINT         NOT NULL DEFAULT 0 COMMENT '档案状态（0在管 1已归档）',
    remark              VARCHAR(500)    NULL COMMENT '备注',
    deleted             TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_retiree_empno (emp_no),
    UNIQUE KEY uk_retiree_idcard (id_card),
    KEY idx_retiree_name (name),
    KEY idx_retiree_status (archive_status, deleted),
    KEY idx_retiree_special (special_post_flag)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='离退休职工档案主表';

DROP TABLE IF EXISTS ar_retiree_family;
CREATE TABLE ar_retiree_family (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    retiree_id      BIGINT          NOT NULL COMMENT '离退休职工ID',
    name            VARCHAR(50)     NOT NULL COMMENT '家属姓名',
    relation        VARCHAR(20)     NOT NULL COMMENT '关系（配偶/子女/父母/其他）',
    id_card         VARCHAR(30)     NULL COMMENT '身份证号',
    phone           VARCHAR(30)     NULL COMMENT '联系电话',
    is_dependant    TINYINT         NOT NULL DEFAULT 0 COMMENT '是否供养亲属（1是 0否）',
    remark          VARCHAR(200)    NULL COMMENT '备注',
    deleted         TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_family_retiree (retiree_id),
    KEY idx_family_dependant (retiree_id, is_dependant)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='家属信息表';

DROP TABLE IF EXISTS ar_retiree_resume;
CREATE TABLE ar_retiree_resume (
    id                  BIGINT          NOT NULL COMMENT '主键ID',
    retiree_id          BIGINT          NOT NULL COMMENT '离退休职工ID',
    start_date          DATE            NOT NULL COMMENT '开始日期',
    end_date            DATE            NULL COMMENT '结束日期',
    work_unit           VARCHAR(120)    NOT NULL COMMENT '工作单位/部门',
    post_name           VARCHAR(120)    NOT NULL COMMENT '岗位名称',
    post_level          VARCHAR(50)     NULL COMMENT '岗位级别/职级',
    is_special_post     TINYINT         NOT NULL DEFAULT 0 COMMENT '是否特殊岗位经历（1是 0否）',
    recognize_status    TINYINT         NOT NULL DEFAULT 0 COMMENT '履历认定状态（0未认定 1已认定 2驳回）',
    recognize_basis     VARCHAR(500)    NULL COMMENT '履历认定依据/标准摘要（体现电力行业认定规则）',
    evidence_type       VARCHAR(50)     NULL COMMENT '佐证材料类型（任命文件/考核表/工号记录/其他）',
    evidence_no         VARCHAR(100)    NULL COMMENT '佐证材料编号',
    deleted             TINYINT         NOT NULL DEFAULT 0 COMMENT '逻辑删除（0未删 1已删）',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_resume_retiree (retiree_id),
    KEY idx_resume_recognize (retiree_id, recognize_status),
    KEY idx_resume_special (retiree_id, is_special_post)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='履历信息表（含履历认定）';

DROP TABLE IF EXISTS ar_archive_record;
CREATE TABLE ar_archive_record (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    retiree_id      BIGINT          NOT NULL COMMENT '离退休职工ID',
    operator_id     BIGINT          NULL COMMENT '操作人用户ID',
    action          VARCHAR(50)     NOT NULL COMMENT '动作（ARCHIVE/UNARCHIVE/UPDATE等）',
    reason          VARCHAR(500)    NULL COMMENT '原因/说明',
    action_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    KEY idx_ar_retiree (retiree_id),
    KEY idx_ar_time (action_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='档案归档/变更记录表';

-- =========================
-- 3) 待遇核算（规则 + 核算记录）
-- =========================

DROP TABLE IF EXISTS sa_salary_rule;
CREATE TABLE sa_salary_rule (
    id                  BIGINT          NOT NULL COMMENT '主键ID',
    rule_code           VARCHAR(50)     NOT NULL COMMENT '规则编码（唯一）',
    rule_name           VARCHAR(100)    NOT NULL COMMENT '规则名称',
    base_amount         DECIMAL(12,2)   NOT NULL DEFAULT 0 COMMENT '基础金额（元）',
    special_post_flag   TINYINT         NOT NULL DEFAULT 0 COMMENT '适用特殊岗位（1是 0否）',
    special_coefficient DECIMAL(8,4)    NOT NULL DEFAULT 1.0000 COMMENT '特殊岗位系数（体现电力行业岗位系数）',
    seniority_years_min INT             NOT NULL DEFAULT 0 COMMENT '工龄下限（年）',
    seniority_years_max INT             NOT NULL DEFAULT 100 COMMENT '工龄上限（年）',
    effective_date      DATE            NOT NULL COMMENT '生效日期',
    expire_date         DATE            NULL COMMENT '失效日期',
    status              TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（1启用 0停用）',
    remark              VARCHAR(500)    NULL COMMENT '规则说明（政策依据摘要）',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_rule_code (rule_code),
    KEY idx_rule_effect (effective_date, expire_date),
    KEY idx_rule_special (special_post_flag, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='待遇核算规则表';

DROP TABLE IF EXISTS sa_salary_calc_record;
CREATE TABLE sa_salary_calc_record (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    retiree_id      BIGINT          NOT NULL COMMENT '离退休职工ID',
    period_yyyymm   CHAR(6)         NOT NULL COMMENT '核算期（YYYYMM）',
    base_amount     DECIMAL(12,2)   NOT NULL DEFAULT 0 COMMENT '基础金额（元）',
    special_amount  DECIMAL(12,2)   NOT NULL DEFAULT 0 COMMENT '特殊岗位补贴/加成（元）',
    total_amount    DECIMAL(12,2)   NOT NULL DEFAULT 0 COMMENT '合计金额（元）',
    calc_detail     JSON            NULL COMMENT '核算明细（JSON）',
    status          TINYINT         NOT NULL DEFAULT 0 COMMENT '状态（0已核算 1已发放 2已撤销）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_calc_period (retiree_id, period_yyyymm),
    KEY idx_calc_period (period_yyyymm),
    KEY idx_calc_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='待遇核算记录表';

-- =========================
-- 4) 活动组织（活动 + 报名）
-- =========================

DROP TABLE IF EXISTS ac_activity;
CREATE TABLE ac_activity (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    title           VARCHAR(120)    NOT NULL COMMENT '活动标题',
    type            VARCHAR(50)     NOT NULL COMMENT '活动类型（支部活动/老年大学/走访慰问/节日活动等）',
    location        VARCHAR(200)    NULL COMMENT '活动地点',
    start_time      DATETIME        NOT NULL COMMENT '开始时间',
    end_time        DATETIME        NULL COMMENT '结束时间',
    capacity        INT             NOT NULL DEFAULT 0 COMMENT '人数上限（0不限）',
    status          TINYINT         NOT NULL DEFAULT 0 COMMENT '状态（0草稿 1发布 2结束 3取消）',
    content         TEXT            NULL COMMENT '活动内容',
    creator_id      BIGINT          NULL COMMENT '创建人用户ID',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_activity_time (start_time, end_time),
    KEY idx_activity_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动表';

DROP TABLE IF EXISTS ac_activity_signup;
CREATE TABLE ac_activity_signup (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    activity_id     BIGINT          NOT NULL COMMENT '活动ID',
    retiree_id      BIGINT          NOT NULL COMMENT '离退休职工ID',
    status          TINYINT         NOT NULL DEFAULT 0 COMMENT '报名状态（0报名 1签到 2取消）',
    remark          VARCHAR(200)    NULL COMMENT '备注',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_signup (activity_id, retiree_id),
    KEY idx_signup_activity (activity_id),
    KEY idx_signup_retiree (retiree_id),
    KEY idx_signup_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='活动报名表';

-- =========================
-- 5) 智能服务（政策知识库 + 咨询记录）
-- =========================

DROP TABLE IF EXISTS ai_policy_doc;
CREATE TABLE ai_policy_doc (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    doc_code        VARCHAR(50)     NOT NULL COMMENT '政策编号（唯一）',
    title           VARCHAR(200)    NOT NULL COMMENT '政策标题',
    category        VARCHAR(100)    NOT NULL COMMENT '分类（待遇/医疗/活动/组织关系等）',
    publish_org     VARCHAR(120)    NULL COMMENT '发布单位',
    publish_date    DATE            NULL COMMENT '发布日期',
    content         LONGTEXT        NOT NULL COMMENT '政策正文（可做切分入库）',
    status          TINYINT         NOT NULL DEFAULT 1 COMMENT '状态（1启用 0停用）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_doc_code (doc_code),
    KEY idx_doc_category (category),
    KEY idx_doc_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='政策知识库表';

DROP TABLE IF EXISTS ai_qa_log;
CREATE TABLE ai_qa_log (
    id              BIGINT          NOT NULL COMMENT '主键ID',
    user_id         BIGINT          NULL COMMENT '咨询用户ID',
    question        VARCHAR(1000)   NOT NULL COMMENT '问题',
    answer          LONGTEXT        NULL COMMENT '回答',
    hit_doc_code    VARCHAR(50)     NULL COMMENT '命中文档编号（可为空）',
    confidence      DECIMAL(6,4)    NULL COMMENT '命中置信度（0-1）',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_qa_user (user_id),
    KEY idx_qa_time (create_time),
    KEY idx_qa_doc (hit_doc_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='智能问答日志表';

SET FOREIGN_KEY_CHECKS = 1;
