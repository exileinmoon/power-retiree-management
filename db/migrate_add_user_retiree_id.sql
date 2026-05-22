USE power_retiree_mgmt;

ALTER TABLE sys_user ADD COLUMN retiree_id BIGINT NULL COMMENT '关联离退休职工ID（用户端）' AFTER dept_id;

UPDATE sys_user SET retiree_id = 1 WHERE username = 'user01' AND (retiree_id IS NULL OR retiree_id = 0);
