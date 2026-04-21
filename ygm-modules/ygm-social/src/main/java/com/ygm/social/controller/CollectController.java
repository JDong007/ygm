package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.social.domain.dto.MomentCollectRequest;
import com.ygm.social.service.ICollectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 动态收藏与取消收藏。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/collects")
public class CollectController extends BaseController {

    private final ICollectService collectService;

    /**
     * 收藏动态（幂等）。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> collect(@Valid @RequestBody MomentCollectRequest req) {
        collectService.collect(LoginHelper.getUserId(), req.getMomentId());
        return R.ok();
    }

    /**
     * 取消收藏（幂等）；使用 query 便于端上 DELETE 调用。
     */
    @SaCheckLogin
    @DeleteMapping
    public R<Void> uncollect(@RequestParam @NotNull(message = "momentId不能为空") Long momentId) {
        collectService.uncollect(LoginHelper.getUserId(), momentId);
        return R.ok();
    }
}
