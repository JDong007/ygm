package com.ygm.mjs.controller;

import com.ygm.mjs.constants.YgmBizConfigKeys;
import com.ygm.mjs.domain.YgmSysConfig;
import com.ygm.mjs.mapper.YgmSysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 喵洁士等级相关只读配置（如升级阈值 JSON），供端上展示。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner-levels")
public class YgmCleanerLevelController {

    private final YgmSysConfigMapper sysConfigMapper;

    /**
     * 返回 {@code mjs_level_thresholds} 配置值；未配置时返回空 JSON 数组字符串。
     */
    @GetMapping("/thresholds")
    public R<String> thresholds() {
        YgmSysConfig row = sysConfigMapper.selectByConfigKey(YgmBizConfigKeys.MJS_LEVEL_THRESHOLDS);
        return R.ok("操作成功", row != null ? row.getConfigValue() : "[]");
    }
}
