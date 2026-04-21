package com.ygm.ai.domain.dto;

import lombok.Data;

/**
 * 新建猫咪助手会话
 */
@Data
public class AssistantSessionCreateRequest {

    private Long catId;
    /** 默认 1 问答 */
    private Integer consultType;
}
