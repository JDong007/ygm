package org.dromara.resource.domain.vo;

import io.github.linpeilie.AutoMapperConfig__2165;
import io.github.linpeilie.BaseMapper;
import org.dromara.resource.domain.SysOssConfig;
import org.dromara.resource.domain.SysOssConfigToSysOssConfigVoMapper;
import org.mapstruct.Mapper;

@Mapper(
    config = AutoMapperConfig__2165.class,
    uses = {SysOssConfigToSysOssConfigVoMapper.class},
    imports = {}
)
public interface SysOssConfigVoToSysOssConfigMapper extends BaseMapper<SysOssConfigVo, SysOssConfig> {
}
