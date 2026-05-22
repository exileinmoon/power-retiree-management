package com.power.salary.client;

import com.power.common.api.R;
import com.power.salary.dto.SalaryBaseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 档案服务内部调用客户端。
 */
@FeignClient(name = "archive-service")
public interface ArchiveClient {

    @GetMapping("/internal/retirees/{id}/salary-base")
    R<SalaryBaseDTO> salaryBase(@PathVariable("id") Long id);
}
