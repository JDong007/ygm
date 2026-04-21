package com.ygm.social.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.social.domain.Topic;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 话题 {@code ygm_topic} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = Topic.class)
public class TopicVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("话题ID")
    private Long id;

    @ExcelProperty("话题名")
    private String topicName;

    private String topicIcon;
    private String description;
    private Integer isHot;
    private Integer postCount;
    private Date createdAt;
    private Date updatedAt;
}

