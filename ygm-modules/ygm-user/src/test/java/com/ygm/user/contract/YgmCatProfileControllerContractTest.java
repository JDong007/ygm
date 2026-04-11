package com.ygm.user.contract;

import cn.dev33.satoken.stp.StpUtil;
import com.atlassian.oai.validator.model.Request;
import com.ygm.contract.openapi.OpenApiContractAssertions;
import com.ygm.user.controller.YgmCatProfileController;
import com.ygm.user.domain.YgmCatProfile;
import com.ygm.user.mapper.UserMapper;
import com.ygm.user.mapper.YgmCatProfileMapper;
import com.ygm.user.mapper.YgmUserAddressMapper;
import com.ygm.user.service.IUserService;
import com.ygm.user.service.IYgmCatProfileService;
import org.dromara.common.satoken.utils.LoginHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 猫档案相关路径与 {@code openapi-app-cat-care.yaml} 对齐。
 */
@Tag("dev")
@WebMvcTest(controllers = YgmCatProfileController.class)
class YgmCatProfileControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    /** WebMvcTest 仍会装配 Dubbo 暴露的 RemoteUserServiceImpl，需满足其构造依赖 */
    @MockBean
    private IUserService userService;
    @MockBean
    private UserMapper userMapper;
    @MockBean
    private YgmCatProfileMapper ygmCatProfileMapper;
    @MockBean
    private YgmUserAddressMapper ygmUserAddressMapper;

    @MockBean
    private IYgmCatProfileService catProfileService;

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
    void listReturns200Envelope() throws Exception {
        when(catProfileService.listMine(10001L)).thenReturn(List.of());

        MvcResult result = mockMvc.perform(get("/cat-profiles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data").isArray())
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(result.getRequest()),
            Request.Method.GET,
            result.getResponse().getStatus(),
            result.getResponse().getContentType(),
            result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void getByIdReturns200Envelope() throws Exception {
        YgmCatProfile p = new YgmCatProfile();
        p.setId(9L);
        p.setCatName("mimi");
        when(catProfileService.getMine(10001L, 9L)).thenReturn(p);

        MvcResult result = mockMvc.perform(get("/cat-profiles/9"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.id").value(9))
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(result.getRequest()),
            Request.Method.GET,
            result.getResponse().getStatus(),
            result.getResponse().getContentType(),
            result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void snapshotsReturns200Envelope() throws Exception {
        when(catProfileService.listCatInfoSnapshots(10001L)).thenReturn(List.of());

        MvcResult result = mockMvc.perform(get("/cat-profiles/snapshots"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data").isArray())
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(result.getRequest()),
            Request.Method.GET,
            result.getResponse().getStatus(),
            result.getResponse().getContentType(),
            result.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
