package com.power.ai.assistant.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;

@Data
@TableName("ar_retiree")
public class ArRetireeLite {

    @TableId
    private Long id;

    private String empNo;

    private String name;

    private Integer gender;

    private String idCard;

    private LocalDate birthDate;

    private String phone;

    private Integer retireType;

    private LocalDate retireDate;

    private String workUnit;

    private Integer postType;

    private Integer specialPostFlag;

    private Integer archiveStatus;
}

