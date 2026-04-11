package com.ygm.mjs.contract;

import com.atlassian.oai.validator.model.Request;
import com.ygm.contract.openapi.OpenApiContractAssertions;
import com.ygm.mjs.controller.YgmCleanerLevelController;
import com.ygm.mjs.mapper.YgmSysConfigMapper;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * GET /cleaner-levels/thresholds 与契约 {@code openapi-app-cat-care.yaml} 对齐。
 */
@Tag("dev")
@WebMvcTest(controllers = YgmCleanerLevelController.class)
class YgmCleanerLevelControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private YgmSysConfigMapper sysConfigMapper;

    @Test
    void thresholdsReturns200Envelope() throws Exception {
        MvcResult result = mockMvc.perform(get("/cleaner-levels/thresholds"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data").isString())
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(result.getRequest()),
            Request.Method.GET,
            result.getResponse().getStatus(),
            result.getResponse().getContentType(),
            result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
