package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.social.domain.YgmComment;
import com.ygm.social.service.IYgmCommentService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 动态评论；平铺列表，前端按 {@code parent_id} 组树。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/comments")
public class YgmCommentController extends BaseController {

    private final IYgmCommentService commentService;

    /**
     * 某动态下评论列表。
     */
    @GetMapping
    public R<List<YgmComment>> list(@RequestParam Long momentId) {
        return R.ok(commentService.listByMoment(momentId));
    }

    /**
     * 发表评论。
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> add(@RequestBody YgmComment body) {
        return R.ok(commentService.add(LoginHelper.getUserId(), body));
    }
}
