package com.power.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.system.entity.SysDept;
import com.power.system.mapper.SysDeptMapper;
import com.power.system.service.SysDeptService;
import com.power.system.vo.DeptTreeNode;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门服务实现。
 */
@Service
public class SysDeptServiceImpl extends ServiceImpl<SysDeptMapper, SysDept> implements SysDeptService {

    @Override
    public List<SysDept> listAllEnabled() {
        return this.list(new LambdaQueryWrapper<SysDept>()
                .eq(SysDept::getStatus, 1)
                .eq(SysDept::getDeleted, 0)
                .orderByAsc(SysDept::getSort)
                .orderByAsc(SysDept::getId));
    }

    @Override
    public List<DeptTreeNode> buildDeptTree(List<SysDept> depts, Long rootParentId) {
        if (depts == null) {
            return new ArrayList<>();
        }
        long root = rootParentId == null ? 0L : rootParentId;
        List<SysDept> rootDepts = depts.stream()
                .filter(d -> d.getParentId() != null && d.getParentId().equals(root))
                .collect(Collectors.toList());

        List<DeptTreeNode> roots = new ArrayList<>();
        for (SysDept d : rootDepts) {
            DeptTreeNode node = toNode(d);
            fillChildren(node, depts);
            roots.add(node);
        }
        return roots;
    }

    private void fillChildren(DeptTreeNode parent, List<SysDept> all) {
        List<SysDept> children = all.stream()
                .filter(d -> d.getParentId() != null && d.getParentId().equals(parent.getId()))
                .collect(Collectors.toList());
        for (SysDept child : children) {
            DeptTreeNode childNode = toNode(child);
            fillChildren(childNode, all);
            parent.getChildren().add(childNode);
        }
    }

    private DeptTreeNode toNode(SysDept d) {
        DeptTreeNode node = new DeptTreeNode();
        node.setId(d.getId());
        node.setParentId(d.getParentId());
        node.setDeptName(d.getDeptName());
        node.setLeader(d.getLeader());
        node.setPhone(d.getPhone());
        node.setSort(d.getSort());
        node.setStatus(d.getStatus());
        return node;
    }
}

