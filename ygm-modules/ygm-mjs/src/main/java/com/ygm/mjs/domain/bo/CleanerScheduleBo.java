package com.ygm.mjs.domain.bo;

import com.ygm.mjs.domain.CleanerSchedule;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.util.Date;
import java.time.LocalTime;

/**
 * 喵洁士周排班 {@code ygm_cleaner_schedule} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = CleanerSchedule.class, reverseConvertGenerate = false)
public class CleanerScheduleBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotNull(message = "cleanerId不能为空", groups = {AddGroup.class, EditGroup.class})
    private Long cleanerId;

    private Integer weekDay;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer maxOrders;
    private Integer isAvailable;
    private Date createdAt;
    private Date updatedAt;
}

