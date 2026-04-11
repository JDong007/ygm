package com.ygm.order.mapper;

import com.ygm.order.domain.YgmOrder;
import com.ygm.order.domain.vo.CleanerBriefVo;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.util.List;

/**
 * {@code ygm_order} Mapper
 */
public interface YgmOrderMapper extends BaseMapperPlus<YgmOrder, YgmOrder> {

    /**
     * 查询可展示给用户的喵洁士候选（已通过审核、接单中等条件在 XML 中定义）。
     *
     * @param city 非空时与服务区域城市匹配
     */
    List<CleanerBriefVo> selectAvailableCleaners(@Param("city") String city);

    /**
     * 由喵洁士 profile 主键反查登录用户主键，用于接单身份校验与评价占位。
     */
    Long selectCleanerUserIdByProfileId(@Param("profileId") Long profileId);
}
