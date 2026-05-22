package com.power.salary.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.common.api.R;
import com.power.common.exception.BusinessException;
import com.power.salary.dto.CalcRequest;
import com.power.salary.dto.CalcUpdateRequest;
import com.power.salary.entity.SaSalaryCalcRecord;
import com.power.salary.service.SaSalaryCalcService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 待遇核算接口。
 */
@RestController
@RequestMapping("/calcs")
@Validated
public class SalaryCalcController {

    private final SaSalaryCalcService calcService;

    public SalaryCalcController(SaSalaryCalcService calcService) {
        this.calcService = calcService;
    }

    @GetMapping
    public R<IPage<SaSalaryCalcRecord>> page(@RequestParam(defaultValue = "1") long pageNum,
                                             @RequestParam(defaultValue = "10") long pageSize,
                                             @RequestParam(required = false) Long retireeId,
                                             @RequestParam(required = false) String periodYyyymm,
                                             @RequestParam(required = false) String periodPrefix) {
        return R.ok(calcService.pageRecords(pageNum, pageSize, retireeId, periodYyyymm, periodPrefix));
    }

    @GetMapping("/{id}")
    public R<SaSalaryCalcRecord> detail(@PathVariable Long id) {
        SaSalaryCalcRecord record = calcService.getById(id);
        if (record == null) {
            throw new BusinessException("核算记录不存在");
        }
        return R.ok(record);
    }

    @PostMapping("/request")
    public R<SaSalaryCalcRecord> request(@Validated @RequestBody CalcRequest req) {
        return R.ok(calcService.requestCalc(req.getRetireeId(), req.getPeriodYyyymm()));
    }

    @PutMapping("/{id}")
    public R<Boolean> update(@PathVariable Long id, @RequestBody CalcUpdateRequest req) {
        SaSalaryCalcRecord exists = calcService.getById(id);
        if (exists == null) {
            throw new BusinessException("核算记录不存在");
        }
        if (req == null) {
            return R.ok(true);
        }
        if (req.getStatus() != null) {
            int s = req.getStatus();
            if (s != 9 && s != 0 && s != 1 && s != 2) {
                throw new BusinessException("状态值不合法");
            }
        }
        SaSalaryCalcRecord upd = new SaSalaryCalcRecord();
        upd.setId(id);
        upd.setStatus(req.getStatus());
        upd.setCalcDetail(req.getCalcDetail());
        return R.ok(calcService.updateById(upd));
    }

    @DeleteMapping("/{id}")
    public R<Boolean> delete(@PathVariable Long id) {
        return R.ok(calcService.removeById(id));
    }

    @GetMapping("/export")
    public void export(@RequestParam(required = false) Long retireeId,
                       @RequestParam(required = false) String periodYyyymm,
                       @RequestParam(required = false) String periodPrefix,
                       HttpServletResponse response) throws Exception {
        List<SaSalaryCalcRecord> list = calcService.listForExport(retireeId, periodYyyymm, periodPrefix);
        StringBuilder sb = new StringBuilder();
        sb.append("离退休职工ID,核算期,基础金额,特殊岗位金额,合计金额,状态\n");
        for (SaSalaryCalcRecord r : list) {
            sb.append(safe(r.getRetireeId())).append(',')
                    .append(safe(r.getPeriodYyyymm())).append(',')
                    .append(safe(r.getBaseAmount())).append(',')
                    .append(safe(r.getSpecialAmount())).append(',')
                    .append(safe(r.getTotalAmount())).append(',')
                    .append(safe(r.getStatus()))
                    .append('\n');
        }
        String fileName = URLEncoder.encode("待遇核算导出.csv", StandardCharsets.UTF_8.name());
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

