package com.ygm.social.service;

import com.ygm.social.domain.vo.TnrActivityVo;
import com.ygm.social.domain.vo.TnrSignupVo;

import java.util.List;

public interface ITnrActivityService {

    List<TnrActivityVo> listOpenActivities();

    Long signup(Long userId, Long activityId);

    List<TnrSignupVo> listMySignups(Long userId);
}
