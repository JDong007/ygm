package com.ygm.ai.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * {@code ygm_ai_message}
 */
@Data
@TableName("ygm_ai_message")
public class AiMessage implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String sessionId;
    /** 1用户 2AI */
    private Integer role;
    private String content;
    /** 1居家 2建议就诊 3立即就医（对 AI 轮次赋值） */
    private Integer visitLevel;
    private Long relatedHospitalId;
    private String relatedProductIds;
    private Date createdAt;
}
