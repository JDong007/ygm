package com.ygm.common.ai.dashscope;

import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.dashscope.chat.MessageFormat;
import com.alibaba.cloud.ai.dashscope.common.DashScopeApiConstants;
import com.ygm.common.ai.model.CatAiScoreDimensions;
import com.ygm.common.core.exception.ServiceException;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.util.MimeType;
import org.springframework.util.MimeTypeUtils;

import java.net.URI;
import java.util.HashMap;
import java.util.List;

/**
 * 使用 Spring AI Alibaba DashScope {@link ChatModel} 对猫咪图片做多模态评分。
 */
public class DashScopeCatScoreService {

    private static final String SCORE_PROMPT = """
        你是「约个喵」平台的猫咪趣味评分助手。用户上传了一张猫咪照片（见配图），你是一位毒舌评委，请基于以下对一只猫的客观描述：生成一句幽默、犀利、一针见血的评语。

        请根据图片中的猫咪，从以下四个维度各打一个整数分数，范围60～99：
        1) appearance_score：颜值、毛色与五官观感
        2) cuteness_score：可爱度、神态表情
        3) health_score：从画面推断的健康、体态观感（非医学诊断）
        4) activity_score：活力、精神状态

        再给出 overall_score：四维度算术平均后四舍五入到整数。
        再给出 breed_hint：一句简短有趣的毒舌中文点评。

        严格要求：
        - 仅输出一个 JSON 对象，不要 markdown、不要代码围栏、不要任何其它文字。
        - 键名必须如下（英文蛇形）：
          {"appearance_score":0,"cuteness_score":0,"health_score":0,"activity_score":0,"overall_score":0,"breed_hint":""}
        - 若图片中明显不是猫或无法识别猫，四个维度与 overall 一律填 60，breed_hint 用一句话说明原因。
        """;

    private final ChatClient chatClient;
    private final String chatModelName;

    public DashScopeCatScoreService(ChatModel chatModel, String chatModelName) {
        this.chatClient = ChatClient.builder(chatModel).build();
        this.chatModelName = StrUtil.blankToDefault(chatModelName, "qwen3.6-plus");
    }

    public CatAiScoreDimensions scoreCatPhoto(String photoUrl) {
        URI imageUri;
        try {
            imageUri = URI.create(photoUrl.trim());
        } catch (Exception e) {
            throw new ServiceException("图片地址格式无效");
        }
        Media media = new Media(MimeTypeUtils.IMAGE_JPEG, imageUri);
        return scoreWithImageMedia(List.of(media));
    }

    /**
     * 使用本地图片二进制（如 App 相册上传）做多模态评分，无需公网 URL。
     */
    public CatAiScoreDimensions scoreCatPhotoBytes(byte[] imageBytes, MimeType mimeType) {
        if (imageBytes == null || imageBytes.length == 0) {
            throw new ServiceException("图片内容为空");
        }
        MimeType mt = mimeType != null ? mimeType : MimeTypeUtils.IMAGE_JPEG;
        Media media = new Media(mt, new ByteArrayResource(imageBytes));
        return scoreWithImageMedia(List.of(media));
    }

    private CatAiScoreDimensions scoreWithImageMedia(List<Media> mediaList) {
        HashMap<String, Object> meta = new HashMap<>(2);
        UserMessage message = UserMessage.builder()
            .text(SCORE_PROMPT)
            .media(mediaList)
            .metadata(meta)
            .build();
        message.getMetadata().put(DashScopeApiConstants.MESSAGE_FORMAT, MessageFormat.IMAGE);

        DashScopeChatOptions options = DashScopeChatOptions.builder()
            .withModel(chatModelName)
            .withMultiModel(true)
            .build();

        ChatResponse response = chatClient
            .prompt(new Prompt(message, options))
            .call()
            .chatResponse();

        String text = response.getResult().getOutput().getText();
        if (StrUtil.isBlank(text)) {
            throw new ServiceException("模型未返回评分文本");
        }
        return parseDimensions(text);
    }

    private static CatAiScoreDimensions parseDimensions(String assistantText) {
        String json = extractJsonObject(assistantText);
        JSONObject o = JSONUtil.parseObj(json);

        int appearance = clampDimension(o.getInt("appearance_score", -1));
        int cuteness = clampDimension(o.getInt("cuteness_score", -1));
        int health = clampDimension(o.getInt("health_score", -1));
        int activity = clampDimension(o.getInt("activity_score", -1));
        int overallRaw = o.getInt("overall_score", -1);
        String hint = StrUtil.nullToDefault(o.getStr("breed_hint"), "").trim();
        if (StrUtil.isBlank(hint)) {
            hint = StrUtil.nullToDefault(o.getStr("breedRankHint"), "").trim();
        }
        if (StrUtil.isBlank(hint)) {
            hint = "AI：这只喵很有个性，继续保持～";
        }

        if (appearance < 0 || cuteness < 0 || health < 0 || activity < 0) {
            throw new ServiceException("模型返回的分数字段不完整");
        }

        int overall = overallRaw >= 0 ? clampDimension(overallRaw) :
            (int) Math.round((appearance + cuteness + health + activity) / 4.0);

        return new CatAiScoreDimensions(appearance, cuteness, health, activity, overall, hint);
    }

    private static String extractJsonObject(String text) {
        String t = StrUtil.trim(text);
        if (StrUtil.isBlank(t)) {
            throw new ServiceException("模型输出为空");
        }
        t = ReUtil.replaceAll(t, "(?is)```(?:json)?\\s*", "");
        t = ReUtil.replaceAll(t, "(?is)```\\s*$", "");
        t = StrUtil.trim(t);
        int start = t.indexOf('{');
        int end = t.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new ServiceException("模型输出中未找到 JSON");
        }
        return t.substring(start, end + 1);
    }

    private static int clampDimension(int v) {
        if (v < 0) {
            return -1;
        }
        return Math.max(60, Math.min(99, v));
    }
}
