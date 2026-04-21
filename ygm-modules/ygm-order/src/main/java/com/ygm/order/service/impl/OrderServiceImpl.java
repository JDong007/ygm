package com.ygm.order.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.order.domain.Evaluation;
import com.ygm.order.domain.Order;
import com.ygm.order.domain.OrderRecord;
import com.ygm.order.domain.OrderVideo;
import com.ygm.order.domain.dto.OrderAcceptRequest;
import com.ygm.order.domain.dto.OrderAvailableCleanersRequest;
import com.ygm.order.domain.dto.OrderCreateRequest;
import com.ygm.order.domain.dto.OrderSubmitAssignedRequest;
import com.ygm.order.domain.enums.OrderStatus;
import com.ygm.mjs.api.RemoteMjsService;
import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import com.ygm.order.domain.dto.OrderPayPrepayRequest;
import com.ygm.pay.api.RemotePayService;
import com.ygm.pay.api.dto.PayPrepayRequest;
import com.ygm.pay.api.dto.PayPrepayResult;
import com.ygm.order.mapper.EvaluationMapper;
import com.ygm.order.mapper.OrderMapper;
import com.ygm.order.mapper.OrderRecordMapper;
import com.ygm.order.mapper.OrderVideoMapper;
import com.ygm.order.domain.vo.OrderVo;
import com.ygm.order.service.IOrderService;
import com.ygm.order.support.OrderAddressInfoParser;
import com.ygm.order.support.OrderCatInfoParser;
import com.ygm.user.api.RemoteCatProfileService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 订单服务实现：与 {@code ygm_order} 及相关子表、评价表协同；跨域查询喵洁士通过 Dubbo。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements IOrderService {

    private final OrderMapper orderMapper;
    private final OrderRecordMapper orderRecordMapper;
    private final OrderVideoMapper orderVideoMapper;
    private final EvaluationMapper evaluationMapper;

    @DubboReference
    private RemoteMjsService remoteMjsService;

    @DubboReference
    private RemoteCatProfileService remoteCatProfileService;

    @DubboReference(timeout = 10000)
    private RemotePayService remotePayService;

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
    public Long submitOrder(Long userId, OrderCreateRequest req) {
        if (!req.getServiceEndTime().after(req.getServiceStartTime())) {
            throw new ServiceException("服务结束时间须晚于开始时间");
        }
        Order o = new Order();
        o.setOrderNo(genOrderNo());
        o.setOrderType(req.getOrderType());
        o.setUserId(userId);
        o.setAddressInfo(req.getAddressInfo());
        o.setAddressId(OrderAddressInfoParser.parseAddressId(req.getAddressInfo()));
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
        o.setStatus(OrderStatus.PENDING_ASSIGN.getCode());
        o.setSettleStatus(0);
        o.setCreatedAt(DateUtil.date());
        o.setUpdatedAt(DateUtil.date());
        orderMapper.insert(o);
        return o.getId();
    }

    @Override
    public List<CleanerBriefVo> listAvailableCleanersByRequest(Long userId, OrderAvailableCleanersRequest req) {
        if (req == null || req.getOrder() == null) {
            throw new ServiceException("缺少下单参数");
        }
        OrderCreateRequest o = req.getOrder();
        if (!o.getServiceEndTime().after(o.getServiceStartTime())) {
            throw new ServiceException("服务结束时间须晚于开始时间");
        }
        // 现阶段候选池不依赖订单明细，先复用现有查询（后续可按地址/时间窗/服务类型收敛）
        return remoteMjsService.listAvailableCleaners(req.getCity());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitOrderAssigned(Long userId, OrderSubmitAssignedRequest req) {
        if (req == null || req.getOrder() == null) {
            throw new ServiceException("缺少下单参数");
        }
        Long cleanerProfileId = req.getCleanerProfileId();
        if (cleanerProfileId == null || cleanerProfileId <= 0) {
            throw new ServiceException("请选择喵洁士");
        }
        if (!remoteMjsService.isCleanerAcceptingOrders(cleanerProfileId)) {
            throw new ServiceException("喵洁士不可接单");
        }

        OrderCreateRequest order = req.getOrder();
        if (!order.getServiceEndTime().after(order.getServiceStartTime())) {
            throw new ServiceException("服务结束时间须晚于开始时间");
        }

        Order o = new Order();
        o.setOrderNo(genOrderNo());
        o.setOrderType(order.getOrderType());
        o.setUserId(userId);
        o.setAddressInfo(order.getAddressInfo());
        o.setAddressId(OrderAddressInfoParser.parseAddressId(order.getAddressInfo()));
        o.setCatCount(1);
        o.setCatInfo(order.getCatInfo());
        o.setServiceStartTime(order.getServiceStartTime());
        o.setServiceEndTime(order.getServiceEndTime());
        o.setServiceDays(order.getServiceDays() != null ? order.getServiceDays() : 1);
        o.setSpecialRequirements(order.getSpecialRequirements());
        o.setOriginalPrice(order.getOriginalPrice());
        o.setDiscountAmount(order.getDiscountAmount() != null ? order.getDiscountAmount() : BigDecimal.ZERO);
        o.setPayAmount(order.getPayAmount());
        o.setPayStatus(0);

        // 直接分配
        o.setMjsId(cleanerProfileId);
        o.setAssignTime(DateUtil.date());
        o.setStatus(OrderStatus.PENDING_SERVICE.getCode());

        o.setSettleStatus(0);
        o.setCreatedAt(DateUtil.date());
        o.setUpdatedAt(DateUtil.date());
        orderMapper.insert(o);
        return o.getId();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Order getOrder(Long userId, Long orderId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!canTouchOrder(userId, o)) {
            throw new ServiceException("无权查看该订单");
        }
        return o;
    }

    @Override
    public OrderVo getOrderDetailVo(Long userId, Long orderId) {
        Order o = getOrder(userId, orderId);
        OrderVo vo = MapstructUtils.convert(o, OrderVo.class);
        if (o.getMjsId() != null) {
            CleanerDetailVo profile = remoteMjsService.getCleanerProfileForOrder(o.getMjsId());
            vo.setMjsProfile(profile);
        }
        return vo;
    }

    @Override
    public List<OrderVo> listMyOrdersAsOwner(Long userId) {
        List<Order> rows = orderMapper.selectList(Wrappers.<Order>lambdaQuery()
            .eq(Order::getUserId, userId)
            .isNull(Order::getDeletedAt)
            .orderByDesc(Order::getId));
        return MapstructUtils.convert(rows, OrderVo.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CleanerBriefVo> listAvailableCleaners(Long userId, Long orderId, String city) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("仅下单用户可查看可接单喵洁士");
        }
        if (!Objects.equals(o.getStatus(), OrderStatus.PENDING_ASSIGN.getCode())) {
            throw new ServiceException("订单不在待分配状态");
        }
        // 候选池：已通过审核且接单中的 profile，可选按 cleaner_area 城市过滤
        return remoteMjsService.listAvailableCleaners(city);
    }

    @Override
    public CleanerDetailVo getAvailableCleanerDetail(Long userId, Long orderId, Long cleanerProfileId) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("仅下单用户可查看");
        }
        if (!Objects.equals(o.getStatus(), OrderStatus.PENDING_ASSIGN.getCode())) {
            throw new ServiceException("订单不在待分配状态");
        }
        if (cleanerProfileId == null || cleanerProfileId <= 0) {
            throw new ServiceException("参数错误");
        }
        CleanerDetailVo vo = remoteMjsService.getCleanerProfileForOrder(cleanerProfileId);
        if (vo == null || vo.getApplyStatus() == null || vo.getApplyStatus() != 3) {
            throw new ServiceException("未找到或未通过审核的喵洁士");
        }
        return vo;
    }

    @Override
    public PayPrepayResult prepayOrder(Long userId, Long orderId, OrderPayPrepayRequest req) {
        Order o = getOrder(userId, orderId);
        if (o.getPayStatus() != null && o.getPayStatus() == 1) {
            throw new ServiceException("订单已支付");
        }
        if (o.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("应付金额为 0，无需支付");
        }
        if (req.getPayWay() == 1 && StrUtil.isBlank(req.getWxOpenid())) {
            throw new ServiceException("微信支付需要 openid");
        }
        PayPrepayRequest pr = new PayPrepayRequest();
        pr.setOrderId(orderId);
        pr.setUserId(userId);
        pr.setOrderNo(o.getOrderNo());
        pr.setPayAmount(o.getPayAmount());
        pr.setPayWay(req.getPayWay());
        pr.setWxOpenid(req.getWxOpenid());
        pr.setSubject("约个喵订单");
        return remotePayService.prepay(pr);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void acceptOrder(Long userId, Long orderId, OrderAcceptRequest req) {
        Order current = orderMapper.selectById(orderId);
        if (current == null || current.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!Objects.equals(current.getStatus(), OrderStatus.PENDING_ASSIGN.getCode())) {
            throw new ServiceException("订单不在待分配状态");
        }
        if (!remoteMjsService.isCleanerAcceptingOrders(req.getCleanerProfileId())) {
            throw new ServiceException("喵洁士不可接单");
        }
        Long cleanerUserId = remoteMjsService.selectCleanerUserIdByProfileId(req.getCleanerProfileId());
        if (cleanerUserId == null || !cleanerUserId.equals(userId)) {
            throw new ServiceException("当前账号与喵洁士资料不匹配");
        }
        // 乐观条件：仅当仍为「待分配」时更新，避免并发双接
        int rows = orderMapper.update(null, Wrappers.<Order>lambdaUpdate()
            .set(Order::getMjsId, req.getCleanerProfileId())
            .set(Order::getStatus, OrderStatus.PENDING_SERVICE.getCode())
            .set(Order::getAssignTime, DateUtil.date())
            .eq(Order::getId, orderId)
            .eq(Order::getStatus, OrderStatus.PENDING_ASSIGN.getCode()));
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
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("仅下单用户可确认完成");
        }
        // 允许从待服务/服务中/待确认进入完成态，覆盖未单独拆状态机的 MVP 流程
        if (!Objects.equals(o.getStatus(), OrderStatus.PENDING_SERVICE.getCode())
            && !Objects.equals(o.getStatus(), OrderStatus.IN_SERVICE.getCode())
            && !Objects.equals(o.getStatus(), OrderStatus.PENDING_CONFIRM.getCode())) {
            throw new ServiceException("订单状态不可完成");
        }
        if (o.getPayAmount().compareTo(BigDecimal.ZERO) > 0
            && (o.getPayStatus() == null || o.getPayStatus() != 1)) {
            throw new ServiceException("请先完成支付");
        }
        o.setStatus(OrderStatus.COMPLETED.getCode());
        o.setCompleteTime(DateUtil.date());
        o.setUpdatedAt(DateUtil.date());
        orderMapper.updateById(o);
        seedEvaluationPlaceholders(o);
        log.info("订单 {} 已完成", orderId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appendRecord(Long userId, Long orderId, OrderRecord record) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!canTouchOrder(userId, o)) {
            throw new ServiceException("无权写入服务记录");
        }
        record.setOrderId(orderId);
        record.setCreatedAt(DateUtil.date());
        orderRecordMapper.insert(record);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void appendVideo(Long userId, Long orderId, OrderVideo video) {
        Order o = orderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!canTouchOrder(userId, o)) {
            throw new ServiceException("无权登记录像");
        }
        video.setOrderId(orderId);
        video.setAiProcessed(0);
        video.setCreatedAt(DateUtil.date());
        orderVideoMapper.insert(video);
    }

    /**
     * 判断用户是否为订单参与方：下单人，或已指派喵洁士对应账号。
     */
    private boolean canTouchOrder(Long userId, Order o) {
        if (o.getUserId().equals(userId)) {
            return true;
        }
        if (o.getMjsId() != null) {
            // ygm_order.mjs_id 存喵洁士 profile 主键，需反查 user_id
            Long cleanerUid = remoteMjsService.selectCleanerUserIdByProfileId(o.getMjsId());
            return cleanerUid != null && cleanerUid.equals(userId);
        }
        return false;
    }

    /**
     * 完成后插入双向评价占位行（待用户填写）；若已存在评价则跳过。
     */
    private void seedEvaluationPlaceholders(Order o) {
        if (o.getMjsId() == null) {
            return;
        }
        Long cleanerUserId = remoteMjsService.selectCleanerUserIdByProfileId(o.getMjsId());
        if (cleanerUserId == null) {
            return;
        }
        long exists = evaluationMapper.selectCount(Wrappers.<Evaluation>lambdaQuery()
            .eq(Evaluation::getOrderId, o.getId()));
        if (exists > 0) {
            return;
        }
        Date now = DateUtil.date();
        // evaluator_type=1：铲屎官评喵洁士
        Evaluation userToCleaner = new Evaluation();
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
        Evaluation cleanerToUser = new Evaluation();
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
