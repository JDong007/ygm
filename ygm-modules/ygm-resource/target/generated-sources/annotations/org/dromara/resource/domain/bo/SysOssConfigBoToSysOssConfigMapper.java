package org.dromara.resource.domain.bo;

import io.github.linpeilie.AutoMapperConfig__2165;
import io.github.linpeilie.BaseMapper;
import org.dromara.resource.domain.SysOssConfig;
import org.mapstruct.Mapper;

@Mapper(
    config = AutoMapperConfig__2165.class,
    uses = {},
    imports = {}
)
public interface SysOssConfigBoToSysOssConfigMapper extends BaseMapper<SysOssConfigBo, SysOssConfig> {
}
