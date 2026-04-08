package org.dromara.resource.domain.bo;

import io.github.linpeilie.AutoMapperConfig__2165;
import io.github.linpeilie.BaseMapper;
import org.dromara.resource.domain.SysOss;
import org.mapstruct.Mapper;

@Mapper(
    config = AutoMapperConfig__2165.class,
    uses = {},
    imports = {}
)
public interface SysOssBoToSysOssMapper extends BaseMapper<SysOssBo, SysOss> {
}
