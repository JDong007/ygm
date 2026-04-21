package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 话题 {@code ygm_topic}
 */
@Data
@TableName("ygm_topic")
public class Topic implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private String topicName;
    private String topicIcon;
    private String description;
    private Integer isHot;
    private Integer postCount;
    private Date createdAt;
    private Date updatedAt;
}
