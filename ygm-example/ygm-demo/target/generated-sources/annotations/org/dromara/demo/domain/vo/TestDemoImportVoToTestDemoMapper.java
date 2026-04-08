package org.dromara.demo.domain.vo;

import io.github.linpeilie.AutoMapperConfig__2167;
import io.github.linpeilie.BaseMapper;
import org.dromara.demo.domain.TestDemo;
import org.dromara.demo.domain.TestDemoToTestDemoImportVoMapper;
import org.mapstruct.Mapper;

@Mapper(
    config = AutoMapperConfig__2167.class,
    uses = {TestDemoToTestDemoImportVoMapper.class},
    imports = {}
)
public interface TestDemoImportVoToTestDemoMapper extends BaseMapper<TestDemoImportVo, TestDemo> {
}
