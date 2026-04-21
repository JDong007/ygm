package com.ygm.social.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

@Data
public class TnrActivityVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long feedingPointId;
    private String title;
    private String description;
    private Date startTime;
    private Date endTime;
    private Integer maxParticipants;
    private Integer status;
}
