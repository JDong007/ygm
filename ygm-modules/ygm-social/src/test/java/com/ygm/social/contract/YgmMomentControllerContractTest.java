package com.ygm.social.contract;

import com.atlassian.oai.validator.model.Request;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ygm.contract.openapi.OpenApiContractAssertions;
import com.ygm.social.controller.YgmMomentController;
import com.ygm.social.domain.YgmMoment;
import com.ygm.social.service.IYgmMomentService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * GET /moments/feed 与契约对齐（无需登录）。
 */
@Tag("dev")
@WebMvcTest(controllers = YgmMomentController.class)
class YgmMomentControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IYgmMomentService momentService;

    @Test
    void feedReturns200WithPageEnvelope() throws Exception {
        when(momentService.feed(1, 10)).thenReturn(new Page<>(1, 10));

        MvcResult result = mockMvc.perform(get("/moments/feed").param("pageNum", "1").param("pageSize", "10"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.records").isArray())
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(result.getRequest()),
            Request.Method.GET,
            result.getResponse().getStatus(),
            result.getResponse().getContentType(),
            result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
