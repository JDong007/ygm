package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.mjs.domain.bo.CleanerScheduleBo;
import com.ygm.mjs.domain.CleanerSchedule;
import com.ygm.mjs.domain.vo.CleanerScheduleVo;
import com.ygm.mjs.service.CleanerScheduleService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 喵洁士周排班维护接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner-schedules")
public class CleanerScheduleController extends BaseController {

    private final CleanerScheduleService scheduleService;

    /**
     * 列出当前用户名下排班。
     */
    @SaCheckLogin
    @GetMapping
    public R<List<CleanerScheduleVo>> list() {
        return R.ok(MapstructUtils.convert(scheduleService.listMine(LoginHelper.getUserId()), CleanerScheduleVo.class));
    }

    /**
     * 新增排班。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@RequestBody CleanerScheduleBo body) {
        return toAjax(scheduleService.saveMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, CleanerSchedule.class)));
    }

    /**
     * 修改排班；须带主键 {@code id}。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> edit(@RequestBody CleanerScheduleBo body) {
        return toAjax(scheduleService.updateMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, CleanerSchedule.class)));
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
