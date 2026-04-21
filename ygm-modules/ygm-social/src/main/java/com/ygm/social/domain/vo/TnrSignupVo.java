package com.ygm.social.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class TnrSignupVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long activityId;
    private Integer status;
    private Date createdAt;
    /** 方便列表展示 */
    private String activityTitle;
}
