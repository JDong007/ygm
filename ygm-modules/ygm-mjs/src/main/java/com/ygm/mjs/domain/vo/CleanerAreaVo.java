package com.ygm.mjs.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.mjs.domain.CleanerArea;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 喵洁士服务区域 {@code ygm_cleaner_area} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = CleanerArea.class)
public class CleanerAreaVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("区域ID")
    private Long id;

    private Long cleanerId;
    private String province;
    private String city;
    private String district;
    private String street;
    private BigDecimal centerLongitude;
    private BigDecimal centerLatitude;
    private Integer serviceRadius;
    private Date createdAt;
    private Date updatedAt;
}

