package com.ygm.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.user.domain.CatProfile;
import com.ygm.user.domain.bo.CatProfileBo;
import com.ygm.user.domain.vo.CatProfileVo;
import com.ygm.user.service.ICatProfileService;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 客户端猫咪档案 REST：路径前缀 {@code /cat-profiles}，与登录用户绑定。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cat/profiles")
public class CatProfileController extends BaseController {

    private final ICatProfileService catProfileService;

    /**
     * 分页以外的全量列表（数据量由业务控制）；仅返回当前登录用户名下档案。
     */
    @SaCheckLogin
    @GetMapping
    public R<List<CatProfileVo>> list() {
        return R.ok(MapstructUtils.convert(catProfileService.listMine(LoginHelper.getUserId()), CatProfileVo.class));
    }

    /**
     * 按主键查询单条，服务端校验归属。
     *
     * @param id 档案主键
     */
    @SaCheckLogin
    @GetMapping("/{id}")
    public R<CatProfileVo> get(@PathVariable Long id) {
        return R.ok(MapstructUtils.convert(catProfileService.getMine(LoginHelper.getUserId(), id), CatProfileVo.class));
    }

    /**
     * 新增档案；请求体需满足表非空约束（或由服务补全 {@code catNo}）。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@RequestBody CatProfileBo body) {
        return toAjax(catProfileService.saveMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, CatProfile.class)));
    }

    /**
     * 全量更新（按主键）；敏感字段应在服务层收敛，当前为 MVP 直写。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> edit(@RequestBody CatProfileBo body) {
        return toAjax(catProfileService.updateMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, CatProfile.class)));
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
    public R<List<CatProfileVo>> snapshots() {
        return R.ok(catProfileService.listCatInfoSnapshots(LoginHelper.getUserId()));
    }
}
