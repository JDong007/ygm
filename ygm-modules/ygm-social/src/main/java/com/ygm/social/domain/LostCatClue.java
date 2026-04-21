package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * {@code ygm_lost_cat_clue}
 */
@Data
@TableName("ygm_lost_cat_clue")
public class LostCatClue implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long lostCatId;
    private Long userId;
    private String content;
    /** JSON 数组字符串 */
    private String photos;
    private Integer rewardPaid;
    /** 0待确认 1有效 2无效 */
    private Integer status;
    private Date createdAt;
}
