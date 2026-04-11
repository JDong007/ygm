package com.ygm.ai.contract;

import cn.dev33.satoken.stp.StpUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ygm.contract.openapi.OpenApiContractAssertions;
import com.ygm.ai.controller.YgmCatScoreController;
import com.ygm.ai.domain.YgmAiScore;
import com.ygm.ai.domain.dto.YgmScoreRequest;
import com.ygm.ai.service.IYgmCatScoreService;
import org.dromara.common.satoken.utils.LoginHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * POST /cat-score/score 与契约对齐。
 */
@Tag("dev")
@WebMvcTest(controllers = YgmCatScoreController.class)
class YgmCatScoreControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IYgmCatScoreService catScoreService;

    private MockedStatic<LoginHelper> loginHelper;
    private MockedStatic<StpUtil> stpUtil;

    @BeforeEach
    void loginStub() {
        loginHelper = mockStatic(LoginHelper.class);
        loginHelper.when(LoginHelper::getUserId).thenReturn(10001L);
        stpUtil = mockStatic(StpUtil.class);
        stpUtil.when(StpUtil::checkLogin).thenAnswer(inv -> null);
    }

    @AfterEach
    void closeStatics() {
        stpUtil.close();
        loginHelper.close();
    }

    @Test
    void scoreReturns200WithBody() throws Exception {
        YgmAiScore saved = new YgmAiScore();
        saved.setId(7L);
        saved.setOverallScore(88);
        when(catScoreService.score(eq(10001L), any(), any())).thenReturn(saved);

        YgmScoreRequest req = new YgmScoreRequest();
        req.setPhotoUrl("https://example.com/cat.jpg");

        String reqJson = objectMapper.writeValueAsString(req);
        MvcResult result = mockMvc.perform(post("/cat-score/score")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reqJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.id").value(7))
            .andExpect(jsonPath("$.data.overallScore").value(88))
            .andReturn();
        OpenApiContractAssertions.assertPostCatScoreInteractionMatchesSpec(
            reqJson,
            result.getResponse().getStatus(),
            result.getResponse().getContentType(),
            result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
