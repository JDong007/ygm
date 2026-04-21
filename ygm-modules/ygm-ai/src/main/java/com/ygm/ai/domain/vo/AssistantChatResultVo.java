package com.ygm.ai.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class AssistantChatResultVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String sessionId;
    private Long userMessageId;
    private Long assistantMessageId;
    private String reply;
    /** 本答复对应的就医提示级别：1居家 2建议就诊 3立即就医 */
    private Integer visitLevel;
    private String disclaimer;
}
