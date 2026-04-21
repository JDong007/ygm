package com.ygm.pay.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * {@code ygm_pay_record}
 */
@Data
@TableName("ygm_pay_record")
public class PayRecord implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String orderNo;
    private String outTradeNo;
    /** 1 微信 2 支付宝 */
    private Integer payChannel;
    private BigDecimal amount;
    /** 0 待支付 1 成功 2 关闭 */
    private Integer status;
    private String thirdTradeNo;
    private Date createdAt;
    private Date updatedAt;
}
