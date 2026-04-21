package com.ygm.mjs.controller;

import com.ygm.mjs.constants.BizConfigKeys;
import com.ygm.mjs.domain.SysConfig;
import com.ygm.mjs.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 喵洁士等级相关只读配置（如升级阈值 JSON），供端上展示。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner/levels")
public class CleanerLevelController {

    private final SysConfigMapper sysConfigMapper;

    /**
     * 返回 {@code mjs_level_thresholds} 配置值；未配置时返回空 JSON 数组字符串。
     */
    @GetMapping("/thresholds")
    public R<String> thresholds() {
        SysConfig row = sysConfigMapper.selectByConfigKey(BizConfigKeys.MJS_LEVEL_THRESHOLDS);
        return R.ok("操作成功", row != null ? row.getConfigValue() : "[]");
    }
}
