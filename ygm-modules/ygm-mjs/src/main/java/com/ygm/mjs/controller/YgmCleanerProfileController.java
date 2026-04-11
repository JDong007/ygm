package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.mjs.domain.YgmCleanerProfile;
import com.ygm.mjs.service.YgmCleanerProfileService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 喵洁士端：本人资料查询与部分更新（须已通过审核）。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner-profile")
public class YgmCleanerProfileController extends BaseController {

    private final YgmCleanerProfileService cleanerProfileService;

    /**
     * 获取当前用户已通过审核的喵洁士资料。
     */
    @SaCheckLogin
    @GetMapping
    public R<YgmCleanerProfile> get() {
        return R.ok(cleanerProfileService.getVerifiedProfile(LoginHelper.getUserId()));
    }

    /**
     * 更新可编辑字段；请求体为部分字段即可。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> update(@RequestBody YgmCleanerProfile body) {
        return toAjax(cleanerProfileService.updateMine(LoginHelper.getUserId(), body));
    }
}
