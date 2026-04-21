package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * {@code ygm_lost_cat}
 */
@Data
@TableName("ygm_lost_cat")
public class LostCat implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String title;
    private String description;
    /** JSON 数组字符串：图片 URL 或 ossId */
    private String photos;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal rewardAmount;
    /** 0寻找中 1已找回 2已放弃 */
    private Integer status;
    private Long winnerClueId;
    private Date createdAt;
    private Date updatedAt;
    private Date deletedAt;
}
