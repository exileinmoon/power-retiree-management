package com.power.activity.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.activity.dto.SignupRequest;
import com.power.activity.dto.SignupUpdateRequest;
import com.power.activity.entity.AcActivitySignup;
import com.power.activity.service.AcActivitySignupService;
import com.power.common.api.R;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 活动报名/签到接口。
 */
@RestController
@RequestMapping("/activities/{activityId}/signups")
@Validated
public class ActivitySignupController {

    private final AcActivitySignupService signupService;

    public ActivitySignupController(AcActivitySignupService signupService) {
        this.signupService = signupService;
    }

    @GetMapping
    public R<IPage<AcActivitySignup>> page(@PathVariable Long activityId,
                                           @RequestParam(defaultValue = "1") long pageNum,
                                           @RequestParam(defaultValue = "10") long pageSize,
                                           @RequestParam(required = false) Integer status,
                                           @RequestParam(required = false) Long retireeId) {
        return R.ok(signupService.pageSignups(pageNum, pageSize, activityId, status, retireeId));
    }

    @PostMapping
    public R<AcActivitySignup> signup(@PathVariable Long activityId, @Validated @RequestBody SignupRequest req) {
        return R.ok(signupService.signup(activityId, req.getRetireeId()));
    }

    @PutMapping("/checkin")
    public R<AcActivitySignup> checkin(@PathVariable Long activityId, @Validated @RequestBody SignupRequest req) {
        return R.ok(signupService.checkin(activityId, req.getRetireeId()));
    }

    @PutMapping("/cancel")
    public R<AcActivitySignup> cancel(@PathVariable Long activityId, @Validated @RequestBody SignupRequest req) {
        return R.ok(signupService.cancel(activityId, req.getRetireeId()));
    }

    @PutMapping("/{signupId}")
    public R<AcActivitySignup> update(@PathVariable Long activityId,
                                      @PathVariable Long signupId,
                                      @RequestBody SignupUpdateRequest req) {
        Integer status = req == null ? null : req.getStatus();
        String remark = req == null ? null : req.getRemark();
        return R.ok(signupService.updateSignup(activityId, signupId, status, remark));
    }

    @DeleteMapping("/{signupId}")
    public R<Boolean> delete(@PathVariable Long activityId, @PathVariable Long signupId) {
        AcActivitySignup exists = signupService.getById(signupId);
        if (exists == null || (activityId != null && !activityId.equals(exists.getActivityId()))) {
            return R.ok(true);
        }
        return R.ok(signupService.removeById(signupId));
    }

    @GetMapping("/export")
    public void export(@PathVariable Long activityId,
                       @RequestParam(required = false) Integer status,
                       HttpServletResponse response) throws Exception {
        List<AcActivitySignup> list = signupService.listForExport(activityId, status);
        StringBuilder sb = new StringBuilder();
        sb.append("报名ID,活动ID,离退休职工ID,状态,备注\n");
        for (AcActivitySignup s : list) {
            sb.append(safe(s.getId())).append(',')
                    .append(safe(s.getActivityId())).append(',')
                    .append(safe(s.getRetireeId())).append(',')
                    .append(safe(s.getStatus())).append(',')
                    .append(safe(s.getRemark()))
                    .append('\n');
        }
        String fileName = URLEncoder.encode("活动报名导出.csv", StandardCharsets.UTF_8.name());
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
