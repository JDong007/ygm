package com.ygm.mjs.domain.bo;

import com.ygm.mjs.domain.SysConfig;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import com.ygm.common.core.validate.AddGroup;
import com.ygm.common.core.validate.EditGroup;
import com.ygm.common.mybatis.core.domain.BaseEntity;

import java.util.Date;

/**
 * 系统键值配置 {@code ygm_sys_config} BO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@AutoMapper(target = SysConfig.class, reverseConvertGenerate = false)
public class SysConfigBo extends BaseEntity {

    @NotNull(message = "id不能为空", groups = {EditGroup.class})
    private Long id;

    @NotBlank(message = "configKey不能为空", groups = {AddGroup.class, EditGroup.class})
    private String configKey;

    @NotBlank(message = "configValue不能为空", groups = {AddGroup.class, EditGroup.class})
    private String configValue;

    private String description;
    private Date createdAt;
    private Date updatedAt;
}

