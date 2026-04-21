package com.ygm.mall.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.ygm.common.core.domain.R;
import com.ygm.common.web.core.BaseController;
import com.ygm.mall.domain.vo.MallProductBriefVo;
import com.ygm.mall.domain.vo.MallProductDetailVo;
import com.ygm.mall.service.IMallProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品浏览接口使用 {@link SaIgnore} 与网关白名单 {@code /mall/products*} 对齐；购物车/下单见 {@link MallCartController}、{@link MallOrderController}（需登录）。
 */
@Validated
@RestController
@RequiredArgsConstructor
public class MallProductController extends BaseController {

    private final IMallProductService mallProductService;

    @SaIgnore
    @GetMapping("/products")
    public R<List<MallProductBriefVo>> listProducts() {
        return R.ok(mallProductService.listOnShelf());
    }

    @SaIgnore
    @GetMapping("/products/{id}")
    public R<MallProductDetailVo> detail(@PathVariable Long id) {
        return R.ok(mallProductService.detail(id));
    }
}
