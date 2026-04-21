package com.ygm.common.translation.core.impl;

import cn.hutool.core.convert.Convert;
import com.ygm.user.api.RemoteUserService;
import com.ygm.common.core.constant.CacheNames;
import com.ygm.common.core.utils.StringUtils;
import com.ygm.common.redis.utils.CacheUtils;
import com.ygm.common.translation.annotation.TranslationType;
import com.ygm.common.translation.constant.TransConstant;
import com.ygm.common.translation.core.TranslationInterface;
import lombok.AllArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;

/**
 * 用户名翻译实现
 *
 * @author Lion Li
 */
@AllArgsConstructor
@TranslationType(type = TransConstant.USER_ID_TO_NAME)
public class UserNameTranslationImpl implements TranslationInterface<String> {

    @DubboReference
    private RemoteUserService remoteUserService;

    @Override
    public String translation(Object key, String other) {
        Long userId = Convert.toLong(key);
        String username = CacheUtils.get(CacheNames.SYS_USER_NAME, userId);
        if (StringUtils.isNotBlank(username)) {
            return username;
        }
        return remoteUserService.selectUserNameById(userId);
    }
}
