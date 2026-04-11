package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 关注 {@code ygm_follow}；{@code follow_type}：1用户 2猫咪。
 */
@Data
@TableName("ygm_follow")
public class YgmFollow implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer followType;
    private Long targetId;
    private LocalDateTime createdAt;
}
