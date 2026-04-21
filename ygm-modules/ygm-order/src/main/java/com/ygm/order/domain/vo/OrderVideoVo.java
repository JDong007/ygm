package com.ygm.order.domain.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import com.ygm.order.domain.OrderVideo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 服务录像元数据 {@code ygm_order_video} VO
 */
@Data
@ExcelIgnoreUnannotated
@AutoMapper(target = OrderVideo.class)
public class OrderVideoVo implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty("录像ID")
    private Long id;

    private Long orderId;

    @ExcelProperty("视频URL")
    private String videoUrl;

    private Date startTime;
    private Date endTime;
    private Integer duration;
    private Long fileSize;
    private Date expireAt;
    private Integer aiProcessed;
    private Date createdAt;
}

