package com.ygm.social.mapper;

import com.ygm.common.mybatis.core.mapper.BaseMapperPlus;
import com.ygm.social.domain.TnrSignup;
import com.ygm.social.domain.vo.TnrSignupVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * {@code ygm_tnr_signup}
 */
public interface TnrSignupMapper extends BaseMapperPlus<TnrSignup, TnrSignup> {

    @Select("""
        SELECT s.id, s.activity_id, s.status, s.created_at, a.title AS activityTitle
        FROM ygm_tnr_signup s
        LEFT JOIN ygm_tnr_activity a ON s.activity_id = a.id
        WHERE s.user_id = #{userId}
        ORDER BY s.id DESC
        LIMIT 200
        """)
    List<TnrSignupVo> selectMineWithActivityTitle(@Param("userId") Long userId);
}
