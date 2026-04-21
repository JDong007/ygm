package com.ygm.ai.service.impl;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.ai.constants.AiBizConfigKeys;
import com.ygm.ai.domain.AiMessage;
import com.ygm.ai.domain.AiSession;
import com.ygm.ai.domain.SysConfigRow;
import com.ygm.ai.domain.dto.AssistantMessageRequest;
import com.ygm.ai.domain.dto.AssistantSessionCreateRequest;
import com.ygm.ai.domain.vo.AssistantChatResultVo;
import com.ygm.ai.mapper.AiMessageMapper;
import com.ygm.ai.mapper.AiSessionMapper;
import com.ygm.ai.mapper.SysConfigRowMapper;
import com.ygm.ai.service.ICatAssistantService;
import com.ygm.common.core.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 基于 Spring AI {@link ChatModel} 的咨询实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CatAssistantServiceImpl implements ICatAssistantService {

    private static final String DISCLAIMER = "以上内容仅供日常护理参考，不能替代执业兽医诊断；急重症请立即就医。";

    private static final String SYSTEM_PROMPT = """
        你是「约个喵」养猫顾问助手。请用简体中文回答，可先给简短小结再分点说明，语气友善。

        严格禁止：
        - 给出任何具体药品名+剂量、处方或诊疗方案（你不是兽医）。
        - 声称可完全替代线下兽医诊断。

        若用户描述急重症（如大量出血、昏迷、抽搐、严重呼吸困难、濒死），必须明确建议立即去急诊/宠物医院，不要分析病因。
        若用户追问「吃多少药」「用什么药剂量」，必须拒绝并强调只能由兽医面诊后开具处方。

        若问题与养猫无关，礼貌说明你的职责范围是猫咪喂养与行为科普。
        """;

    private static final String[] L3_KEYWORDS = {
        "吐血", "昏迷", "抽搐", "呼吸困难", "喘不上气", "大出血", "休克", "濒死", "不省人事",
        "血便", "大面积出血"
    };
    private static final String[] L2_KEYWORDS = {
        "呕吐", "发烧", "发热", "食欲不振", "拉稀", "便血", "尿血", "精神不振", "萎靡", "不动", "黄染",
        "咳嗽", "流鼻涕", "三天", "一周", "越来越"
    };

    private final ObjectProvider<ChatModel> chatModelProvider;
    private final AiSessionMapper aiSessionMapper;
    private final AiMessageMapper aiMessageMapper;
    private final SysConfigRowMapper sysConfigRowMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createSession(Long userId, AssistantSessionCreateRequest body) {
        String id = IdUtil.simpleUUID();
        AiSession s = new AiSession();
        s.setId(id);
        s.setUserId(userId);
        if (body != null) {
            s.setCatId(body.getCatId());
            s.setConsultType(body.getConsultType() != null ? body.getConsultType() : 1);
        } else {
            s.setConsultType(1);
        }
        Date now = new Date();
        s.setCreatedAt(now);
        s.setUpdatedAt(now);
        aiSessionMapper.insert(s);
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AssistantChatResultVo chat(Long userId, String sessionId, AssistantMessageRequest body) {
        ChatModel chatModel = chatModelProvider.getIfAvailable();
        if (chatModel == null) {
            throw new ServiceException("AI 服务未就绪，请检查 DashScope API Key 配置");
        }
        AiSession session = aiSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new ServiceException("会话不存在");
        }
        if (!session.getUserId().equals(userId)) {
            throw new ServiceException("无权使用该会话");
        }
        assertDailyCap(userId);

        String userText = body.getContent().trim();
        int visitHint = resolveVisitLevel(userText);

        List<AiMessage> historyDesc = aiMessageMapper.selectList(Wrappers.<AiMessage>lambdaQuery()
            .eq(AiMessage::getSessionId, sessionId)
            .orderByDesc(AiMessage::getId)
            .last("LIMIT 20"));
        Collections.reverse(historyDesc);

        Date now = new Date();
        AiMessage userRow = new AiMessage();
        userRow.setSessionId(sessionId);
        userRow.setRole(1);
        userRow.setContent(userText);
        userRow.setVisitLevel(null);
        userRow.setCreatedAt(now);
        aiMessageMapper.insert(userRow);

        List<Message> promptMessages = new ArrayList<>();
        promptMessages.add(new SystemMessage(SYSTEM_PROMPT));
        for (AiMessage m : historyDesc) {
            if (m.getRole() != null && m.getRole() == 1) {
                promptMessages.add(new UserMessage(m.getContent()));
            } else if (m.getRole() != null && m.getRole() == 2) {
                promptMessages.add(new AssistantMessage(m.getContent()));
            }
        }
        promptMessages.add(new UserMessage(userText));

        String replyText;
        try {
            replyText = chatModel.call(new Prompt(promptMessages)).getResult().getOutput().getText();
        } catch (Exception e) {
            log.warn("assistant chat model error: {}", e.toString());
            throw new ServiceException("AI 暂时不可用，请稍后再试");
        }
        if (StrUtil.isBlank(replyText)) {
            replyText = "我暂时无法回答，请稍后再试或联系人工客服。";
        }
        replyText = sanitizeReply(replyText, userText);

        int visitLevel = Math.min(3, Math.max(1, Math.max(visitHint, refineLevelFromReply(replyText))));
        AiMessage aiRow = new AiMessage();
        aiRow.setSessionId(sessionId);
        aiRow.setRole(2);
        aiRow.setContent(replyText);
        aiRow.setVisitLevel(visitLevel);
        aiRow.setCreatedAt(new Date());
        aiMessageMapper.insert(aiRow);

        session.setUpdatedAt(new Date());
        aiSessionMapper.updateById(session);

        AssistantChatResultVo vo = new AssistantChatResultVo();
        vo.setSessionId(sessionId);
        vo.setUserMessageId(userRow.getId());
        vo.setAssistantMessageId(aiRow.getId());
        vo.setReply(replyText);
        vo.setVisitLevel(visitLevel);
        vo.setDisclaimer(DISCLAIMER);
        return vo;
    }

    private void assertDailyCap(Long userId) {
        int cap = resolveDailyCap();
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date start = cal.getTime();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        Date end = cal.getTime();
        long n = aiMessageMapper.countUserMessagesBetween(userId, start, end);
        if (n >= cap) {
            throw new ServiceException("今日猫咪助手对话次数已达上限，请明日再试或联系客服。");
        }
    }

    private int resolveDailyCap() {
        SysConfigRow row = sysConfigRowMapper.selectByConfigKey(AiBizConfigKeys.AI_ASSISTANT_DAILY_CAP);
        if (row == null || StrUtil.isBlank(row.getConfigValue())) {
            return 30;
        }
        try {
            return Math.max(1, Integer.parseInt(row.getConfigValue().trim()));
        } catch (NumberFormatException e) {
            return 30;
        }
    }

    /**
     * 1 居家 2建议就诊 3立即就医
     */
    static int resolveVisitLevel(String userContent) {
        String t = userContent.toLowerCase(Locale.ROOT);
        if (containsAny(userContent, L3_KEYWORDS) || containsAny(t, new String[]{"hemorrhage", "seizure"})) {
            return 3;
        }
        if (containsAny(userContent, L2_KEYWORDS)) {
            return 2;
        }
        return 1;
    }

    private static boolean containsAny(String text, String[] keys) {
        if (text == null) {
            return false;
        }
        for (String k : keys) {
            if (text.contains(k)) {
                return true;
            }
        }
        return false;
    }

    private static int refineLevelFromReply(String reply) {
        if (StrUtil.isBlank(reply)) {
            return 1;
        }
        if (reply.contains("立即就医") || reply.contains("急诊") || reply.contains("尽快就医")) {
            return 3;
        }
        if (reply.contains("建议就诊") || reply.contains("兽医")) {
            return 2;
        }
        return 1;
    }

    /**
     * 二次兜底：剂量/处方相关用户输入再提示就医。
     */
    private static String sanitizeReply(String reply, String userContent) {
        String u = userContent == null ? "" : userContent;
        boolean asksDosage = u.contains("毫克") || u.contains("ml") || u.contains("几片")
            || u.contains("剂量") && (u.contains("药") || u.contains("吃多少"));
        if (asksDosage && !reply.contains("兽医") && !reply.contains("就医")) {
            return reply + "\n\n（提示：具体用药剂量须由执业兽医根据检查后面诊决定，请勿自行用药。）";
        }
        return reply;
    }
}
