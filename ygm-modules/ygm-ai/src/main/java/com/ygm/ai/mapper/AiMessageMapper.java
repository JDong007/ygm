package com.ygm.ai.mapper;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import com.ygm.common.mybatis.core.mapper.BaseMapperPlus;
import com.ygm.ai.domain.AiMessage;

/**
 * {@code ygm_ai_message}
 */
public interface AiMessageMapper extends BaseMapperPlus<AiMessage, AiMessage> {

    @Select("""
        SELECT COUNT(1) FROM ygm_ai_message m
        INNER JOIN ygm_ai_session s ON m.session_id = s.id
        WHERE s.user_id = #{userId} AND m.role = 1
        AND m.created_at >= #{start}
        AND m.created_at < #{end}
        """)
    long countUserMessagesBetween(@Param("userId") Long userId,
                                  @Param("start") java.util.Date start,
                                  @Param("end") java.util.Date end);
}
