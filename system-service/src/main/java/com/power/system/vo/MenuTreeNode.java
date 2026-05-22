package com.power.system.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 菜单树节点。
 */
@Data
public class MenuTreeNode {

    private Long id;
    private Long parentId;
    private String menuName;
    private Integer type;
    private String path;
    private String component;
    private String perms;
    private String icon;
    private Integer sort;
    private Integer status;

    private List<MenuTreeNode> children = new ArrayList<>();
}

