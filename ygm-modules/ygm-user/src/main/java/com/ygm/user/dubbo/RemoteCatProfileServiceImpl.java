package com.ygm.user.dubbo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.user.api.RemoteCatProfileService;
import com.ygm.user.api.domain.vo.RemoteCatProfileVo;
import com.ygm.user.domain.CatProfile;
import com.ygm.user.mapper.CatProfileMapper;
import lombok.RequiredArgsConstructor;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * {@link RemoteCatProfileService} 实现：仅返回归属 {@code orderOwnerUserId} 且未软删的档案。
 */
@RequiredArgsConstructor
@Service
@DubboService
public class RemoteCatProfileServiceImpl implements RemoteCatProfileService {

    private final CatProfileMapper catProfileMapper;

    @Override
    public List<RemoteCatProfileVo> listCatProfilesByIds(List<Long> catProfileIds) {
        List<Long> distinctOrder = catProfileIds.stream().filter(id -> id != null && id > 0).distinct().toList();
        if (distinctOrder.isEmpty()) {
            return List.of();
        }
        List<CatProfile> rows = catProfileMapper.selectList(Wrappers.<CatProfile>lambdaQuery()
            .in(CatProfile::getId, distinctOrder)
            .isNull(CatProfile::getDeletedAt));
        Map<Long, CatProfile> byId = rows.stream().collect(Collectors.toMap(CatProfile::getId, c -> c, (a, b) -> a, LinkedHashMap::new));
        List<RemoteCatProfileVo> out = new ArrayList<>();
        Set<Long> emitted = new LinkedHashSet<>();
        for (Long id : catProfileIds) {
            if (id == null || id <= 0 || !emitted.add(id)) {
                continue;
            }
            CatProfile c = byId.get(id);
            if (c != null) {
                out.add(toVo(c));
            }
        }
        return out;
    }

    private static RemoteCatProfileVo toVo(CatProfile c) {
        RemoteCatProfileVo vo = new RemoteCatProfileVo();
        vo.setId(c.getId());
        vo.setCatNo(c.getCatNo());
        vo.setUserId(c.getUserId());
        vo.setCatName(c.getCatName());
        vo.setAvatar(c.getAvatar());
        vo.setAvatarOssId(c.getAvatarOssId());
        vo.setBreed(c.getBreed());
        if (c.getBirthday() != null) {
            vo.setBirthday(c.getBirthday().toString());
        }
        vo.setGender(c.getGender());
        vo.setWeight(c.getWeight());
        vo.setColor(c.getColor());
        vo.setCharacterTags(c.getCharacterTags());
        vo.setIsNeutered(c.getIsNeutered());
        if (c.getNeuterDate() != null) {
            vo.setNeuterDate(c.getNeuterDate().toString());
        }
        vo.setHealthStatus(c.getHealthStatus());
        vo.setMedicalHistory(c.getMedicalHistory());
        vo.setDietHabits(c.getDietHabits());
        vo.setEmergencyNotes(c.getEmergencyNotes());
        vo.setCardStyle(c.getCardStyle());
        vo.setIsPublic(c.getIsPublic());
        vo.setRelativeCatId(c.getRelativeCatId());
        vo.setCreatedAt(c.getCreatedAt());
        vo.setUpdatedAt(c.getUpdatedAt());
        return vo;
    }
}
