package com.power.ai.assistant.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.power.ai.assistant.entity.ArRetireeLite;
import com.power.ai.assistant.mapper.ArRetireeLiteMapper;
import com.power.ai.assistant.service.RetireeQueryService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class RetireeQueryServiceImpl implements RetireeQueryService {

    private static final Pattern ID_CARD_18 = Pattern.compile("(?<!\\d)\\d{17}[\\dXx](?!\\d)");

    private final ArRetireeLiteMapper retireeMapper;

    public RetireeQueryServiceImpl(ArRetireeLiteMapper retireeMapper) {
        this.retireeMapper = retireeMapper;
    }

    @Override
    public List<ArRetireeLite> queryByMessage(String message, int limit) {
        String msg = message == null ? "" : message.trim();
        int lim = Math.max(1, Math.min(limit, 20));

        Matcher m = ID_CARD_18.matcher(msg);
        if (m.find()) {
            String idCard = m.group();
            return retireeMapper.selectList(new LambdaQueryWrapper<ArRetireeLite>()
                    .eq(ArRetireeLite::getIdCard, idCard)
                    .last("limit " + lim));
        }

        String keyword = extractKeyword(msg);
        if (keyword.isEmpty()) {
            keyword = msg;
        }
        keyword = keyword.trim();
        if (keyword.isEmpty()) {
            return retireeMapper.selectList(new LambdaQueryWrapper<ArRetireeLite>().last("limit " + lim));
        }

        String finalKeyword = keyword;
        return retireeMapper.selectList(new LambdaQueryWrapper<ArRetireeLite>()
                .and(w -> w.like(ArRetireeLite::getName, finalKeyword)
                        .or().like(ArRetireeLite::getEmpNo, finalKeyword)
                        .or().like(ArRetireeLite::getIdCard, finalKeyword))
                .orderByDesc(ArRetireeLite::getId)
                .last("limit " + lim));
    }

    private String extractKeyword(String msg) {
        String s = msg.replaceAll("\\s+", " ").trim();
        s = s.replace("查询", "").replace("查", "").replace("档案", "").replace("职工", "").replace("人员", "").replace("信息", "").trim();
        return s;
    }
}

