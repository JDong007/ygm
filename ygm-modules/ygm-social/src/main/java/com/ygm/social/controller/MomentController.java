package com.ygm.social.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.social.constants.SocialTargetType;
import com.ygm.social.domain.bo.MomentBo;
import com.ygm.social.domain.Moment;
import com.ygm.social.domain.vo.MomentVo;
import com.ygm.social.service.ICollectService;
import com.ygm.social.service.ILikeService;
import com.ygm.social.service.IMomentService;
import com.ygm.common.core.utils.StringUtils;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 动态发布与时间线。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/moments")
public class MomentController extends BaseController {

    private final IMomentService momentService;
    private final ILikeService likeService;
    private final ICollectService collectService;

    private static final String RESOURCE_DOWNLOAD_PREFIX = "/resource/oss/download/";

    /**
     * 分页时间线（公开可读，也可按需加登录）。
     */
    @GetMapping("/feed")
    public R<Page<MomentVo>> feed(
        @RequestParam(defaultValue = "1") @Min(1) long pageNum,
        @RequestParam(defaultValue = "10") @Min(1) @Max(50) long pageSize) {
        Page<Moment> page = momentService.feed(pageNum, pageSize);
        Page<MomentVo> out = new Page<MomentVo>(page.getCurrent(), page.getSize(), page.getTotal())
            .setRecords(MapstructUtils.convert(page.getRecords(), MomentVo.class));
        // 用 ossId 映射到资源服务下载地址，便于前端直接展示
        if (out.getRecords() != null) {
            for (MomentVo vo : out.getRecords()) {
                if (vo == null) continue;
                String ossIds = vo.getMediaOssIds();
                if (StringUtils.isBlank(ossIds)) continue;
                vo.setMediaUrls(buildDownloadUrlsJson(ossIds));
            }
            enrichInteractionBatch(out.getRecords());
        }
        return R.ok(out);
    }

    /**
     * 动态详情。
     */
    @GetMapping("/{id}")
    public R<MomentVo> detail(@PathVariable Long id) {
        MomentVo vo = MapstructUtils.convert(momentService.getVisible(id), MomentVo.class);
        if (vo != null && StringUtils.isNotBlank(vo.getMediaOssIds())) {
            vo.setMediaUrls(buildDownloadUrlsJson(vo.getMediaOssIds()));
        }
        enrichInteraction(vo);
        return R.ok(vo);
    }

    /**
     * 发布动态。
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> publish(@RequestBody MomentBo body) {
        return R.ok(momentService.publish(LoginHelper.getUserId(), MapstructUtils.convert(body, Moment.class)));
    }

    private static String buildDownloadUrlsJson(String mediaOssIds) {
        // 允许两种输入：
        // - JSON 数组字符串：["1","2"]
        // - 逗号分隔：1,2
        String s = mediaOssIds.trim();
        if (s.startsWith("[") && s.endsWith("]")) {
            // 尝试将每个元素转成 /resource/oss/download/{id}
            // 这里不做严格 JSON 解析，避免引入额外依赖；按最常见格式替换即可
            String inner = s.substring(1, s.length() - 1).trim();
            if (inner.isEmpty()) return "[]";
            String[] parts = inner.split(",");
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            boolean first = true;
            for (String p : parts) {
                String id = p.trim();
                if (id.startsWith("\"") && id.endsWith("\"") && id.length() >= 2) {
                    id = id.substring(1, id.length() - 1);
                }
                if (id.isEmpty()) continue;
                if (!first) sb.append(',');
                first = false;
                sb.append('"').append(RESOURCE_DOWNLOAD_PREFIX).append(id).append('"');
            }
            sb.append(']');
            return sb.toString();
        }
        String[] ids = s.split(",");
        StringBuilder sb = new StringBuilder();
        sb.append('[');
        boolean first = true;
        for (String raw : ids) {
            String id = raw.trim();
            if (id.isEmpty()) continue;
            if (!first) sb.append(',');
            first = false;
            sb.append('"').append(RESOURCE_DOWNLOAD_PREFIX).append(id).append('"');
        }
        sb.append(']');
        return sb.toString();
    }

    private void enrichInteraction(MomentVo vo) {
        if (vo == null || vo.getId() == null) {
            return;
        }
        if (!LoginHelper.isLogin()) {
            vo.setLikedMe(false);
            vo.setCollectedMe(false);
            return;
        }
        Long uid = LoginHelper.getUserId();
        if (uid == null || uid <= 0) {
            vo.setLikedMe(false);
            vo.setCollectedMe(false);
            return;
        }
        vo.setLikedMe(likeService.hasLiked(uid, SocialTargetType.LIKE_MOMENT, vo.getId()));
        vo.setCollectedMe(collectService.listCollectedMomentIds(uid, List.of(vo.getId())).contains(vo.getId()));
    }

    private void enrichInteractionBatch(List<MomentVo> records) {
        if (records == null || records.isEmpty()) {
            return;
        }
        if (!LoginHelper.isLogin()) {
            for (MomentVo vo : records) {
                if (vo != null) {
                    vo.setLikedMe(false);
                    vo.setCollectedMe(false);
                }
            }
            return;
        }
        Long uid = LoginHelper.getUserId();
        if (uid == null || uid <= 0) {
            for (MomentVo vo : records) {
                if (vo != null) {
                    vo.setLikedMe(false);
                    vo.setCollectedMe(false);
                }
            }
            return;
        }
        List<Long> ids = records.stream()
            .filter(Objects::nonNull)
            .map(MomentVo::getId)
            .filter(Objects::nonNull)
            .distinct()
            .collect(Collectors.toList());
        if (ids.isEmpty()) {
            return;
        }
        Set<Long> liked = likeService.listLikedMomentIds(uid, ids);
        Set<Long> collected = collectService.listCollectedMomentIds(uid, ids);
        for (MomentVo vo : records) {
            if (vo == null || vo.getId() == null) {
                continue;
            }
            vo.setLikedMe(liked.contains(vo.getId()));
            vo.setCollectedMe(collected.contains(vo.getId()));
        }
    }
}
