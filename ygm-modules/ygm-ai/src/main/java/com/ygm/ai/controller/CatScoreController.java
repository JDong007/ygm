package com.ygm.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.ai.domain.dto.CompareRequest;
import com.ygm.ai.domain.dto.ScoreRequest;
import com.ygm.ai.domain.vo.AiScoreVo;
import com.ygm.ai.service.ICatScoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * AI 猫咪评分与双猫对比。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cat")
public class CatScoreController extends BaseController {

    private final ICatScoreService catScoreService;

    /**
     * 上传本地图片文件（multipart）进行评分并持久化，服务端将二进制交给多模态模型。
     */
    /**
     * 使用 {@code @RequestParam} 绑定文件：与 App端 {@code uni.uploadFile(name:'file')} 兼容性好于 {@code @RequestPart}。
     */
    @SaCheckLogin
    @PostMapping(value = "/score/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<AiScoreVo> scoreUpload(
        @RequestParam("file") MultipartFile file,
        @RequestParam(value = "catId", required = false) Long catId) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("请上传图片文件 file");
        }
        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (java.io.IOException e) {
            throw new ServiceException("读取上传文件失败");
        }
        String contentType = file.getContentType();
        return R.ok(MapstructUtils.convert(
            catScoreService.scoreUploadedImage(LoginHelper.getUserId(), catId, bytes, contentType),
            AiScoreVo.class));
    }

    /**
     * 提交图片 URL 进行评分并持久化。
     */
    @SaCheckLogin
    @PostMapping("/score")
    public R<AiScoreVo> score(@Valid @RequestBody ScoreRequest req) {
        return R.ok(MapstructUtils.convert(
            catScoreService.score(LoginHelper.getUserId(), req.getCatId(), req.getPhotoUrl()),
            AiScoreVo.class));
    }

    /**
     * 对两条已有评分记录做综合分对比，并写入 {@code ygm_ai_score.compare_result}。
     */
    @SaCheckLogin
    @PostMapping("/compare")
    public R<Void> compare(@Valid @RequestBody CompareRequest req) {
        catScoreService.compare(LoginHelper.getUserId(), req.getScoreIdLeft(), req.getScoreIdRight());
        return R.ok();
    }
}
