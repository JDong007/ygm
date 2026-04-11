package com.ygm.mjs.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 喵洁士周排班 {@code ygm_cleaner_schedule}；{@code week_day} 与库约定一致（如 1–7）。
 */
@Data
@TableName("ygm_cleaner_schedule")
public class YgmCleanerSchedule implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    /** {@code ygm_cleaner_profile.id} */
    private Long cleanerId;
    private Integer weekDay;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxOrders;
    private Integer isAvailable;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
