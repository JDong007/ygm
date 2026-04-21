package com.ygm.mall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.mall.domain.dto.MallCartAddRequest;
import com.ygm.mall.domain.vo.MallCartLineVo;
import com.ygm.mall.service.IMallCartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
public class MallCartController extends BaseController {

    private final IMallCartService mallCartService;

    @SaCheckLogin
    @GetMapping("/cart")
    public R<List<MallCartLineVo>> cart() {
        return R.ok(mallCartService.listCart(LoginHelper.getUserId()));
    }

    @SaCheckLogin
    @PostMapping("/cart/items")
    public R<Void> add(@Valid @RequestBody MallCartAddRequest body) {
        mallCartService.addOrUpdate(LoginHelper.getUserId(), body);
        return R.ok();
    }

    @SaCheckLogin
    @DeleteMapping("/cart/items/{skuId}")
    public R<Void> remove(@PathVariable Long skuId) {
        mallCartService.removeLine(LoginHelper.getUserId(), skuId);
        return R.ok();
    }
}
