package com.power.system.init;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.power.common.util.IdUtil;
import com.power.system.entity.*;
import com.power.system.mapper.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 初始化基础数据：管理员账号、角色与权限。
 */
@Component
public class InitDataRunner implements CommandLineRunner {

    private final SysUserMapper sysUserMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysDeptMapper sysDeptMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    public InitDataRunner(SysUserMapper sysUserMapper,
                          SysRoleMapper sysRoleMapper,
                          SysMenuMapper sysMenuMapper,
                          SysUserRoleMapper sysUserRoleMapper,
                          SysRoleMenuMapper sysRoleMenuMapper,
                          SysDeptMapper sysDeptMapper,
                          PasswordEncoder passwordEncoder,
                          JdbcTemplate jdbcTemplate) {
        this.sysUserMapper = sysUserMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysMenuMapper = sysMenuMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.sysDeptMapper = sysDeptMapper;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        ensureRetireeIdColumn();
        long userCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>());
        if (userCount <= 0) {
            Long rootDeptId = IdUtil.nextId();
            SysDept rootDept = new SysDept();
            rootDept.setId(rootDeptId);
            rootDept.setParentId(0L);
            rootDept.setDeptName("电力公司离退休管理中心");
            rootDept.setSort(0);
            rootDept.setStatus(1);
            rootDept.setDeleted(0);
            sysDeptMapper.insert(rootDept);

            Long adminRoleId = IdUtil.nextId();
            SysRole adminRole = new SysRole();
            adminRole.setId(adminRoleId);
            adminRole.setRoleCode("ADMIN");
            adminRole.setRoleName("系统管理员");
            adminRole.setRoleLevel(1);
            adminRole.setStatus(1);
            adminRole.setDeleted(0);
            sysRoleMapper.insert(adminRole);

            List<String> perms = Arrays.asList(
                    "sys:user:query", "sys:user:add", "sys:user:edit", "sys:user:delete", "sys:user:grant",
                    "sys:role:query", "sys:role:add", "sys:role:edit", "sys:role:delete", "sys:role:grant",
                    "sys:menu:query", "sys:menu:add", "sys:menu:edit", "sys:menu:delete",
                    "sys:dept:query", "sys:dept:add", "sys:dept:edit", "sys:dept:delete"
            );
            for (String perm : perms) {
                Long menuId = IdUtil.nextId();
                SysMenu m = new SysMenu();
                m.setId(menuId);
                m.setParentId(0L);
                m.setMenuName(perm);
                m.setType(2);
                m.setPerms(perm);
                m.setSort(0);
                m.setStatus(1);
                m.setDeleted(0);
                sysMenuMapper.insert(m);

                SysRoleMenu rm = new SysRoleMenu();
                rm.setId(IdUtil.nextId());
                rm.setRoleId(adminRoleId);
                rm.setMenuId(menuId);
                sysRoleMenuMapper.insert(rm);
            }

            Long adminUserId = IdUtil.nextId();
            SysUser admin = new SysUser();
            admin.setId(adminUserId);
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setRealName("系统管理员");
            admin.setDeptId(rootDeptId);
            admin.setStatus(1);
            admin.setDeleted(0);
            sysUserMapper.insert(admin);

            SysUserRole ur = new SysUserRole();
            ur.setId(IdUtil.nextId());
            ur.setUserId(adminUserId);
            ur.setRoleId(adminRoleId);
            sysUserRoleMapper.insert(ur);
        }

        SysDept dept = sysDeptMapper.selectOne(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getDeleted, 0)
                .orderByAsc(SysDept::getSort)
                .last("limit 1"));
        if (dept == null) {
            Long deptId = IdUtil.nextId();
            SysDept d = new SysDept();
            d.setId(deptId);
            d.setParentId(0L);
            d.setDeptName("电力公司离退休管理中心");
            d.setSort(0);
            d.setStatus(1);
            d.setDeleted(0);
            sysDeptMapper.insert(d);
            dept = d;
        }

        SysRole userRole = sysRoleMapper.selectOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, "USER")
                .eq(SysRole::getDeleted, 0)
                .last("limit 1"));
        if (userRole == null) {
            Long roleId = IdUtil.nextId();
            SysRole r = new SysRole();
            r.setId(roleId);
            r.setRoleCode("USER");
            r.setRoleName("普通用户");
            r.setRoleLevel(3);
            r.setStatus(1);
            r.setDeleted(0);
            sysRoleMapper.insert(r);
            userRole = r;
        }

        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, "user01")
                .eq(SysUser::getDeleted, 0)
                .last("limit 1"));
        if (user == null) {
            Long userId = IdUtil.nextId();
            SysUser u = new SysUser();
            u.setId(userId);
            u.setUsername("user01");
            u.setPassword(passwordEncoder.encode("123456"));
            u.setRealName("普通用户");
            u.setDeptId(dept.getId());
            u.setRetireeId(1L);
            u.setStatus(1);
            u.setDeleted(0);
            sysUserMapper.insert(u);
            user = u;
        } else if (user.getRetireeId() == null) {
            SysUser upd = new SysUser();
            upd.setId(user.getId());
            upd.setRetireeId(1L);
            sysUserMapper.updateById(upd);
        }

        Long userRoleCount = sysUserRoleMapper.selectCount(new LambdaQueryWrapper<SysUserRole>()
                .eq(SysUserRole::getUserId, user.getId())
                .eq(SysUserRole::getRoleId, userRole.getId()));
        if (userRoleCount <= 0) {
            SysUserRole ur = new SysUserRole();
            ur.setId(IdUtil.nextId());
            ur.setUserId(user.getId());
            ur.setRoleId(userRole.getId());
            sysUserRoleMapper.insert(ur);
        }
    }

    private void ensureRetireeIdColumn() {
        Integer cnt = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'retiree_id'",
                Integer.class);
        if (cnt != null && cnt > 0) {
            return;
        }
        jdbcTemplate.execute("ALTER TABLE sys_user ADD COLUMN retiree_id BIGINT NULL COMMENT '关联离退休职工ID（用户端）' AFTER dept_id");
    }
}
