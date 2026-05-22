package com.power.archive.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 档案归档/变更记录实体。
 */
@Data
@TableName("ar_archive_record")
public class ArArchiveRecord {

    @TableId
    private Long id;

    private Long retireeId;

    private Long operatorId;

    private String action;

    private String reason;

    private LocalDateTime actionTime;
}

