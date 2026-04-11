package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.social.domain.dto.YgmFollowRequest;
import com.ygm.social.service.IYgmFollowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 关注与取关。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/follows")
public class YgmFollowController extends BaseController {

    private final IYgmFollowService followService;

    /**
     * 关注（幂等）。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> follow(@Valid @RequestBody YgmFollowRequest req) {
        followService.follow(LoginHelper.getUserId(), req.getFollowType(), req.getTargetId());
        return R.ok();
    }

    /**
     * 取关。
     */
    @SaCheckLogin
    @DeleteMapping
    public R<Void> unfollow(@Valid @RequestBody YgmFollowRequest req) {
        followService.unfollow(LoginHelper.getUserId(), req.getFollowType(), req.getTargetId());
        return R.ok();
    }
}
