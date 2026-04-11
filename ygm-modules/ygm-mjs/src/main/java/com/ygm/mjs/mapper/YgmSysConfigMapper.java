package com.ygm.mjs.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ygm.mjs.domain.YgmSysConfig;
import org.apache.ibatis.annotations.Param;

/**
 * 系统配置 Mapper；{@link #selectByConfigKey(String)} 为自定义查询。
 */
public interface YgmSysConfigMapper extends BaseMapper<YgmSysConfig> {

    /**
     * 按唯一业务键查询一行配置。
     *
     * @param configKey 如 {@code mjs_level_thresholds}
     */
    YgmSysConfig selectByConfigKey(@Param("configKey") String configKey);
}
