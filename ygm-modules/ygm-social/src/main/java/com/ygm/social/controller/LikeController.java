package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.social.domain.dto.LikeRequest;
import com.ygm.social.service.ILikeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 点赞与取消点赞。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/likes")
public class LikeController extends BaseController {

    private final ILikeService likeService;

    /**
     * 点赞（幂等）。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> like(@Valid @RequestBody LikeRequest req) {
        likeService.like(LoginHelper.getUserId(), req.getTargetType(), req.getTargetId());
        return R.ok();
    }

    /**
     * 取消点赞（幂等）。
     */
    @SaCheckLogin
    @DeleteMapping
    public R<Void> unlike(
        @RequestParam @NotNull(message = "targetType不能为空") Integer targetType,
        @RequestParam @NotNull(message = "targetId不能为空") Long targetId) {
        likeService.unlike(LoginHelper.getUserId(), targetType, targetId);
        return R.ok();
    }
}
