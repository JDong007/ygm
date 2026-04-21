package com.ygm.mall.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.mall.domain.MallCart;
import com.ygm.mall.domain.MallOrder;
import com.ygm.mall.domain.MallOrderItem;
import com.ygm.mall.domain.MallProduct;
import com.ygm.mall.domain.MallSku;
import com.ygm.mall.domain.dto.MallOrderCreateRequest;
import com.ygm.mall.domain.dto.MallPayPrepayRequest;
import com.ygm.mall.domain.vo.LogisticsNodeVo;
import com.ygm.mall.domain.vo.MallOrderItemVo;
import com.ygm.mall.domain.vo.MallOrderLogisticsVo;
import com.ygm.mall.domain.vo.MallOrderVo;
import com.ygm.mall.mapper.MallCartMapper;
import com.ygm.mall.mapper.MallOrderItemMapper;
import com.ygm.mall.mapper.MallOrderMapper;
import com.ygm.mall.mapper.MallProductMapper;
import com.ygm.mall.mapper.MallSkuMapper;
import com.ygm.mall.service.IMallOrderService;
import com.ygm.pay.api.RemotePayService;
import com.ygm.pay.api.dto.PayPrepayRequest;
import com.ygm.pay.api.dto.PayPrepayResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class MallOrderServiceImpl implements IMallOrderService {

    private static final int S_UNPAID = 0;
    private static final int OT_NORMAL = 1;
    private static final int OT_GROUP = 2;

    private final MallOrderMapper mallOrderMapper;
    private final MallOrderItemMapper mallOrderItemMapper;
    private final MallSkuMapper mallSkuMapper;
    private final MallProductMapper mallProductMapper;
    private final MallCartMapper mallCartMapper;

    @DubboReference(timeout = 10000)
    private RemotePayService remotePayService;

    private static String genMallOrderNo() {
        return "MALL" + DateTimeFormatter.ofPattern("yyyyMMddHHmmss").format(LocalDateTime.now())
            + RandomUtil.randomNumbers(4);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitOrder(Long userId, MallOrderCreateRequest body) {
        Map<Long, Integer> merged = new LinkedHashMap<>();
        for (MallOrderCreateRequest.MallOrderLineRequest line : body.getLines()) {
            merged.merge(line.getSkuId(), line.getQuantity(), Integer::sum);
        }
        boolean anyGroup = false;
        BigDecimal total = BigDecimal.ZERO;
        List<LineSnapshot> snaps = new ArrayList<>();
        for (Map.Entry<Long, Integer> e : merged.entrySet()) {
            Long skuId = e.getKey();
            int qty = e.getValue();
            MallSku sku = mallSkuMapper.selectById(skuId);
            if (sku == null) {
                throw new ServiceException("SKU 不存在");
            }
            MallProduct p = mallProductMapper.selectById(sku.getProductId());
            if (p == null || p.getDeletedAt() != null || p.getStatus() == null || p.getStatus() != 1) {
                throw new ServiceException("商品不可售");
            }
            if (sku.getStock() < qty || p.getStock() < qty) {
                throw new ServiceException("库存不足");
            }
            if (Objects.equals(p.getIsGroupBuy(), 1)) {
                anyGroup = true;
                if (p.getGroupBuyEndAt() != null && p.getGroupBuyEndAt().before(new Date())) {
                    throw new ServiceException("团购已结束");
                }
            }
            BigDecimal unit = sku.getSalePrice().setScale(2, RoundingMode.HALF_UP);
            BigDecimal sub = unit.multiply(BigDecimal.valueOf(qty)).setScale(2, RoundingMode.HALF_UP);
            total = total.add(sub);
            snaps.add(new LineSnapshot(sku, p, qty, unit, sub));
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        for (LineSnapshot snap : snaps) {
            int u = mallSkuMapper.update(null, Wrappers.<MallSku>lambdaUpdate()
                .setSql("stock = stock - " + snap.qty)
                .eq(MallSku::getId, snap.sku.getId())
                .ge(MallSku::getStock, snap.qty));
            if (u == 0) {
                throw new ServiceException("扣减库存失败，请重试");
            }
            mallProductMapper.update(null, Wrappers.<MallProduct>lambdaUpdate()
                .setSql("stock = stock - " + snap.qty)
                .eq(MallProduct::getId, snap.product.getId())
                .ge(MallProduct::getStock, snap.qty));
        }

        MallOrder mo = new MallOrder();
        mo.setUserId(userId);
        mo.setOrderNo(genMallOrderNo());
        mo.setOrderType(anyGroup ? OT_GROUP : OT_NORMAL);
        mo.setTotalAmount(total);
        mo.setCharityAmount(BigDecimal.ZERO);
        mo.setStatus(S_UNPAID);
        mo.setAddressId(body.getAddressId());
        mo.setPayStatus(0);
        Date now = new Date();
        mo.setCreatedAt(now);
        mo.setUpdatedAt(now);
        mallOrderMapper.insert(mo);

        for (LineSnapshot snap : snaps) {
            MallOrderItem it = new MallOrderItem();
            it.setOrderId(mo.getId());
            it.setSkuId(snap.sku.getId());
            it.setProductName(snap.product.getProductName());
            it.setSkuName(snap.sku.getSkuName());
            String img = StrUtil.blankToDefault(snap.product.getMainImage(), "");
            it.setMainImage(img);
            it.setUnitPrice(snap.unitPrice);
            it.setQuantity(snap.qty);
            it.setSubtotal(snap.subtotal);
            mallOrderItemMapper.insert(it);
        }

        for (Long skuId : merged.keySet()) {
            mallCartMapper.delete(Wrappers.<MallCart>lambdaQuery()
                .eq(MallCart::getUserId, userId)
                .eq(MallCart::getSkuId, skuId));
        }
        log.info("ygm.flow=mall_order ygm.action=submit_order userId={} orderId={} orderNo={} orderType={} totalAmount={}",
            userId, mo.getId(), mo.getOrderNo(), mo.getOrderType(), total);
        return mo.getId();
    }

    private record LineSnapshot(MallSku sku, MallProduct product, int qty, BigDecimal unitPrice, BigDecimal subtotal) {
    }

    @Override
    public PayPrepayResult prepay(Long userId, Long orderId, MallPayPrepayRequest body) {
        MallOrder o = loadOwned(userId, orderId);
        if (o.getPayStatus() != null && o.getPayStatus() == 1) {
            throw new ServiceException("订单已支付");
        }
        if (o.getTotalAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("应付金额为 0，无需支付");
        }
        if (body.getPayWay() == 1 && StrUtil.isBlank(body.getWxOpenid())) {
            throw new ServiceException("微信支付需要 openid");
        }
        PayPrepayRequest pr = new PayPrepayRequest();
        pr.setOrderId(o.getId());
        pr.setUserId(userId);
        pr.setOrderNo(o.getOrderNo());
        pr.setPayAmount(o.getTotalAmount());
        pr.setPayWay(body.getPayWay());
        pr.setWxOpenid(body.getWxOpenid());
        pr.setSubject("约个喵商城订单");
        PayPrepayResult result = remotePayService.prepay(pr);
        log.info("ygm.flow=mall_order ygm.action=prepay userId={} orderId={} orderNo={} payWay={}",
            userId, orderId, o.getOrderNo(), body.getPayWay());
        return result;
    }

    @Override
    public MallOrderVo orderDetail(Long userId, Long orderId) {
        MallOrder o = loadOwned(userId, orderId);
        MallOrderVo vo = MapstructUtils.convert(o, MallOrderVo.class);
        List<MallOrderItem> items = mallOrderItemMapper.selectList(Wrappers.<MallOrderItem>lambdaQuery()
            .eq(MallOrderItem::getOrderId, orderId));
        List<MallOrderItemVo> ivs = new ArrayList<>();
        for (MallOrderItem it : items) {
            MallOrderItemVo v = new MallOrderItemVo();
            v.setSkuId(it.getSkuId());
            v.setProductName(it.getProductName());
            v.setSkuName(it.getSkuName());
            v.setMainImage(it.getMainImage());
            v.setUnitPrice(it.getUnitPrice());
            v.setQuantity(it.getQuantity());
            v.setSubtotal(it.getSubtotal());
            ivs.add(v);
        }
        vo.setItems(ivs);
        return vo;
    }

    @Override
    public MallOrderLogisticsVo logistics(Long userId, Long orderId) {
        MallOrder o = loadOwned(userId, orderId);
        if (o.getStatus() == null || o.getStatus() == S_UNPAID) {
            throw new ServiceException("订单未支付，暂无物流");
        }
        MallOrderLogisticsVo vo = new MallOrderLogisticsVo();
        vo.setCarrier(o.getLogisticsCarrier());
        vo.setTrackingNo(o.getLogisticsTrackingNo());
        vo.setOrderStatus(o.getStatus());
        if (StrUtil.isNotBlank(o.getLogisticsNodes())) {
            vo.setNodes(JSONUtil.toList(o.getLogisticsNodes(), LogisticsNodeVo.class));
        } else {
            vo.setNodes(List.of());
        }
        return vo;
    }

    private MallOrder loadOwned(Long userId, Long orderId) {
        MallOrder o = mallOrderMapper.selectById(orderId);
        if (o == null || o.getDeletedAt() != null) {
            throw new ServiceException("订单不存在");
        }
        if (!o.getUserId().equals(userId)) {
            throw new ServiceException("无权查看该订单");
        }
        return o;
    }
}
