package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.social.domain.vo.TnrActivityVo;
import com.ygm.social.domain.vo.TnrSignupVo;
import com.ygm.social.service.ITnrActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * TNR 活动与报名。网关 {@code /tnr/**} StripPrefix=1（例如 {@code GET /tnr/activities} → {@code GET /activities}）。
 */
@Validated
@RestController
@RequiredArgsConstructor
public class TnrActivityController extends BaseController {

    private final ITnrActivityService tnrActivityService;

    @GetMapping("/activities")
    public R<List<TnrActivityVo>> listActivities() {
        return R.ok(tnrActivityService.listOpenActivities());
    }

    @SaCheckLogin
    @PostMapping("/activities/{id}/signup")
    public R<Long> signup(@PathVariable Long id) {
        return R.ok(tnrActivityService.signup(LoginHelper.getUserId(), id));
    }

    @SaCheckLogin
    @GetMapping("/my-signups")
    public R<List<TnrSignupVo>> mySignups() {
        return R.ok(tnrActivityService.listMySignups(LoginHelper.getUserId()));
    }
}
