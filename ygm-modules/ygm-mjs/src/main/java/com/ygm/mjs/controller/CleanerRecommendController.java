package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.mapper.CleanerQueryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 首页「猫洁士推荐」：仅返回可接单且已通过审核的候选池。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner/recommend")
public class CleanerRecommendController {

    private final CleanerQueryMapper cleanerQueryMapper;

    @SaCheckLogin
    @GetMapping
    public R<List<CleanerBriefVo>> list(@RequestParam(required = false) String city,
                                        @RequestParam(defaultValue = "6") Integer limit) {
        int lim = limit == null ? 6 : Math.max(1, Math.min(20, limit));
        return R.ok(cleanerQueryMapper.selectRecommendedCleaners(city, lim));
    }
}

