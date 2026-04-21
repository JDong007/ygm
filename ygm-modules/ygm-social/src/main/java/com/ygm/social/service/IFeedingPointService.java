package com.ygm.social.service;

import com.ygm.social.domain.dto.FeedingPointReportRequest;
import com.ygm.social.domain.vo.FeedingPointVo;

import java.math.BigDecimal;
import java.util.List;

public interface IFeedingPointService {

    List<FeedingPointVo> listNearby(BigDecimal lat, BigDecimal lng, Double radiusKm);

    Long report(Long userId, FeedingPointReportRequest body);
}
