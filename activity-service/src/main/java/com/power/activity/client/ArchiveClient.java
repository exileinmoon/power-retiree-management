package com.power.activity.client;

import com.power.activity.dto.RetireeSimpleDTO;
import com.power.common.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 档案服务调用客户端（用于活动与档案关联校验）。
 */
@FeignClient(name = "archive-service")
public interface ArchiveClient {

    @GetMapping("/retirees/{id}")
    R<RetireeSimpleDTO> retireeDetail(@PathVariable("id") Long id);
}

