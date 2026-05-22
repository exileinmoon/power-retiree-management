package com.power.ai.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.ai.entity.AiPolicyDoc;
import com.power.ai.service.AiPolicyService;
import com.power.common.api.R;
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
 * 政策知识库管理接口。
 */
@RestController
@RequestMapping("/policies")
public class PolicyController {

    private final AiPolicyService policyService;

    public PolicyController(AiPolicyService policyService) {
        this.policyService = policyService;
    }

    @GetMapping
    public R<IPage<AiPolicyDoc>> page(@RequestParam(defaultValue = "1") long pageNum,
                                      @RequestParam(defaultValue = "10") long pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) String category,
                                      @RequestParam(required = false) Integer status) {
        return R.ok(policyService.pageDocs(pageNum, pageSize, keyword, category, status));
    }

    @GetMapping("/{id}")
    public R<AiPolicyDoc> detail(@PathVariable Long id) {
        return R.ok(policyService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody AiPolicyDoc doc) {
        if (doc.getId() == null) {
            doc.setId(IdUtil.nextId());
        }
        if (doc.getStatus() == null) {
            doc.setStatus(1);
        }
        policyService.save(doc);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody AiPolicyDoc doc) {
        doc.setId(id);
        policyService.updateById(doc);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        policyService.removeById(id);
        return R.ok();
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String category,
                       @RequestParam(required = false) Integer status,
                       HttpServletResponse response) throws Exception {
        List<AiPolicyDoc> list = policyService.pageDocs(1, 10000, keyword, category, status).getRecords();
        StringBuilder sb = new StringBuilder();
        sb.append("政策ID,政策编号,标题,分类,发布单位,发布日期,状态\n");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        for (AiPolicyDoc d : list) {
            sb.append(safe(d.getId())).append(',')
                    .append(safe(d.getDocCode())).append(',')
                    .append(safe(d.getTitle())).append(',')
                    .append(safe(d.getCategory())).append(',')
                    .append(safe(d.getPublishOrg())).append(',')
                    .append(d.getPublishDate() == null ? "" : d.getPublishDate().format(dtf)).append(',')
                    .append(safe(d.getStatus()))
                    .append('\n');
        }
        String fileName = URLEncoder.encode("政策知识库导出.csv", StandardCharsets.UTF_8.name());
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
}

