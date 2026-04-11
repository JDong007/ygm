package com.ygm.order.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.order.client.YgmCleanerClient;
import com.ygm.order.domain.YgmEvaluation;
import com.ygm.order.domain.YgmOrder;
import com.ygm.order.domain.YgmOrderRecord;
import com.ygm.order.domain.YgmOrderVideo;
import com.ygm.order.domain.dto.YgmOrderAcceptRequest;
import com.ygm.order.domain.dto.YgmOrderCreateRequest;
import com.ygm.order.domain.enums.YgmOrderStatus;
import com.ygm.order.domain.vo.CleanerBriefVo;
import com.ygm.order.mapper.YgmEvaluationMapper;
import com.ygm.order.mapper.YgmOrderMapper;
import com.ygm.order.mapper.YgmOrderRecordMapper;
import com.ygm.order.mapper.YgmOrderVideoMapper;
import com.ygm.order.service.IYgmOrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.exception.ServiceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * 订单服务实现：与 {@code ygm_order} 及相关子表、评价表协同；跨域校验喵洁士通过 {@link YgmCleanerClient}。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class YgmOrderServiceImpl implements IYgmOrderService {

    private final YgmOrderMapper orderMapper;
    private final YgmOrderRecordMapper orderRecordMapper;
    private final YgmOrderVideoMapper orderVideoMapper;
    private final YgmEvaluationMapper evaluationMapper;
    private final YgmCleanerClient cleanerClient;

    /**
     * 生成业务订单号：前缀 + 时间戳 + 随机数，避免与库 UK 冲突（高并发下可换雪花/号段）。
     */
    private static String genOrderNo() {
        return "YGM" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
            + RandomUtil.randomNumbers(4);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitOrder(Long userId, YgmOrderCreateRequest req) {
        if (!req.getServiceEndTime().isAfter(req.getServiceStartTime())) {
            throw new ServiceException("服务结束时间须晚于开始时间");
        }
        YgmOrder o = new YgmOrder();
        o.setOrderNo(genOrderNo());
        o.setOrderType(req.getOrderType());
        o.setUserId(userId);
        o.setAddressId(req.getAddressId());
        o.setCatCount(1);
        o.setCatInfo(req.getCatInfo());
        o.setServiceStartTime(req.getServiceStartTime());
        o.setServiceEndTime(req.getServiceEndTime());
        o.setServiceDays(req.getServiceDays() != null ? req.getServiceDays() : 1);
        o.setSpecialRequirements(req.getSpecialRequirements());
        o.setOriginalPrice(req.getOriginalPrice());
        o.setDiscountAmount(req.getDiscountAmount() != null ? req.getDiscountAmount() : BigDecimal.ZERO);
        o.setPayAmount(req.getPayAmount());
        o.setPayStatus(0);
        // 新单进入撮合池
        o.setStatus(YgmOrderStatus.PENDING_ASSIGN.getCode());
        o.setSettleStatus(0);
        o.setCreatedAt(LocalDateTime.now());
        o.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(o);
        return o.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public YgmOrder getOrder(Long userId, Long orderId) {
        YgmOrder o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!canTouchOrder(userId, o)) {
            throw new ServiceException("无权查看该订单");
        }
        return o;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CleanerBriefVo> listAvailableCleaners(Long userId, Long orderId, String city) {
        YgmOrder o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("仅下单用户可查看可接单喵洁士");
        }
        if (!Objects.equals(o.getStatus(), YgmOrderStatus.PENDING_ASSIGN.getCode())) {
            throw new ServiceException("订单不在待分配状态");
        }
        // 候选池：已通过审核且接单中的 profile，可选按 cleaner_area 城市过滤
        return orderMapper.selectAvailableCleaners(city);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(Long userId, Long orderId, YgmOrderAcceptRequest req) {
        YgmOrder current = orderMapper.selectById(orderId);
        if (current == null || current.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!Objects.equals(current.getStatus(), YgmOrderStatus.PENDING_ASSIGN.getCode())) {
            throw new ServiceException("订单不在待分配状态");
        }
        if (!cleanerClient.isCleanerAcceptingOrders(req.getCleanerProfileId())) {
            throw new ServiceException("喵洁士不可接单");
        }
        Long cleanerUserId = orderMapper.selectCleanerUserIdByProfileId(req.getCleanerProfileId());
        if (cleanerUserId == null || !cleanerUserId.equals(userId)) {
            throw new ServiceException("当前账号与喵洁士资料不匹配");
        }
        // 乐观条件：仅当仍为「待分配」时更新，避免并发双接
        int rows = orderMapper.update(null, Wrappers.<YgmOrder>lambdaUpdate()
            .set(YgmOrder::getMjsId, req.getCleanerProfileId())
            .set(YgmOrder::getStatus, YgmOrderStatus.PENDING_SERVICE.getCode())
            .set(YgmOrder::getAssignTime, LocalDateTime.now())
            .eq(YgmOrder::getId, orderId)
            .eq(YgmOrder::getStatus, YgmOrderStatus.PENDING_ASSIGN.getCode()));
        if (rows == 0) {
            throw new ServiceException("接单失败，订单状态已变更");
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeOrder(Long userId, Long orderId) {
        YgmOrder o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("仅下单用户可确认完成");
        }
        // 允许从待服务/服务中/待确认进入完成态，覆盖未单独拆状态机的 MVP 流程
        if (!Objects.equals(o.getStatus(), YgmOrderStatus.PENDING_SERVICE.getCode())
            && !Objects.equals(o.getStatus(), YgmOrderStatus.IN_SERVICE.getCode())
            && !Objects.equals(o.getStatus(), YgmOrderStatus.PENDING_CONFIRM.getCode())) {
            throw new ServiceException("订单状态不可完成");
        }
        o.setStatus(YgmOrderStatus.COMPLETED.getCode());
        o.setCompleteTime(LocalDateTime.now());
        o.setPayStatus(1);
        o.setUpdatedAt(LocalDateTime.now());
        orderMapper.updateById(o);
        seedEvaluationPlaceholders(o);
        log.info("订单 {} 已完成（支付占位成功）", orderId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appendRecord(Long userId, Long orderId, YgmOrderRecord record) {
        YgmOrder o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!canTouchOrder(userId, o)) {
            throw new ServiceException("无权写入服务记录");
        }
        record.setOrderId(orderId);
        record.setCreatedAt(LocalDateTime.now());
        orderRecordMapper.insert(record);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appendVideo(Long userId, Long orderId, YgmOrderVideo video) {
        YgmOrder o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!canTouchOrder(userId, o)) {
            throw new ServiceException("无权登记录像");
        }
        video.setOrderId(orderId);
        video.setAiProcessed(0);
        video.setCreatedAt(LocalDateTime.now());
        orderVideoMapper.insert(video);
    }

    /**
     * 判断用户是否为订单参与方：下单人，或已指派喵洁士对应账号。
     */
    private boolean canTouchOrder(Long userId, YgmOrder o) {
        if (o.getUserId().equals(userId)) {
            return true;
        }
        if (o.getMjsId() != null) {
            // ygm_order.mjs_id 存喵洁士 profile 主键，需反查 user_id
            Long cleanerUid = orderMapper.selectCleanerUserIdByProfileId(o.getMjsId());
            return cleanerUid != null && cleanerUid.equals(userId);
        }
        return false;
    }

    /**
     * 完成后插入双向评价占位行（待用户填写）；若已存在评价则跳过。
     */
    private void seedEvaluationPlaceholders(YgmOrder o) {
        if (o.getMjsId() == null) {
            return;
        }
        Long cleanerUserId = orderMapper.selectCleanerUserIdByProfileId(o.getMjsId());
        if (cleanerUserId == null) {
            return;
        }
        long exists = evaluationMapper.selectCount(Wrappers.<YgmEvaluation>lambdaQuery()
            .eq(YgmEvaluation::getOrderId, o.getId()));
        if (exists > 0) {
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        // evaluator_type=1：铲屎官评喵洁士
        YgmEvaluation userToCleaner = new YgmEvaluation();
        userToCleaner.setOrderId(o.getId());
        userToCleaner.setEvaluatorId(o.getUserId());
        userToCleaner.setEvaluateeId(cleanerUserId);
        userToCleaner.setEvaluatorType(1);
        userToCleaner.setOverallRating(new BigDecimal("5.0"));
        userToCleaner.setContent("待评价");
        userToCleaner.setIsAnonymous(0);
        userToCleaner.setCreatedAt(now);
        userToCleaner.setUpdatedAt(now);
        evaluationMapper.insert(userToCleaner);

        // evaluator_type=2：喵洁士评铲屎官
        YgmEvaluation cleanerToUser = new YgmEvaluation();
        cleanerToUser.setOrderId(o.getId());
        cleanerToUser.setEvaluatorId(cleanerUserId);
        cleanerToUser.setEvaluateeId(o.getUserId());
        cleanerToUser.setEvaluatorType(2);
        cleanerToUser.setOverallRating(new BigDecimal("5.0"));
        cleanerToUser.setContent("待评价");
        cleanerToUser.setIsAnonymous(0);
        cleanerToUser.setCreatedAt(now);
        cleanerToUser.setUpdatedAt(now);
        evaluationMapper.insert(cleanerToUser);
    }
}
