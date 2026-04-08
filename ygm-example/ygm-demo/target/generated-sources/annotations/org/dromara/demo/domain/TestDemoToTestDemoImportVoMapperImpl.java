package org.dromara.demo.domain;

import javax.annotation.processing.Generated;
import org.dromara.demo.domain.vo.TestDemoImportVo;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-08T16:27:07+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.6 (JetBrains s.r.o.)"
)
@Component
public class TestDemoToTestDemoImportVoMapperImpl implements TestDemoToTestDemoImportVoMapper {

    @Override
    public TestDemoImportVo convert(TestDemo arg0) {
        if ( arg0 == null ) {
            return null;
        }

        TestDemoImportVo testDemoImportVo = new TestDemoImportVo();

        testDemoImportVo.setDeptId( arg0.getDeptId() );
        testDemoImportVo.setUserId( arg0.getUserId() );
        if ( arg0.getOrderNum() != null ) {
            testDemoImportVo.setOrderNum( arg0.getOrderNum().longValue() );
        }
        testDemoImportVo.setTestKey( arg0.getTestKey() );
        testDemoImportVo.setValue( arg0.getValue() );

        return testDemoImportVo;
    }

    @Override
    public TestDemoImportVo convert(TestDemo arg0, TestDemoImportVo arg1) {
        if ( arg0 == null ) {
            return arg1;
        }

        arg1.setDeptId( arg0.getDeptId() );
        arg1.setUserId( arg0.getUserId() );
        if ( arg0.getOrderNum() != null ) {
            arg1.setOrderNum( arg0.getOrderNum().longValue() );
        }
        else {
            arg1.setOrderNum( null );
        }
        arg1.setTestKey( arg0.getTestKey() );
        arg1.setValue( arg0.getValue() );

        return arg1;
    }
}
