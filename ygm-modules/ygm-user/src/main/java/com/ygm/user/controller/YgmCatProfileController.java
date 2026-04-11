package com.ygm.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.user.domain.YgmCatProfile;
import com.ygm.user.service.IYgmCatProfileService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 客户端猫咪档案 REST：路径前缀 {@code /cat-profiles}，与登录用户绑定。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cat-profiles")
public class YgmCatProfileController extends BaseController {

    private final IYgmCatProfileService catProfileService;

    /**
     * 分页以外的全量列表（数据量由业务控制）；仅返回当前登录用户名下档案。
     */
    @SaCheckLogin
    @GetMapping
    public R<List<YgmCatProfile>> list() {
        return R.ok(catProfileService.listMine(LoginHelper.getUserId()));
    }

    /**
     * 按主键查询单条，服务端校验归属。
     *
     * @param id 档案主键
     */
    @SaCheckLogin
    @GetMapping("/{id}")
    public R<YgmCatProfile> get(@PathVariable Long id) {
        return R.ok(catProfileService.getMine(LoginHelper.getUserId(), id));
    }

    /**
     * 新增档案；请求体需满足表非空约束（或由服务补全 {@code catNo}）。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@RequestBody YgmCatProfile body) {
        return toAjax(catProfileService.saveMine(LoginHelper.getUserId(), body));
    }

    /**
     * 全量更新（按主键）；敏感字段应在服务层收敛，当前为 MVP 直写。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> edit(@RequestBody YgmCatProfile body) {
        return toAjax(catProfileService.updateMine(LoginHelper.getUserId(), body));
    }

    /**
     * 逻辑删除。
     *
     * @param id 档案主键
     */
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        return toAjax(catProfileService.removeMine(LoginHelper.getUserId(), id));
    }

    /**
     * 返回用于写入订单 {@code cat_info} 的快照字段列表（轻量 Map，可再转 JSON）。
     */
    @SaCheckLogin
    @GetMapping("/snapshots")
    public R<List<Map<String, Object>>> snapshots() {
        return R.ok(catProfileService.listCatInfoSnapshots(LoginHelper.getUserId()));
    }
}
