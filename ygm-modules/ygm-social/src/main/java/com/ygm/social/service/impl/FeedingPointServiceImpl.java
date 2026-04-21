package com.ygm.social.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.social.domain.FeedingPoint;
import com.ygm.social.domain.dto.FeedingPointReportRequest;
import com.ygm.social.domain.vo.FeedingPointVo;
import com.ygm.social.mapper.FeedingPointMapper;
import com.ygm.social.service.IFeedingPointService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedingPointServiceImpl implements IFeedingPointService {

    private final FeedingPointMapper feedingPointMapper;

    @Override
    public List<FeedingPointVo> listNearby(BigDecimal lat, BigDecimal lng, Double radiusKm) {
        if (lat == null || lng == null) {
            throw new ServiceException("经纬度不能为空");
        }
        double r = radiusKm != null && radiusKm > 0 ? Math.min(radiusKm, 50.0) : 5.0;
        double latD = lat.doubleValue();
        double lngD = lng.doubleValue();
        double dLat = r / 111.0;
        double cos = Math.cos(Math.toRadians(latD));
        double dLng = r / (111.0 * Math.max(0.2, Math.abs(cos)));

        List<FeedingPoint> list = feedingPointMapper.selectList(Wrappers.<FeedingPoint>lambdaQuery()
            .isNull(FeedingPoint::getDeletedAt)
            .ge(FeedingPoint::getLatitude, BigDecimal.valueOf(latD - dLat))
            .le(FeedingPoint::getLatitude, BigDecimal.valueOf(latD + dLat))
            .ge(FeedingPoint::getLongitude, BigDecimal.valueOf(lngD - dLng))
            .le(FeedingPoint::getLongitude, BigDecimal.valueOf(lngD + dLng))
            .last("LIMIT 200"));
        return list.stream()
            .map(this::toVo)
            .filter(vo -> haversineKm(latD, lngD,
                vo.getLatitude().doubleValue(), vo.getLongitude().doubleValue()) <= r)
            .sorted(Comparator.comparing(FeedingPointVo::getHeatValue, Comparator.nullsLast(Integer::compareTo)).reversed())
            .limit(80)
            .collect(Collectors.toList());
    }

    private FeedingPointVo toVo(FeedingPoint p) {
        FeedingPointVo vo = MapstructUtils.convert(p, FeedingPointVo.class);
        vo.setPhotosJson(p.getPhotos());
        return vo;
    }

    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
            + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
            * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long report(Long userId, FeedingPointReportRequest body) {
        FeedingPoint p = new FeedingPoint();
        p.setUserId(userId);
        p.setLocationName(body.getLocationName());
        p.setAddress(body.getAddress());
        p.setLongitude(body.getLongitude());
        p.setLatitude(body.getLatitude());
        p.setServiceRadius(body.getServiceRadius());
        if (body.getPhotos() != null && !body.getPhotos().isEmpty()) {
            p.setPhotos(JSONUtil.toJsonStr(body.getPhotos()));
        }
        p.setCatCount(body.getCatCount());
        p.setIsNeutered(body.getIsNeutered());
        p.setUrgencyLevel(body.getUrgencyLevel() != null ? body.getUrgencyLevel() : 1);
        p.setHeatValue(0);
        Date now = new Date();
        p.setCreatedAt(now);
        p.setUpdatedAt(now);
        feedingPointMapper.insert(p);
        return p.getId();
    }
}
