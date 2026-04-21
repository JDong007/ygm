package com.ygm.mjs.mapper;

import com.ygm.mjs.api.vo.CleanerBriefVo;
import com.ygm.mjs.api.vo.CleanerDetailVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 喵洁士候选与反查查询（供 RPC 使用）。
 */
public interface CleanerQueryMapper {

    List<CleanerBriefVo> selectAvailableCleaners(@Param("city") String city);

    List<CleanerBriefVo> selectRecommendedCleaners(@Param("city") String city, @Param("limit") Integer limit);

    List<CleanerBriefVo> selectCleanerList(@Param("city") String city,
                                          @Param("offset") Integer offset,
                                          @Param("limit") Integer limit);

    CleanerDetailVo selectCleanerDetail(@Param("profileId") Long profileId);

    Long selectCleanerUserIdByProfileId(@Param("profileId") Long profileId);

    /**
     * 是否处于可接单状态（审核通过 + 接单中 + 未删除）。
     */
    Integer isCleanerAcceptingOrders(@Param("profileId") Long profileId);
}

