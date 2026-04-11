package com.ygm.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.ai.domain.YgmAiScore;
import com.ygm.ai.domain.dto.YgmCompareRequest;
import com.ygm.ai.domain.dto.YgmScoreRequest;
import com.ygm.ai.service.IYgmCatScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.satoken.utils.LoginHelper;
import org.dromara.common.web.core.BaseController;
import org.springframework.web.bind.annotation.*;

/**
 * AI 猫咪评分与双猫对比。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cat-score")
public class YgmCatScoreController extends BaseController {

    private final IYgmCatScoreService catScoreService;

    /**
     * 提交图片 URL 进行评分并持久化。
     */
    @SaCheckLogin
    @PostMapping("/score")
    public R<YgmAiScore> score(@Valid @RequestBody YgmScoreRequest req) {
        return R.ok(catScoreService.score(LoginHelper.getUserId(), req.getCatId(), req.getPhotoUrl()));
    }

    /**
     * 对两条已有评分记录做综合分对比，并写入 {@code ygm_ai_score.compare_result}。
     */
    @SaCheckLogin
    @PostMapping("/compare")
    public R<Void> compare(@Valid @RequestBody YgmCompareRequest req) {
        catScoreService.compare(LoginHelper.getUserId(), req.getScoreIdLeft(), req.getScoreIdRight());
        return R.ok();
    }
}
