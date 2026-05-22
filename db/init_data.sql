USE power_retiree_mgmt;

-- 清空旧的测试数据（不清除表结构）
TRUNCATE TABLE sys_user;
TRUNCATE TABLE sys_role;
TRUNCATE TABLE sys_user_role;
TRUNCATE TABLE sys_menu;
TRUNCATE TABLE sys_role_menu;
TRUNCATE TABLE sys_dept;
TRUNCATE TABLE ar_retiree;
TRUNCATE TABLE sa_salary_rule;
TRUNCATE TABLE ac_activity;
TRUNCATE TABLE ai_policy_doc;

-- 1. 系统管理：部门、用户、角色
INSERT INTO sys_dept (id, parent_id, dept_name, leader, phone, sort, status) VALUES 
(1, 0, '国网电力公司', '张总', '13800000000', 1, 1),
(2, 1, '离退休工作部', '李主任', '13800000001', 1, 1),
(3, 1, '人力资源部', '王主任', '13800000002', 2, 1);

-- 密码 123456 的 BCrypt
INSERT INTO sys_user (id, username, password, real_name, phone, email, dept_id, status) VALUES 
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', '13888888888', 'admin@power.com', 2, 1),
(2, 'hr01', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '人事专员', '13999999999', 'hr@power.com', 3, 1);

INSERT INTO sys_role (id, role_code, role_name, role_level, status) VALUES 
(1, 'ADMIN', '超级管理员', 1, 1),
(2, 'HR', '人事管理员', 2, 1);

INSERT INTO sys_user_role (id, user_id, role_id) VALUES 
(1, 1, 1),
(2, 2, 2);

-- 2. 档案管理：离退休职工
INSERT INTO ar_retiree (id, emp_no, name, gender, id_card, birth_date, phone, address, retire_type, retire_date, work_unit, post_type, special_post_flag, archive_status) VALUES 
(1, 'EMP001', '张建国', 1, '110105195001011234', '1950-01-01', '13500000001', '北京市朝阳区电力家属院1号楼', 1, '2010-01-01', '输电检修中心', 3, 1, 0),
(2, 'EMP002', '李秀兰', 2, '110105195502022345', '1955-02-02', '13500000002', '北京市海淀区电力家属院2号楼', 1, '2010-02-02', '营销部', 4, 0, 0),
(3, 'EMP003', '王大拿', 1, '110105195803033456', '1958-03-03', '13500000003', '北京市丰台区电力家属院3号楼', 2, '2015-03-03', '调度控制中心', 5, 1, 0),
(4, 'EMP004', '赵桂英', 2, '110105196004044567', '1960-04-04', '13500000004', '北京市东城区电力家属院4号楼', 1, '2015-04-04', '财务部', 1, 0, 0),
(5, 'EMP005', '陈老实', 1, '110105195205055678', '1952-05-05', '13500000005', '北京市西城区电力家属院5号楼', 3, '2012-05-05', '变电运维中心', 2, 1, 0);

-- 3. 待遇核算：核算规则
INSERT INTO sa_salary_rule (id, rule_code, rule_name, base_amount, special_post_flag, special_coefficient, seniority_years_min, seniority_years_max, effective_date, status, remark) VALUES 
(1, 'RULE_BASIC_01', '基础养老金(普级)', 3000.00, 0, 1.0000, 0, 100, '2020-01-01', 1, '普通退休职工基础养老金'),
(2, 'RULE_SPEC_01', '特岗养老金(带电作业)', 4500.00, 1, 1.5000, 20, 100, '2020-01-01', 1, '长期从事带电作业等特殊工种职工，系数加成1.5'),
(3, 'RULE_ALLOWANCE_01', '高龄津贴(80岁以上)', 500.00, 0, 1.0000, 0, 100, '2022-01-01', 1, '针对80周岁及以上退休人员的高龄补贴');

-- 4. 活动组织：活动
INSERT INTO ac_activity (id, title, type, location, start_time, end_time, capacity, status, content, creator_id) VALUES 
(1, '2026年春节离退休老干部茶话会', '节日活动', '公司一楼多功能厅', '2026-02-15 09:00:00', '2026-02-15 11:30:00', 100, 1, '辞旧迎新，共庆佳节。活动包含领导致辞、文艺表演及茶点品鉴。', 1),
(2, '春季健康养生知识讲座', '老年大学', '老干部活动中心', '2026-04-20 14:00:00', '2026-04-20 16:00:00', 50, 1, '邀请市医院专家讲解春季心脑血管疾病预防知识。', 1),
(3, '夕阳红摄影书画展', '支部活动', '公司展览馆', '2026-05-10 09:00:00', '2026-05-15 17:00:00', 0, 1, '展示离退休老同志的摄影及书画作品，丰富精神文化生活。', 1);

-- 5. 智能服务：政策知识库
INSERT INTO ai_policy_doc (id, doc_code, title, category, publish_org, publish_date, content, status) VALUES 
(1, 'DOC2024001', '关于调整离退休人员医疗报销比例的通知', '医疗保障', '国网电力人力资源部', '2024-01-10', '为进一步保障离退休人员医疗待遇，自2024年起，门诊报销比例由85%提升至90%，住院起付线降低500元。异地就医人员需提前备案。', 1),
(2, 'DOC2024002', '电力行业特殊工种提前退休管理办法', '待遇政策', '国家能源局', '2024-03-15', '从事高空带电作业、高温高压等特殊工种累计满10年者，可申请提前5年退休。退休后基础养老金享受1.2-1.5倍系数加成。', 1),
(3, 'DOC2025001', '2025年春节走访慰问困难老党员工作方案', '组织关怀', '公司党建部', '2025-01-05', '春节前夕将对建国前入党、生活困难及孤寡老党员进行走访慰问，发放慰问金及生活物资，确保老同志过一个祥和温暖的春节。', 1);
