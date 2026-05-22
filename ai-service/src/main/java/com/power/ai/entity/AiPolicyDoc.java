package com.power.ai.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 政策知识库实体。
 */
@Data
@TableName("ai_policy_doc")
public class AiPolicyDoc {

    @TableId
    private Long id;

    private String docCode;

    private String title;

    private String category;

    private String publishOrg;

    private LocalDate publishDate;

    private String content;

    private Integer status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

