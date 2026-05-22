package com.power.system.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 通用ID列表请求体（用于批量授权/关联）。
 */
@Data
public class IdsRequest {

    @NotNull(message = "id列表不能为空")
    private List<Long> ids;
}

