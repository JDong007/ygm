package com.ygm.social.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.social.domain.TnrActivity;
import com.ygm.social.domain.TnrSignup;
import com.ygm.social.domain.vo.TnrActivityVo;
import com.ygm.social.domain.vo.TnrSignupVo;
import com.ygm.social.mapper.TnrActivityMapper;
import com.ygm.social.mapper.TnrSignupMapper;
import com.ygm.social.service.ITnrActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TnrActivityServiceImpl implements ITnrActivityService {

    private static final int STATUS_ENROLLING = 1;
    private static final int STATUS_FULL = 2;

    private final TnrActivityMapper tnrActivityMapper;
    private final TnrSignupMapper tnrSignupMapper;

    @Override
    public List<TnrActivityVo> listOpenActivities() {
        Date now = new Date();
        List<TnrActivity> list = tnrActivityMapper.selectList(Wrappers.<TnrActivity>lambdaQuery()
            .eq(TnrActivity::getStatus, STATUS_ENROLLING)
            .and(w -> w.isNull(TnrActivity::getEndTime).or().gt(TnrActivity::getEndTime, now))
            .orderByDesc(TnrActivity::getId)
            .last("LIMIT 100"));
        return list.stream().map(a -> MapstructUtils.convert(a, TnrActivityVo.class)).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long signup(Long userId, Long activityId) {
        TnrActivity act = tnrActivityMapper.selectById(activityId);
        if (act == null) {
            throw new ServiceException("活动不存在");
        }
        Date now = new Date();
        if (!Integer.valueOf(STATUS_ENROLLING).equals(act.getStatus())) {
            throw new ServiceException("活动不可报名");
        }
        if (act.getEndTime() != null && act.getEndTime().before(now)) {
            throw new ServiceException("活动已结束");
        }
        long dup = tnrSignupMapper.selectCount(Wrappers.<TnrSignup>lambdaQuery()
            .eq(TnrSignup::getActivityId, activityId)
            .eq(TnrSignup::getUserId, userId));
        if (dup > 0) {
            throw new ServiceException("已报名该活动");
        }
        long cnt = tnrSignupMapper.selectCount(Wrappers.<TnrSignup>lambdaQuery()
            .eq(TnrSignup::getActivityId, activityId)
            .in(TnrSignup::getStatus, 0, 1));
        if (act.getMaxParticipants() != null && act.getMaxParticipants() > 0 && cnt >= act.getMaxParticipants()) {
            throw new ServiceException("名额已满");
        }
        TnrSignup row = new TnrSignup();
        row.setActivityId(activityId);
        row.setUserId(userId);
        row.setStatus(0);
        Date at = new Date();
        row.setCreatedAt(at);
        row.setUpdatedAt(at);
        tnrSignupMapper.insert(row);
        refreshFullStatusIfNeeded(act, cnt + 1);
        return row.getId();
    }

    private void refreshFullStatusIfNeeded(TnrActivity act, long newTotal) {
        if (act.getMaxParticipants() == null || act.getMaxParticipants() <= 0) {
            return;
        }
        if (newTotal >= act.getMaxParticipants()) {
            TnrActivity patch = new TnrActivity();
            patch.setId(act.getId());
            patch.setStatus(STATUS_FULL);
            patch.setUpdatedAt(new Date());
            tnrActivityMapper.updateById(patch);
        }
    }

    @Override
    public List<TnrSignupVo> listMySignups(Long userId) {
        return tnrSignupMapper.selectMineWithActivityTitle(userId);
    }
}
