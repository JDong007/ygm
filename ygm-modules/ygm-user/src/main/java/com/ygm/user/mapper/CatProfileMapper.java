package com.ygm.user.mapper;

import com.ygm.user.domain.CatProfile;
import com.ygm.user.domain.vo.CatProfileVo;
import org.apache.ibatis.annotations.Param;
import com.ygm.common.mybatis.core.mapper.BaseMapperPlus;

import java.util.List;

/**
 * {@code ygm_cat_profile} Mapper
 */
public interface CatProfileMapper extends BaseMapperPlus<CatProfile, CatProfileVo> {

    /**
     * 下单等场景用的猫咪信息快照列表（字段由 XML 中 select 列决定）。
     *
     * @param userId 铲屎官用户主键
     */
    List<CatProfileVo> listCatInfoSnapshots(@Param("userId") Long userId);
}
