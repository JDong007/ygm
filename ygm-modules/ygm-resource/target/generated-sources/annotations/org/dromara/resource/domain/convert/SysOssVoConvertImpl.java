package org.dromara.resource.domain.convert;

import javax.annotation.processing.Generated;
import org.dromara.resource.api.domain.RemoteFile;
import org.dromara.resource.domain.vo.SysOssVo;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-08T16:27:03+0800",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.6 (JetBrains s.r.o.)"
)
@Component
public class SysOssVoConvertImpl implements SysOssVoConvert {

    @Override
    public RemoteFile convert(SysOssVo arg0, RemoteFile arg1) {
        if ( arg0 == null ) {
            return arg1;
        }

        arg1.setOssId( arg0.getOssId() );
        arg1.setUrl( arg0.getUrl() );
        arg1.setOriginalName( arg0.getOriginalName() );
        arg1.setFileSuffix( arg0.getFileSuffix() );
        arg1.setExt1( arg0.getExt1() );

        return arg1;
    }

    @Override
    public RemoteFile convert(SysOssVo sysOssVo) {
        if ( sysOssVo == null ) {
            return null;
        }

        RemoteFile remoteFile = new RemoteFile();

        remoteFile.setName( sysOssVo.getFileName() );
        remoteFile.setOssId( sysOssVo.getOssId() );
        remoteFile.setUrl( sysOssVo.getUrl() );
        remoteFile.setOriginalName( sysOssVo.getOriginalName() );
        remoteFile.setFileSuffix( sysOssVo.getFileSuffix() );
        remoteFile.setExt1( sysOssVo.getExt1() );

        return remoteFile;
    }
}
