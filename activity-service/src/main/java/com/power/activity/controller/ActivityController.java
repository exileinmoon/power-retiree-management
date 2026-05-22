package com.power.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.activity.entity.AcActivity;
import com.power.activity.service.AcActivityService;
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
 * 活动管理接口。
 */
@RestController
@RequestMapping("/activities")
public class ActivityController {

    private final AcActivityService activityService;

    public ActivityController(AcActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public R<IPage<AcActivity>> page(@RequestParam(defaultValue = "1") long pageNum,
                                     @RequestParam(defaultValue = "10") long pageSize,
                                     @RequestParam(required = false) String keyword,
                                     @RequestParam(required = false) Integer status) {
        return R.ok(activityService.pageActivities(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/{id}")
    public R<AcActivity> detail(@PathVariable Long id) {
        return R.ok(activityService.getById(id));
    }

    @PostMapping
    public R<Void> create(@RequestBody AcActivity activity) {
        if (activity.getId() == null) {
            activity.setId(IdUtil.nextId());
        }
        if (activity.getStatus() == null) {
            activity.setStatus(0);
        }
        activityService.save(activity);
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody AcActivity activity) {
        activity.setId(id);
        activityService.updateById(activity);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        activityService.removeById(id);
        return R.ok();
    }

    @PutMapping("/{id}/publish")
    public R<Void> publish(@PathVariable Long id) {
        activityService.publish(id);
        return R.ok();
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Integer status,
                       HttpServletResponse response) throws Exception {
        List<AcActivity> list = activityService.listForExport(keyword, status);
        StringBuilder sb = new StringBuilder();
        sb.append("活动ID,标题,类型,地点,开始时间,结束时间,人数上限,状态\n");
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        for (AcActivity a : list) {
            sb.append(safe(a.getId())).append(',')
                    .append(safe(a.getTitle())).append(',')
                    .append(safe(a.getType())).append(',')
                    .append(safe(a.getLocation())).append(',')
                    .append(a.getStartTime() == null ? "" : a.getStartTime().format(dtf)).append(',')
                    .append(a.getEndTime() == null ? "" : a.getEndTime().format(dtf)).append(',')
                    .append(safe(a.getCapacity())).append(',')
                    .append(safe(a.getStatus()))
                    .append('\n');
        }
        String fileName = URLEncoder.encode("活动管理导出.csv", StandardCharsets.UTF_8.name());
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

