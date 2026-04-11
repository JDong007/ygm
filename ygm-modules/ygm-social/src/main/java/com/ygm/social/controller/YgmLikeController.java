package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.social.domain.dto.YgmLikeRequest;
import com.ygm.social.service.IYgmLikeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞与取消点赞。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/likes")
public class YgmLikeController extends BaseController {

    private final IYgmLikeService likeService;

    /**
     * 点赞（幂等）。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> like(@Valid @RequestBody YgmLikeRequest req) {
        likeService.like(LoginHelper.getUserId(), req.getTargetType(), req.getTargetId());
        return R.ok();
    }

    /**
     * 取消点赞（幂等）。
     */
    @SaCheckLogin
    @DeleteMapping
    public R<Void> unlike(@Valid @RequestBody YgmLikeRequest req) {
        likeService.unlike(LoginHelper.getUserId(), req.getTargetType(), req.getTargetId());
        return R.ok();
    }
}
