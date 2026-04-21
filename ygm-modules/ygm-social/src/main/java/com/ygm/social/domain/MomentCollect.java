package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 动态收藏关系 {@code ygm_moment_collect}；与 {@code ygm_moment.collect_count} 同步维护。
 */
@Data
@TableName("ygm_moment_collect")
public class MomentCollect implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long momentId;
    private Date createdAt;
}
