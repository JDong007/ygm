package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.mjs.domain.YgmCleanerSchedule;
import com.ygm.mjs.service.YgmCleanerScheduleService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 喵洁士周排班维护接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner-schedules")
public class YgmCleanerScheduleController extends BaseController {

    private final YgmCleanerScheduleService scheduleService;

    /**
     * 列出当前用户名下排班。
     */
    @SaCheckLogin
    @GetMapping
    public R<List<YgmCleanerSchedule>> list() {
        return R.ok(scheduleService.listMine(LoginHelper.getUserId()));
    }

    /**
     * 新增排班。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@RequestBody YgmCleanerSchedule body) {
        return toAjax(scheduleService.saveMine(LoginHelper.getUserId(), body));
    }

    /**
     * 修改排班；须带主键 {@code id}。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> edit(@RequestBody YgmCleanerSchedule body) {
        return toAjax(scheduleService.updateMine(LoginHelper.getUserId(), body));
    }

    /**
     * 删除指定排班。
     */
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        return toAjax(scheduleService.removeMine(LoginHelper.getUserId(), id));
    }
}
