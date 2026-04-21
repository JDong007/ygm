package com.ygm.ai.service;

import com.ygm.ai.domain.dto.AssistantMessageRequest;
import com.ygm.ai.domain.dto.AssistantSessionCreateRequest;
import com.ygm.ai.domain.vo.AssistantChatResultVo;

/**
 * 猫咪助手多轮咨询
 */
public interface ICatAssistantService {

    /**
     * 创建会话，返回会话 ID（即 {@code ygm_ai_session.id}）。
     */
    String createSession(Long userId, AssistantSessionCreateRequest body);

    /**
     * 发送一条用户消息并生成 AI 回复。
     */
    AssistantChatResultVo chat(Long userId, String sessionId, AssistantMessageRequest body);
}
