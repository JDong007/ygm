package com.ygm.user.mapper;

import com.ygm.user.domain.YgmCatProfile;
import org.apache.ibatis.annotations.Param;
import org.dromara.common.mybatis.core.mapper.BaseMapperPlus;

import java.util.List;
import java.util.Map;

/**
 * {@code ygm_cat_profile} Mapper
 */
public interface YgmCatProfileMapper extends BaseMapperPlus<YgmCatProfile, YgmCatProfile> {

    /**
     * 下单等场景用的猫咪信息快照列表（字段由 XML 中 select 列决定）。
     *
     * @param userId 铲屎官用户主键
     */
    List<Map<String, Object>> listCatInfoSnapshots(@Param("userId") Long userId);
}
