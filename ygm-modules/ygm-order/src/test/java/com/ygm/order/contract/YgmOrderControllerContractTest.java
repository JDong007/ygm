package com.ygm.order.contract;

import cn.dev33.satoken.stp.StpUtil;
import com.atlassian.oai.validator.model.Request;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ygm.contract.openapi.OpenApiContractAssertions;
import com.ygm.order.controller.YgmOrderController;
import com.ygm.order.domain.YgmOrder;
import com.ygm.order.domain.dto.YgmOrderAcceptRequest;
import com.ygm.order.domain.dto.YgmOrderCreateRequest;
import com.ygm.order.service.IYgmOrderService;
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

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 订单控制器 HTTP 契约（配合 openapi-app-cat-care.yaml）。
 */
@Tag("dev")
@WebMvcTest(controllers = YgmOrderController.class)
class YgmOrderControllerContractTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private IYgmOrderService orderService;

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
    void createOrderReturns200WithDataId() throws Exception {
        when(orderService.submitOrder(eq(10001L), any())).thenReturn(42L);
        YgmOrderCreateRequest body = new YgmOrderCreateRequest();
        body.setOrderType(1);
        body.setAddressId(9L);
        body.setServiceStartTime(LocalDateTime.now().plusDays(1));
        body.setServiceEndTime(LocalDateTime.now().plusDays(1).plusHours(2));
        body.setOriginalPrice(new BigDecimal("99.00"));
        body.setPayAmount(new BigDecimal("99.00"));

        String reqJson = objectMapper.writeValueAsString(body);
        MvcResult created = mockMvc.perform(post("/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reqJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data").value(42))
            .andReturn();
        OpenApiContractAssertions.assertPostOrdersInteractionMatchesSpec(
            reqJson,
            created.getResponse().getStatus(),
            created.getResponse().getContentType(),
            created.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void getOrderReturns200Envelope() throws Exception {
        YgmOrder o = new YgmOrder();
        o.setId(1L);
        o.setUserId(10001L);
        when(orderService.getOrder(10001L, 1L)).thenReturn(o);

        MvcResult detail = mockMvc.perform(get("/orders/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data.id").value(1))
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(detail.getRequest()),
            Request.Method.GET,
            detail.getResponse().getStatus(),
            detail.getResponse().getContentType(),
            detail.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void availableCleanersReturns200Envelope() throws Exception {
        when(orderService.listAvailableCleaners(eq(10001L), eq(1L), isNull())).thenReturn(List.of());

        MvcResult r = mockMvc.perform(get("/orders/1/available-cleaners"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andExpect(jsonPath("$.data").isArray())
            .andReturn();
        OpenApiContractAssertions.assertResponseMatchesSpec(
            OpenApiContractAssertions.pathForContract(r.getRequest()),
            Request.Method.GET,
            r.getResponse().getStatus(),
            r.getResponse().getContentType(),
            r.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void acceptReturns200Envelope() throws Exception {
        doNothing().when(orderService).acceptOrder(eq(10001L), eq(1L), any(YgmOrderAcceptRequest.class));
        YgmOrderAcceptRequest body = new YgmOrderAcceptRequest();
        body.setCleanerProfileId(50L);
        String reqJson = objectMapper.writeValueAsString(body);
        MvcResult m = mockMvc.perform(post("/orders/1/accept")
                .contentType(MediaType.APPLICATION_JSON)
                .content(reqJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andReturn();
        OpenApiContractAssertions.assertPostOrderAcceptInteractionMatchesSpec(
            1L,
            reqJson,
            m.getResponse().getStatus(),
            m.getResponse().getContentType(),
            m.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }

    @Test
    void completeReturns200Envelope() throws Exception {
        doNothing().when(orderService).completeOrder(eq(10001L), eq(1L));

        MvcResult m = mockMvc.perform(post("/orders/1/complete"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.code").value(200))
            .andReturn();
        OpenApiContractAssertions.assertPostOrderCompleteInteractionMatchesSpec(
            1L,
            m.getResponse().getStatus(),
            m.getResponse().getContentType(),
            m.getResponse().getContentAsString(StandardCharsets.UTF_8));
    }
}
