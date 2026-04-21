package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.mjs.domain.bo.CleanerProfileBo;
import com.ygm.mjs.domain.CleanerProfile;
import com.ygm.mjs.domain.vo.CleanerProfileVo;
import com.ygm.mjs.service.CleanerProfileService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * 喵洁士端：本人资料查询与部分更新（须已通过审核）。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner-profile")
public class CleanerProfileController extends BaseController {

    private final CleanerProfileService cleanerProfileService;

    /**
     * 获取当前用户已通过审核的喵洁士资料。
     */
    @SaCheckLogin
    @GetMapping
    public R<CleanerProfileVo> get() {
        return R.ok(MapstructUtils.convert(
            cleanerProfileService.getVerifiedProfile(LoginHelper.getUserId()),
            CleanerProfileVo.class));
    }

    /**
     * 更新可编辑字段；请求体为部分字段即可。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> update(@RequestBody CleanerProfileBo body) {
        return toAjax(cleanerProfileService.updateMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, CleanerProfile.class)));
    }
}
