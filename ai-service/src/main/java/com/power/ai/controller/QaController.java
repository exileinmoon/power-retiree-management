package com.power.ai.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.power.ai.dto.AskRequest;
import com.power.ai.dto.QaLogUpdateRequest;
import com.power.ai.entity.AiQaLog;
import com.power.ai.mapper.AiQaLogMapper;
import com.power.ai.service.AiQaService;
import com.power.ai.vo.AskResponse;
import com.power.common.api.R;
import com.power.common.constant.SecurityConstants;
import com.power.common.exception.BusinessException;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 政策咨询（智能问答）接口。
 */
@RestController
@RequestMapping("/qa")
@Validated
public class QaController {

    private final AiQaService qaService;
    private final AiQaLogMapper qaLogMapper;

    public QaController(AiQaService qaService, AiQaLogMapper qaLogMapper) {
        this.qaService = qaService;
        this.qaLogMapper = qaLogMapper;
    }

    @PostMapping("/ask")
    public R<AskResponse> ask(@Validated @RequestBody AskRequest req,
                              @RequestHeader(value = SecurityConstants.HEADER_USER_ID, required = false) String userIdHeader) {
        Long userId = parseLong(userIdHeader);
        return R.ok(qaService.ask(userId, req.getQuestion()));
    }

    @GetMapping("/logs")
    public R<IPage<AiQaLog>> logs(@RequestParam(defaultValue = "1") long pageNum,
                                 @RequestParam(defaultValue = "10") long pageSize,
                                 @RequestParam(required = false) Long userId) {
        LambdaQueryWrapper<AiQaLog> qw = new LambdaQueryWrapper<>();
        if (userId != null) {
            qw.eq(AiQaLog::getUserId, userId);
        }
        qw.orderByDesc(AiQaLog::getCreateTime);
        return R.ok(qaLogMapper.selectPage(new Page<>(pageNum, pageSize), qw));
    }

    @GetMapping("/logs/{id}")
    public R<AiQaLog> logDetail(@PathVariable Long id) {
        AiQaLog log = qaLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException("咨询记录不存在");
        }
        return R.ok(log);
    }

    @PutMapping("/logs/{id}")
    public R<Boolean> updateLog(@PathVariable Long id, @RequestBody QaLogUpdateRequest req) {
        AiQaLog exists = qaLogMapper.selectById(id);
        if (exists == null) {
            throw new BusinessException("咨询记录不存在");
        }
        if (req == null) {
            return R.ok(true);
        }
        AiQaLog upd = new AiQaLog();
        upd.setId(id);
        upd.setAnswer(req.getAnswer());
        upd.setHitDocCode(req.getHitDocCode());
        upd.setConfidence(req.getConfidence());
        return R.ok(qaLogMapper.updateById(upd) > 0);
    }

    @DeleteMapping("/logs/{id}")
    public R<Boolean> deleteLog(@PathVariable Long id) {
        return R.ok(qaLogMapper.deleteById(id) > 0);
    }

    private Long parseLong(String v) {
        try {
            return v == null ? null : Long.parseLong(v);
        } catch (Exception e) {
            return null;
        }
    }
}
