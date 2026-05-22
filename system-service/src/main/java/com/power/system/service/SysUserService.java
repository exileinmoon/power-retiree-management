package com.power.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.system.entity.SysUser;

import java.util.List;

/**
 * 用户服务。
 */
public interface SysUserService extends IService<SysUser> {

    IPage<SysUser> pageUsers(long pageNum, long pageSize, String keyword);

    void createUser(SysUser user, String rawPassword);

    void updateUser(SysUser user);

    void deleteUser(Long userId);

    void assignRoles(Long userId, List<Long> roleIds);
}

