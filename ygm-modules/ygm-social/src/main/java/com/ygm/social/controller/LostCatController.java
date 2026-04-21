package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import com.ygm.social.domain.dto.LostCatCandidateHumanRequest;
import com.ygm.social.domain.dto.LostCatClueCreateRequest;
import com.ygm.social.domain.dto.LostCatCloseRequest;
import com.ygm.social.domain.dto.LostCatCreateRequest;
import com.ygm.social.domain.vo.LostCatMatchCandidateVo;
import com.ygm.social.domain.vo.LostCatVo;
import com.ygm.social.service.ILostCatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 寻猫启示；网关 {@code /lost-cats/**} StripPrefix=1 后映射为本 Controller 根路径。
 */
@Validated
@RestController
@RequiredArgsConstructor
public class LostCatController extends BaseController {

    private final ILostCatService lostCatService;

    /**
     * 发布启示：POST /lost-cats
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> create(@Valid @RequestBody LostCatCreateRequest body) {
        return R.ok(lostCatService.publish(LoginHelper.getUserId(), body));
    }

    /**
     * 启示详情（公开）
     */
    @GetMapping("/{id}")
    public R<LostCatVo> detail(@PathVariable Long id) {
        return R.ok(lostCatService.detail(id));
    }

    /**
     * 提交线索：POST /lost-cats/{id}/clues
     */
    @SaCheckLogin
    @PostMapping("/{id}/clues")
    public R<Long> addClue(@PathVariable Long id, @Valid @RequestBody LostCatClueCreateRequest body) {
        return R.ok(lostCatService.submitClue(LoginHelper.getUserId(), id, body));
    }

    /**
     * 候选匹配列表（仅发布者）
     */
    @SaCheckLogin
    @GetMapping("/{id}/match-candidates")
    public R<List<LostCatMatchCandidateVo>> matchCandidates(@PathVariable Long id) {
        return R.ok(lostCatService.listMatchCandidates(LoginHelper.getUserId(), id));
    }

    /**
     * 发布者标记疑似/排除
     */
    @SaCheckLogin
    @PatchMapping("/{id}/match-candidates/{candidateId}")
    public R<Void> patchCandidate(@PathVariable Long id,
                                  @PathVariable Long candidateId,
                                  @Valid @RequestBody LostCatCandidateHumanRequest body) {
        lostCatService.updateCandidateHumanStatus(LoginHelper.getUserId(), id, candidateId, body);
        return R.ok();
    }

    /**
     * 发布者关闭启示
     */
    @SaCheckLogin
    @PostMapping("/{id}/close")
    public R<Void> close(@PathVariable Long id, @Valid @RequestBody LostCatCloseRequest body) {
        lostCatService.close(LoginHelper.getUserId(), id, body);
        return R.ok();
    }
}
