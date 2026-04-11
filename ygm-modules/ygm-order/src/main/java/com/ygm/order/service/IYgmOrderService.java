package com.ygm.order.service;

import com.ygm.order.domain.YgmOrder;
import com.ygm.order.domain.YgmOrderRecord;
import com.ygm.order.domain.YgmOrderVideo;
import com.ygm.order.domain.dto.YgmOrderAcceptRequest;
import com.ygm.order.domain.dto.YgmOrderCreateRequest;
import com.ygm.order.domain.vo.CleanerBriefVo;

import java.util.List;

/**
 * 约个喵服务订单（{@code ygm_order}）核心业务：创建、撮合查询、接单、完成及过程留痕。
 */
public interface IYgmOrderService {

    /**
     * 创建订单并落库，初始状态为「待分配」。
     *
     * @param userId 下单用户主键
     * @param req    下单参数（时间窗、地址、金额等）
     * @return 新订单主键
     */
    Long submitOrder(Long userId, YgmOrderCreateRequest req);

    /**
     * 查询订单详情；下单人或已接单喵洁士可查看。
     *
     * @param userId  当前用户主键
     * @param orderId 订单主键
     * @return 实体
     */
    YgmOrder getOrder(Long userId, Long orderId);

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
     * 喵洁士接单：校验身份与状态后，将订单置为「待服务」并写入 {@code mjs_id}、{@code assign_time}。
     *
     * @param userId 当前登录用户（须为 profile 对应用户）
     * @param orderId 订单主键
     * @param req     含 {@code cleanerProfileId}
     */
    void acceptOrder(Long userId, Long orderId, YgmOrderAcceptRequest req);

    /**
     * 用户确认完成：更新状态、完成时间、支付占位，并生成双向评价占位行。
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
    void appendRecord(Long userId, Long orderId, YgmOrderRecord record);

    /**
     * 登记服务录像元数据（OSS URL 等由调用方传入）。
     *
     * @param userId  当前用户
     * @param orderId 订单主键
     * @param video   录像体
     */
    void appendVideo(Long userId, Long orderId, YgmOrderVideo video);
}
