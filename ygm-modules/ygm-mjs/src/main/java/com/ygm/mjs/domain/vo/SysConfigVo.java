package com.ygm.mjs.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.mjs.domain.SysConfig;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 系统键值配置 {@code ygm_sys_config} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = SysConfig.class)
public class SysConfigVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("配置ID")
    private Long id;

    @ExcelProperty("配置Key")
    private String configKey;

    private String configValue;
    private String description;
    private Date createdAt;
    private Date updatedAt;
}

