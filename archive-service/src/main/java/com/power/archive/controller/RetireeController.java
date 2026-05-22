package com.power.archive.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.archive.dto.ArchiveRequest;
import com.power.archive.entity.ArRetiree;
import com.power.archive.service.ArRetireeService;
import com.power.common.api.R;
import com.power.common.constant.SecurityConstants;
import com.power.common.util.IdUtil;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 离退休职工档案管理接口。
 */
@RestController
@RequestMapping("/retirees")
public class RetireeController {

    private final ArRetireeService arRetireeService;

    public RetireeController(ArRetireeService arRetireeService) {
        this.arRetireeService = arRetireeService;
    }

    @GetMapping
    public R<IPage<ArRetiree>> page(@RequestParam(defaultValue = "1") long pageNum,
                                   @RequestParam(defaultValue = "10") long pageSize,
                                   @RequestParam(required = false) String keyword,
                                   @RequestParam(required = false) Integer archiveStatus) {
        return R.ok(arRetireeService.pageRetirees(pageNum, pageSize, keyword, archiveStatus));
    }

    @GetMapping("/{id}")
    public R<ArRetiree> detail(@PathVariable Long id) {
        return R.ok(arRetireeService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody ArRetiree retiree) {
        if (retiree.getId() == null) {
            retiree.setId(IdUtil.nextId());
        }
        arRetireeService.createRetiree(retiree);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody ArRetiree retiree) {
        retiree.setId(id);
        arRetireeService.updateRetiree(retiree);
        return R.ok();
    }

    @PutMapping("/{id}/archive")
    public R<Void> archive(@PathVariable Long id,
                           @RequestBody(required = false) ArchiveRequest req,
                           @RequestHeader(value = SecurityConstants.HEADER_USER_ID, required = false) String operatorIdHeader) {
        Long operatorId = parseLong(operatorIdHeader);
        String reason = req == null ? null : req.getReason();
        arRetireeService.archive(id, operatorId, reason);
        return R.ok();
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer archiveStatus,
                       HttpServletResponse response) throws Exception {
        List<ArRetiree> list = arRetireeService.listForExport(keyword, archiveStatus);

        StringBuilder sb = new StringBuilder();
        sb.append("职工编号,姓名,性别,身份证号,联系电话,退休类型,退休日期,原单位,岗位类型,特殊岗位,档案状态\n");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (ArRetiree r : list) {
            sb.append(safe(r.getEmpNo())).append(',')
                    .append(safe(r.getName())).append(',')
                    .append(safe(r.getGender())).append(',')
                    .append(safe(r.getIdCard())).append(',')
                    .append(safe(r.getPhone())).append(',')
                    .append(safe(r.getRetireType())).append(',')
                    .append(r.getRetireDate() == null ? "" : r.getRetireDate().format(dtf)).append(',')
                    .append(safe(r.getWorkUnit())).append(',')
                    .append(safe(r.getPostType())).append(',')
                    .append(safe(r.getSpecialPostFlag())).append(',')
                    .append(safe(r.getArchiveStatus()))
                    .append('\n');
        }

        String fileName = URLEncoder.encode("离退休职工档案导出.csv", StandardCharsets.UTF_8.name());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.TEXT_PLAIN_VALUE);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + fileName);
        response.getWriter().write(sb.toString());
    }

    private String safe(Object v) {
        if (v == null) {
            return "";
        }
        String s = String.valueOf(v).replace("\n", " ").replace("\r", " ").trim();
        if (s.contains(",") || s.contains("\"")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private Long parseLong(String v) {
        try {
            return v == null ? null : Long.parseLong(v);
        } catch (Exception e) {
            return null;
        }
    }
}

