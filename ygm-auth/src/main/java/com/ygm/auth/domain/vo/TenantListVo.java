package com.ygm.auth.domain.vo;

import lombok.Data;

/**
 * 租户列表
 *
 * @author zhujie
 */
@Data
public class TenantListVo {



    /**
     * 企业名称
     */
    private String companyName;

    /**
     * 域名
     */
    private String domain;

}
