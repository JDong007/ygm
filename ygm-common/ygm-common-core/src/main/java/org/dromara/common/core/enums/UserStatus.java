package org.dromara.common.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户状态
 *
 * @author ygm
 */
@Getter
@AllArgsConstructor
public enum UserStatus {
    /**
     * 待认证
     */
    WAIT_AUTH("0", "待认证"),
    /**
     * 正常
     */
    OK("1", "正常"),
    /**
     * 冻结
     */
    DISABLE("2", "冻结"),
    /**
     * 注销
     */
    DELETED("3", "注销");

    private final String code;
    private final String info;

}
