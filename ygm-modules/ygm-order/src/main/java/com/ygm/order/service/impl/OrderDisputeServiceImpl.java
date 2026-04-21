package com.ygm.order.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.mjs.api.RemoteMjsService;
import com.ygm.order.domain.Order;
import com.ygm.order.domain.OrderDispute;
import com.ygm.order.domain.OrderDisputeEvent;
import com.ygm.order.domain.dto.OrderDisputeCreateRequest;
import com.ygm.order.domain.enums.OrderDisputeStatus;
import com.ygm.order.domain.enums.OrderStatus;
import com.ygm.order.domain.vo.OrderDisputeCurrentVo;
import com.ygm.order.mapper.OrderDisputeEventMapper;
import com.ygm.order.mapper.OrderDisputeMapper;
import com.ygm.order.mapper.OrderMapper;
import com.ygm.order.service.IOrderDisputeService;
import com.ygm.pay.api.RemotePayRecordQueryService;
import com.ygm.pay.api.dto.PayRecordBriefDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 订单诉求实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderDisputeServiceImpl implements IOrderDisputeService {

    private final OrderMapper orderMapper;
    private final OrderDisputeMapper orderDisputeMapper;
    private final OrderDisputeEventMapper orderDisputeEventMapper;

    @DubboReference
    private RemoteMjsService remoteMjsService;

    @DubboReference
    private RemotePayRecordQueryService remotePayRecordQueryService;

    private static final String REFUND_TIMING_HINT = "退款到账时间以支付渠道为准，状态更新后款项可能稍后到账。";

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createDispute(Long loginUserId, Long orderId, OrderDisputeCreateRequest body) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (order.getMjsId() == null) {
            throw new ServiceException("订单尚未指派喵洁士，无法发起诉求");
        }
        OrderStatus st = OrderStatus.of(order.getStatus());
        if (st != OrderStatus.PENDING_CONFIRM && st != OrderStatus.COMPLETED) {
            throw new ServiceException("仅待确认或已完成订单可发起诉求");
        }
        Long ownerId = order.getUserId();
        Long cleanerUserId = remoteMjsService.selectCleanerUserIdByProfileId(order.getMjsId());
        if (cleanerUserId == null) {
            throw new ServiceException("无法解析喵洁士用户，请稍后再试");
        }
        boolean isOwner = ownerId.equals(loginUserId);
        boolean isCleaner = cleanerUserId.equals(loginUserId);
        if (!isOwner && !isCleaner) {
            throw new ServiceException("无权限操作该订单");
        }
        Long respondentId = isOwner ? cleanerUserId : ownerId;

        long open = orderDisputeMapper.selectCount(Wrappers.<OrderDispute>lambdaQuery()
            .eq(OrderDispute::getOrderId, orderId)
            .in(OrderDispute::getStatus, OrderDisputeStatus.SUBMITTED.getCode(),
                OrderDisputeStatus.IN_PROGRESS.getCode(),
                OrderDisputeStatus.AWAIT_OTHER.getCode()));
        if (open > 0) {
            throw new ServiceException("该订单已有进行中的诉求");
        }

        Date now = new Date();
        OrderDispute d = new OrderDispute();
        d.setOrderId(orderId);
        d.setInitiatorUserId(loginUserId);
        d.setRespondentUserId(respondentId);
        d.setDisputeType(body.getDisputeType());
        d.setTitle(body.getTitle().trim());
        d.setDescription(body.getDescription().trim());
        d.setStatus(OrderDisputeStatus.SUBMITTED.getCode());
        d.setRefundStatus(0);
        d.setCreatedAt(now);
        d.setUpdatedAt(now);
        orderDisputeMapper.insert(d);

        OrderDisputeEvent ev = new OrderDisputeEvent();
        ev.setDisputeId(d.getId());
        ev.setActorType(1);
        ev.setActorUserId(loginUserId);
        ev.setEventType(1);
        ev.setContent("提交诉求");
        ev.setCreatedAt(now);
        orderDisputeEventMapper.insert(ev);
        log.info("ygm.flow=order_dispute ygm.action=create userId={} orderId={} disputeId={} disputeType={}",
            loginUserId, orderId, d.getId(), body.getDisputeType());
        return d.getId();
    }

    @Override
    public OrderDisputeCurrentVo getCurrentDisputeVo(Long loginUserId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        Long cleanerUserId = order.getMjsId() == null ? null
            : remoteMjsService.selectCleanerUserIdByProfileId(order.getMjsId());
        boolean allowed = Objects.equals(order.getUserId(), loginUserId)
            || (cleanerUserId != null && Objects.equals(cleanerUserId, loginUserId));
        if (!allowed) {
            throw new ServiceException("无权限查看该订单诉求");
        }

        OrderDispute d = orderDisputeMapper.selectOne(Wrappers.<OrderDispute>lambdaQuery()
            .eq(OrderDispute::getOrderId, orderId)
            .orderByDesc(OrderDispute::getId)
            .last("LIMIT 1"));
        if (d == null) {
            return null;
        }

        OrderDisputeCurrentVo vo = new OrderDisputeCurrentVo();
        vo.setId(d.getId());
        vo.setOrderId(d.getOrderId());
        vo.setStatus(d.getStatus());
        vo.setTitle(d.getTitle());
        vo.setDescription(d.getDescription());
        vo.setDisputeType(d.getDisputeType());
        vo.setResolutionSummary(d.getResolutionSummary());
        vo.setRefundAmount(d.getRefundAmount());
        vo.setRefundStatus(d.getRefundStatus());
        vo.setCreatedAt(d.getCreatedAt());
        vo.setUpdatedAt(d.getUpdatedAt());
        vo.setRefundTimingHint(REFUND_TIMING_HINT);

        List<PayRecordBriefDto> records = remotePayRecordQueryService.listByOrderNo(order.getOrderNo());
        vo.setPayRecords(records);
        return vo;
    }
}
