package com.ygm.ai.mapper;

import com.ygm.common.mybatis.core.mapper.BaseMapperPlus;
import com.ygm.ai.domain.SysConfigRow;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * {@code ygm_sys_config} 只读
 */
public interface SysConfigRowMapper extends BaseMapperPlus<SysConfigRow, SysConfigRow> {

    @Select("SELECT id, config_key, config_value, description, created_at, updated_at FROM ygm_sys_config WHERE config_key = #{configKey} LIMIT 1")
    SysConfigRow selectByConfigKey(@Param("configKey") String configKey);
}
