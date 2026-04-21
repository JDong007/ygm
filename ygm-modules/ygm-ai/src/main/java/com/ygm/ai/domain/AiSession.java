package com.ygm.ai.domain;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * {@code ygm_ai_session}
 */
@Data
@TableName("ygm_ai_session")
public class AiSession implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId("id")
    private String id;
    private Long userId;
    private Long catId;
    /** 1问答 2症状自查 3饮食 4选品 5紧急 */
    private Integer consultType;
    private Date createdAt;
    private Date updatedAt;
}
