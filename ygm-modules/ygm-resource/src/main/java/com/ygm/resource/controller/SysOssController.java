package com.ygm.resource.controller;


import com.ygm.common.core.domain.R;
import com.ygm.common.web.core.BaseController;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboReference;
import org.dromara.resource.api.RemoteFileService;
import org.dromara.resource.api.domain.RemoteFile;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

/**
 * 文件上传 控制层
 *
 * @author Lion Li
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/oss")
public class SysOssController extends BaseController {

    @DubboReference(timeout = 10000)
    private RemoteFileService remoteFileService;


    /**
     * 上传OSS对象存储
     *
     * @param file 文件
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public R<RemoteFile> upload(@RequestPart("file") MultipartFile file) {
        try {
            RemoteFile remoteFile = remoteFileService.upload(file.getName(), file.getOriginalFilename(),
                file.getContentType(), file.getBytes());
            return R.ok(remoteFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 查询对象存储配置列表
     */
    @GetMapping("/list/{ossIds}")
    public R<List<RemoteFile>> list(@PathVariable String ossIds) {
        return R.ok(remoteFileService.selectByIds(ossIds));
    }

}
