package com.power.ai.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 智能问答日志实体。
 */
@Data
@TableName("ai_qa_log")
public class AiQaLog {

    @TableId
    private Long id;

    private Long userId;

    private String question;

    private String answer;

    private String hitDocCode;

    private Double confidence;

    private LocalDateTime createTime;
}

