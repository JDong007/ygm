package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.social.domain.dto.FeedingPointReportRequest;
import com.ygm.social.domain.vo.FeedingPointVo;
import com.ygm.social.service.IFeedingPointService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

/**
 * 投喂点地图。网关 {@code /feeding-points/**} StripPrefix=1 后为本 Controller 根路径（例如 {@code GET /feeding-points/nearby} → {@code GET /nearby}）。
 */
@Validated
@RestController
@RequiredArgsConstructor
public class FeedingPointController extends BaseController {

    private final IFeedingPointService feedingPointService;

    @GetMapping("/nearby")
    public R<List<FeedingPointVo>> nearby(@RequestParam BigDecimal lat,
                                         @RequestParam BigDecimal lng,
                                         @RequestParam(required = false) Double radiusKm) {
        return R.ok(feedingPointService.listNearby(lat, lng, radiusKm));
    }

    @SaCheckLogin
    @PostMapping("/report")
    public R<Long> report(@Valid @RequestBody FeedingPointReportRequest body) {
        return R.ok(feedingPointService.report(LoginHelper.getUserId(), body));
    }
}
