package com.power.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.power.system.entity.SysDept;
import com.power.system.vo.DeptTreeNode;

import java.util.List;

/**
 * 部门服务。
 */
public interface SysDeptService extends IService<SysDept> {

    List<SysDept> listAllEnabled();

    List<DeptTreeNode> buildDeptTree(List<SysDept> depts, Long rootParentId);
}
