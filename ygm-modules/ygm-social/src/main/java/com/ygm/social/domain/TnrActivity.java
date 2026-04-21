package com.ygm.social.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * {@code ygm_tnr_activity}
 */
@Data
@TableName("ygm_tnr_activity")
public class TnrActivity implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    private Long feedingPointId;
    private String title;
    private String description;
    private Date startTime;
    private Date endTime;
    private Integer maxParticipants;
    private Integer status;
    private Date createdAt;
    private Date updatedAt;
}
