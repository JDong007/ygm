package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.social.domain.YgmMoment;
import com.ygm.social.service.IYgmMomentService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 动态发布与时间线。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/moments")
public class YgmMomentController extends BaseController {

    private final IYgmMomentService momentService;

    /**
     * 分页时间线（公开可读，也可按需加登录）。
     */
    @GetMapping("/feed")
    public R<Page<YgmMoment>> feed(
        @RequestParam(defaultValue = "1") @Min(1) long pageNum,
        @RequestParam(defaultValue = "10") @Min(1) @Max(50) long pageSize) {
        return R.ok(momentService.feed(pageNum, pageSize));
    }

    /**
     * 动态详情。
     */
    @GetMapping("/{id}")
    public R<YgmMoment> detail(@PathVariable Long id) {
        return R.ok(momentService.getVisible(id));
    }

    /**
     * 发布动态。
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> publish(@RequestBody YgmMoment body) {
        return R.ok(momentService.publish(LoginHelper.getUserId(), body));
    }
}
