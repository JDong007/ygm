package com.ygm.ai.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.ygm.ai.domain.dto.AssistantMessageRequest;
import com.ygm.ai.domain.dto.AssistantSessionCreateRequest;
import com.ygm.ai.domain.vo.AssistantChatResultVo;
import com.ygm.ai.service.ICatAssistantService;
import com.ygm.common.core.domain.R;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.common.web.core.BaseController;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 猫咪助手；网关 {@code /ai/**} StripPrefix=1 后为 {@code /sessions}。
 */
@Validated
@RestController
@RequestMapping("/sessions")
@RequiredArgsConstructor
public class CatAssistantController extends BaseController {

    private final ICatAssistantService catAssistantService;

    /**
     * 创建会话：POST /ai/sessions
     */
    @SaCheckLogin
    @PostMapping
    public R<String> create(@RequestBody(required = false) AssistantSessionCreateRequest body) {
        return R.ok(catAssistantService.createSession(LoginHelper.getUserId(), body));
    }

    /**
     * 发送消息：POST /ai/sessions/{sessionId}/messages
     */
    @SaCheckLogin
    @PostMapping("/{sessionId}/messages")
    public R<AssistantChatResultVo> send(@PathVariable String sessionId,
                                       @Valid @RequestBody AssistantMessageRequest body) {
        return R.ok(catAssistantService.chat(LoginHelper.getUserId(), sessionId, body));
    }
}
