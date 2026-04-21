package com.ygm.user.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.user.domain.UserAddress;
import com.ygm.user.domain.bo.UserAddressBo;
import com.ygm.user.domain.vo.UserAddressVo;
import com.ygm.user.service.IUserAddressService;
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
 * 客户端用户服务地址 REST：路径前缀 {@code /user-addresses}，供下单选择上门位置。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/address")
public class UserAddressController extends BaseController {

    private final IUserAddressService userAddressService;

    /**
     * 当前用户全部有效地址；默认地址优先返回。
     */
    @SaCheckLogin
    @GetMapping
    public R<List<UserAddressVo>> list() {
        return R.ok(MapstructUtils.convert(userAddressService.listMine(LoginHelper.getUserId()), UserAddressVo.class));
    }

    /**
     * 按主键查询并校验归属。
     *
     * @param id 地址主键
     */
    @SaCheckLogin
    @GetMapping("/{id}")
    public R<UserAddressVo> get(@PathVariable Long id) {
        return R.ok(MapstructUtils.convert(userAddressService.getMine(LoginHelper.getUserId(), id), UserAddressVo.class));
    }

    /**
     * 新增地址。
     */
    @SaCheckLogin
    @PostMapping
    public R<Void> add(@RequestBody UserAddressBo body) {
        return toAjax(userAddressService.saveMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, UserAddress.class)));
    }

    /**
     * 修改地址。
     */
    @SaCheckLogin
    @PutMapping
    public R<Void> edit(@RequestBody UserAddressBo body) {
        return toAjax(userAddressService.updateMine(
            LoginHelper.getUserId(),
            MapstructUtils.convert(body, UserAddress.class)));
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
