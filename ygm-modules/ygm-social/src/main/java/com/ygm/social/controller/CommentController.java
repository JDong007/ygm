package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.social.domain.Comment;
import com.ygm.social.domain.bo.CommentPublishBo;
import com.ygm.social.domain.vo.CommentVo;
import com.ygm.social.service.ICommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 动态评论；平铺列表，前端按 {@code parent_id} 组树。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/comments")
public class CommentController extends BaseController {

    private final ICommentService commentService;

    /**
     * 某动态下评论列表。
     */
    @GetMapping
    public R<List<CommentVo>> list(@RequestParam Long momentId) {
        return R.ok(MapstructUtils.convert(commentService.listByMoment(momentId), CommentVo.class));
    }

    /**
     * 发表评论。
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> add(@Valid @RequestBody CommentPublishBo body) {
        Comment c = new Comment();
        c.setMomentId(body.getMomentId());
        c.setContent(body.getContent());
        c.setParentId(body.getParentId());
        c.setReplyToUserId(body.getReplyToUserId());
        return R.ok(commentService.add(LoginHelper.getUserId(), c));
    }

    /**
     * 删除本人评论。
     */
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        commentService.remove(LoginHelper.getUserId(), id);
        return R.ok();
    }
}
