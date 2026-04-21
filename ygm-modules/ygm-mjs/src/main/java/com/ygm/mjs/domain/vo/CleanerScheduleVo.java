package com.ygm.mjs.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.mjs.domain.CleanerSchedule;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;
import java.time.LocalTime;

/**
 * 喵洁士周排班 {@code ygm_cleaner_schedule} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = CleanerSchedule.class)
public class CleanerScheduleVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("排班ID")
    private Long id;

    private Long cleanerId;
    private Integer weekDay;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxOrders;
    private Integer isAvailable;
    private Date createdAt;
    private Date updatedAt;
}

