package com.ygm.common.ai.dashscope;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.image.DashScopeImageOptions;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 使用 Spring AI Alibaba {@link ImageModel}（通义万相等）生成报告分享图。
 */
public class DashScopeReportImageService {

    private static final Pattern SIZE_PATTERN = Pattern.compile("^(\\d+)\\*(\\d+)$");

    private final ImageModel imageModel;
    private final String imageModelName;
    private final int imageN;
    private final String imageStyle;
    private final String imageSize;

    public DashScopeReportImageService(
        ImageModel imageModel,
        String imageModelName,
        int imageN,
        String imageStyle,
        String imageSize) {
        this.imageModel = imageModel;
        this.imageModelName = StrUtil.blankToDefault(imageModelName, "wanx-v1");
        this.imageN = imageN > 0 ? imageN : 1;
        this.imageStyle = imageStyle;
        this.imageSize = imageSize;
    }

    /**
     * @return 生成图 URL，失败抛 {@link ServiceException}
     */
    public String generateReportImageUrl(String prompt) {
        if (StrUtil.isBlank(prompt)) {
            throw new ServiceException("文生图提示词为空");
        }

        DashScopeImageOptions.Builder opt = DashScopeImageOptions.builder()
            .withModel(imageModelName)
            .withN(imageN);
        if (StrUtil.isNotBlank(imageStyle)) {
            opt.withStyle(imageStyle);
        }
        parseSize(imageSize).ifPresent(dim -> {
            opt.withWidth(dim[0]);
            opt.withHeight(dim[1]);
        });

        ImageResponse response = imageModel.call(new ImagePrompt(prompt.trim(), opt.build()));
        if (response.getResults() == null || response.getResults().isEmpty()) {
            throw new ServiceException("文生图未返回结果");
        }
        String url = response.getResults().get(0).getOutput().getUrl();
        if (StrUtil.isBlank(url)) {
            throw new ServiceException("文生图结果缺少 URL");
        }
        return url.trim();
    }

    private static Optional<int[]> parseSize(String size) {
        if (StrUtil.isBlank(size)) {
            return Optional.empty();
        }
        Matcher m = SIZE_PATTERN.matcher(size.trim());
        if (!m.matches()) {
            return Optional.empty();
        }
        try {
            int width = Integer.parseInt(m.group(1));
            int height = Integer.parseInt(m.group(2));
            if (width > 0 && height > 0) {
                return Optional.of(new int[]{width, height});
            }
        } catch (NumberFormatException ignored) {
            /* fall through */
        }
        return Optional.empty();
    }
}
