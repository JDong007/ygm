package com.ygm.mjs.contract;

import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 校验仓库内 OpenAPI 契约文件可解析且包含约定路径（与 specs 单一事实源对齐）。
 */
class OpenApiContractParsesTest {

    @Test
    void openapiYamlExistsAndParses() throws Exception {
        Path spec = Path.of("").toAbsolutePath()
            .resolve("../../specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml")
            .normalize();
        assertThat(Files.exists(spec))
            .as("契约文件应位于 specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml（自 ygm-mjs 模块向上两级）")
            .isTrue();
        Object parsed = new Yaml().load(Files.newBufferedReader(spec));
        assertThat(parsed).isInstanceOf(Map.class);
        @SuppressWarnings("unchecked")
        Map<String, Object> root = (Map<String, Object>) parsed;
        assertThat(root.get("openapi")).isEqualTo("3.0.3");
        @SuppressWarnings("unchecked")
        Map<String, Object> paths = (Map<String, Object>) root.get("paths");
        assertThat(paths).containsKeys("/orders", "/moments/feed", "/cleaner-levels/thresholds", "/cat-score/score");
    }
}
