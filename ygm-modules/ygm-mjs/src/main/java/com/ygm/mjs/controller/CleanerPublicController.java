package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import com.ygm.mjs.mapper.CleanerQueryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 猫洁士公开展示：列表与详情（仅展示可接单/审核通过的资料）。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner")
public class CleanerPublicController {

    private final CleanerQueryMapper cleanerQueryMapper;

    @SaCheckLogin
    @GetMapping("/list")
    public R<List<CleanerBriefVo>> list(@RequestParam(required = false) String city,
                                        @RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size) {
        int p = page == null ? 1 : Math.max(1, page);
        int s = size == null ? 10 : Math.max(1, Math.min(20, size));
        int offset = (p - 1) * s;
        return R.ok(cleanerQueryMapper.selectCleanerList(city, offset, s));
    }

    @SaCheckLogin
    @GetMapping("/{id}")
    public R<CleanerDetailVo> detail(@PathVariable("id") Long id) {
        if (id == null || id <= 0) {
            return R.fail("参数错误");
        }
        CleanerDetailVo vo = cleanerQueryMapper.selectCleanerDetail(id);
        if (vo == null) {
            return R.fail("未找到猫洁士");
        }
        // 仅允许查看审核通过的猫洁士
        if (vo.getApplyStatus() == null || vo.getApplyStatus() != 3) {
            return R.fail("猫洁士未通过审核");
        }
        return R.ok(vo);
    }
}

