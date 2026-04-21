package com.ygm.order.service;

import com.ygm.order.domain.Order;
import com.ygm.order.domain.OrderRecord;
import com.ygm.order.domain.OrderVideo;
import com.ygm.order.domain.dto.OrderAcceptRequest;
import com.ygm.order.domain.dto.OrderAvailableCleanersRequest;
import com.ygm.order.domain.dto.OrderCreateRequest;
import com.ygm.order.domain.dto.OrderSubmitAssignedRequest;
import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import com.ygm.order.domain.dto.OrderPayPrepayRequest;
import com.ygm.order.domain.vo.OrderVo;
import com.ygm.pay.api.dto.PayPrepayResult;

import java.util.List;

/**
 * 约个喵服务订单（{@code ygm_order}）核心业务：创建、撮合查询、接单、完成及过程留痕。
 */
public interface IOrderService {

    /**
     * 创建订单并落库，初始状态为「待分配」。
     *
     * @param userId 下单用户主键
     * @param req    下单参数（时间窗、地址、金额等）
     * @return 新订单主键
     */
    Long submitOrder(Long userId, OrderCreateRequest req);

    /**
     * 不创建订单，按表单参数计算可选喵洁士列表。
     */
    List<CleanerBriefVo> listAvailableCleanersByRequest(Long userId, OrderAvailableCleanersRequest req);

    /**
     * 创建订单并直接分配给指定喵洁士（进入待服务）。
     *
     * @return 新订单主键
     */
    Long submitOrderAssigned(Long userId, OrderSubmitAssignedRequest req);

    /**
     * 查询订单详情；下单人或已接单喵洁士可查看。
     *
     * @param userId  当前用户主键
     * @param orderId 订单主键
     * @return 实体
     */
    Order getOrder(Long userId, Long orderId);

    /**
     * 订单详情 VO：含通过用户服务拉取的猫咪档案列表。
     */
    OrderVo getOrderDetailVo(Long userId, Long orderId);

    /**
     * 当前用户作为下单人可见的订单列表（未软删，按 id 倒序）。
     */
    List<OrderVo> listMyOrdersAsOwner(Long userId);

    /**
     * 待分配状态下，由下单人查看可选喵洁士列表；可选按服务城市过滤。
     *
     * @param userId  当前用户主键（须为订单 owner）
     * @param orderId 订单主键
     * @param city    可选，与 {@code ygm_cleaner_area.city} 匹配
     * @return 简要列表
     */
    List<CleanerBriefVo> listAvailableCleaners(Long userId, Long orderId, String city);

    /**
     * 待分配订单下，查看某位候选喵洁士详情（预约第三步选人间展示）。
     */
    CleanerDetailVo getAvailableCleanerDetail(Long userId, Long orderId, Long cleanerProfileId);

    /**
     * 调支付服务预下单（微信 JSAPI / 支付宝 App）。
     */
    PayPrepayResult prepayOrder(Long userId, Long orderId, OrderPayPrepayRequest req);

    /**
     * 喵洁士接单：校验身份与状态后，将订单置为「待服务」并写入 {@code mjs_id}、{@code assign_time}。
     *
     * @param userId 当前登录用户（须为 profile 对应用户）
     * @param orderId 订单主键
     * @param req     含 {@code cleanerProfileId}
     */
    void acceptOrder(Long userId, Long orderId, OrderAcceptRequest req);

    /**
     * 用户确认完成：更新状态、完成时间，并生成双向评价占位行（实付单需已支付）。
     *
     * @param userId  下单用户主键
     * @param orderId 订单主键
     */
    void completeOrder(Long userId, Long orderId);

    /**
     * 写入一条服务过程记录（铲屎官或已指派喵洁士）。
     *
     * @param userId  当前用户
     * @param orderId 订单主键
     * @param record  记录体（不含 orderId 时由实现补全）
     */
    void appendRecord(Long userId, Long orderId, OrderRecord record);

    /**
     * 登记服务录像元数据（OSS URL 等由调用方传入）。
     *
     * @param userId  当前用户
     * @param orderId 订单主键
     * @param video   录像体
     */
    void appendVideo(Long userId, Long orderId, OrderVideo video);
}
