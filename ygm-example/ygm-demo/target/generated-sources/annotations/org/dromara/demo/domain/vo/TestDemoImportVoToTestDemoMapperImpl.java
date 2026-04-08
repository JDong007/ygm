package org.dromara.demo.domain.vo;

import javax.annotation.processing.Generated;
import org.dromara.demo.domain.TestDemo;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-08T16:27:07+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.6 (JetBrains s.r.o.)"
)
@Component
public class TestDemoImportVoToTestDemoMapperImpl implements TestDemoImportVoToTestDemoMapper {

    @Override
    public TestDemo convert(TestDemoImportVo arg0) {
        if ( arg0 == null ) {
            return null;
        }

        TestDemo testDemo = new TestDemo();

        testDemo.setDeptId( arg0.getDeptId() );
        testDemo.setUserId( arg0.getUserId() );
        if ( arg0.getOrderNum() != null ) {
            testDemo.setOrderNum( arg0.getOrderNum().intValue() );
        }
        testDemo.setTestKey( arg0.getTestKey() );
        testDemo.setValue( arg0.getValue() );

        return testDemo;
    }

    @Override
    public TestDemo convert(TestDemoImportVo arg0, TestDemo arg1) {
        if ( arg0 == null ) {
            return arg1;
        }

        arg1.setDeptId( arg0.getDeptId() );
        arg1.setUserId( arg0.getUserId() );
        if ( arg0.getOrderNum() != null ) {
            arg1.setOrderNum( arg0.getOrderNum().intValue() );
        }
        else {
            arg1.setOrderNum( null );
        }
        arg1.setTestKey( arg0.getTestKey() );
        arg1.setValue( arg0.getValue() );

        return arg1;
    }
}
