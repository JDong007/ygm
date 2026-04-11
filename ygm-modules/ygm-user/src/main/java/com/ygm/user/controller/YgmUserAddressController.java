package com.ygm.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.user.domain.YgmUserAddress;
import com.ygm.user.service.IYgmUserAddressService;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 客户端用户服务地址 REST：路径前缀 {@code /user-addresses}，供下单选择上门位置。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/user-addresses")
public class YgmUserAddressController extends BaseController {

    private final IYgmUserAddressService userAddressService;

    /**
     * 当前用户全部有效地址；默认地址优先返回。
     */
    @SaCheckLogin
    @GetMapping
    public R<List<YgmUserAddress>> list() {
        return R.ok(userAddressService.listMine(LoginHelper.getUserId()));
    }

    /**
     * 按主键查询并校验归属。
     *
     * @param id 地址主键
     */
    @SaCheckLogin
    @GetMapping("/{id}")
    public R<YgmUserAddress> get(@PathVariable Long id) {
        return R.ok(userAddressService.getMine(LoginHelper.getUserId(), id));
    }

    /**
     * 新增地址。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@RequestBody YgmUserAddress body) {
        return toAjax(userAddressService.saveMine(LoginHelper.getUserId(), body));
    }

    /**
     * 修改地址。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> edit(@RequestBody YgmUserAddress body) {
        return toAjax(userAddressService.updateMine(LoginHelper.getUserId(), body));
    }

    /**
     * 逻辑删除地址。
     *
     * @param id 地址主键
     */
    @SaCheckLogin
    @DeleteMapping("/{id}")
    public R<Void> remove(@PathVariable Long id) {
        return toAjax(userAddressService.removeMine(LoginHelper.getUserId(), id));
    }
}
