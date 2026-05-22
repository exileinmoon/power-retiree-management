package com.power.salary.mq;

import lombok.Data;

import java.io.Serializable;

/**
 * 待遇核算消息体。
 */
@Data
public class SalaryCalcMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long recordId;

    private Long retireeId;

    private String periodYyyymm;
}

