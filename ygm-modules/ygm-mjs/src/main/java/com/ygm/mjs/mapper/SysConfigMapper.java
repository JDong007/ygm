package com.ygm.mjs.mapper;

import com.ygm.common.mybatis.core.mapper.BaseMapperPlus;
import com.ygm.mjs.domain.SysConfig;
import com.ygm.mjs.domain.vo.SysConfigVo;
import org.apache.ibatis.annotations.Param;

/**
 * 系统配置 Mapper；{@link #selectByConfigKey(String)} 为自定义查询。
 */
public interface SysConfigMapper extends BaseMapperPlus<SysConfig, SysConfigVo> {

    /**
     * 按唯一业务键查询一行配置。
     *
     * @param configKey 如 {@code mjs_level_thresholds}
     */
    SysConfig selectByConfigKey(@Param("configKey") String configKey);
}
