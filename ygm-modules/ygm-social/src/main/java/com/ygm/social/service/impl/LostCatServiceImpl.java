package com.ygm.social.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.exception.ServiceException;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.social.domain.LostCat;
import com.ygm.social.domain.LostCatClue;
import com.ygm.social.domain.LostCatMatchCandidate;
import com.ygm.social.domain.YgmNotification;
import com.ygm.social.domain.dto.LostCatCandidateHumanRequest;
import com.ygm.social.domain.dto.LostCatClueCreateRequest;
import com.ygm.social.domain.dto.LostCatCloseRequest;
import com.ygm.social.domain.dto.LostCatCreateRequest;
import com.ygm.social.domain.vo.LostCatMatchCandidateVo;
import com.ygm.social.domain.vo.LostCatVo;
import com.ygm.social.mapper.LostCatClueMapper;
import com.ygm.social.mapper.LostCatMapper;
import com.ygm.social.mapper.LostCatMatchCandidateMapper;
import com.ygm.social.mapper.YgmNotificationMapper;
import com.ygm.social.service.ILostCatService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 寻猫业务
 */
@Service
@RequiredArgsConstructor
public class LostCatServiceImpl implements ILostCatService {

    private final LostCatMapper lostCatMapper;
    private final LostCatClueMapper lostCatClueMapper;
    private final LostCatMatchCandidateMapper lostCatMatchCandidateMapper;
    private final YgmNotificationMapper ygmNotificationMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, LostCatCreateRequest body) {
        LostCat lc = new LostCat();
        lc.setUserId(userId);
        lc.setTitle(body.getTitle().trim());
        lc.setDescription(body.getDescription() != null ? body.getDescription().trim() : null);
        if (body.getPhotos() != null && !body.getPhotos().isEmpty()) {
            lc.setPhotos(JSONUtil.toJsonStr(body.getPhotos()));
        }
        lc.setLongitude(body.getLongitude());
        lc.setLatitude(body.getLatitude());
        lc.setRewardAmount(body.getRewardAmount());
        lc.setStatus(0);
        Date now = new Date();
        lc.setCreatedAt(now);
        lc.setUpdatedAt(now);
        lostCatMapper.insert(lc);
        return lc.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long submitClue(Long userId, Long lostCatId, LostCatClueCreateRequest body) {
        LostCat notice = mustExistOpen(lostCatId);
        LostCatClue clue = new LostCatClue();
        clue.setLostCatId(lostCatId);
        clue.setUserId(userId);
        clue.setContent(body.getContent().trim());
        if (body.getPhotos() != null && !body.getPhotos().isEmpty()) {
            clue.setPhotos(JSONUtil.toJsonStr(body.getPhotos()));
        }
        clue.setRewardPaid(0);
        clue.setStatus(0);
        clue.setCreatedAt(new Date());
        lostCatClueMapper.insert(clue);
        upsertMatchStub(lostCatId, clue.getId());
        if (!Objects.equals(userId, notice.getUserId())) {
            insertClueNotification(notice.getUserId(), clue.getId(), clue.getContent());
        }
        return clue.getId();
    }

    @Override
    public LostCatVo detail(Long lostCatId) {
        LostCat lc = lostCatMapper.selectById(lostCatId);
        if (lc == null || lc.getDeletedAt() != null) {
            throw new ServiceException("启示不存在");
        }
        return MapstructUtils.convert(lc, LostCatVo.class);
    }

    @Override
    public List<LostCatMatchCandidateVo> listMatchCandidates(Long publisherUserId, Long lostCatId) {
        LostCat notice = lostCatMapper.selectById(lostCatId);
        if (notice == null || notice.getDeletedAt() != null) {
            throw new ServiceException("启示不存在");
        }
        if (!Objects.equals(publisherUserId, notice.getUserId())) {
            throw new ServiceException("仅发布者可查看匹配候选");
        }
        List<LostCatMatchCandidate> list = lostCatMatchCandidateMapper.selectList(
            Wrappers.<LostCatMatchCandidate>lambdaQuery()
                .eq(LostCatMatchCandidate::getLostCatId, lostCatId)
                .orderByDesc(LostCatMatchCandidate::getId));
        return MapstructUtils.convert(list, LostCatMatchCandidateVo.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCandidateHumanStatus(Long publisherUserId, Long lostCatId, Long candidateId,
                                           LostCatCandidateHumanRequest body) {
        LostCat notice = lostCatMapper.selectById(lostCatId);
        if (notice == null || notice.getDeletedAt() != null) {
            throw new ServiceException("启示不存在");
        }
        if (!Objects.equals(publisherUserId, notice.getUserId())) {
            throw new ServiceException("仅发布者可标记候选");
        }
        int hs = body.getHumanStatus();
        if (hs != 1 && hs != 2) {
            throw new ServiceException("humanStatus 须为 1(疑似) 或 2(排除)");
        }
        LostCatMatchCandidate c = lostCatMatchCandidateMapper.selectById(candidateId);
        if (c == null || !Objects.equals(c.getLostCatId(), lostCatId)) {
            throw new ServiceException("候选不存在");
        }
        c.setHumanStatus(hs);
        c.setUpdatedAt(new Date());
        lostCatMatchCandidateMapper.updateById(c);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void close(Long userId, Long lostCatId, LostCatCloseRequest body) {
        LostCat notice = lostCatMapper.selectById(lostCatId);
        if (notice == null || notice.getDeletedAt() != null) {
            throw new ServiceException("启示不存在");
        }
        if (!Objects.equals(userId, notice.getUserId())) {
            throw new ServiceException("仅发布者可关闭启示");
        }
        int st = body.getStatus();
        if (st != 1 && st != 2) {
            throw new ServiceException("status 须为 1(已找回) 或 2(已放弃)");
        }
        notice.setStatus(st);
        notice.setUpdatedAt(new Date());
        lostCatMapper.updateById(notice);
    }

    private LostCat mustExistOpen(Long lostCatId) {
        LostCat notice = lostCatMapper.selectById(lostCatId);
        if (notice == null || notice.getDeletedAt() != null) {
            throw new ServiceException("启示不存在");
        }
        if (!Integer.valueOf(0).equals(notice.getStatus())) {
            throw new ServiceException("启示已结束，无法提交线索");
        }
        return notice;
    }

    /**
     * 占位：为每条线索写入一条候选（后续可接图像相似度）。
     */
    private void upsertMatchStub(Long lostCatId, Long clueId) {
        long n = lostCatMatchCandidateMapper.selectCount(Wrappers.<LostCatMatchCandidate>lambdaQuery()
            .eq(LostCatMatchCandidate::getLostCatId, lostCatId)
            .eq(LostCatMatchCandidate::getClueId, clueId));
        if (n > 0) {
            return;
        }
        LostCatMatchCandidate c = new LostCatMatchCandidate();
        c.setLostCatId(lostCatId);
        c.setClueId(clueId);
        c.setScore(new BigDecimal("0.5000"));
        c.setConfidenceLabel(1);
        c.setHumanStatus(0);
        Date now = new Date();
        c.setCreatedAt(now);
        c.setUpdatedAt(now);
        lostCatMatchCandidateMapper.insert(c);
    }

    private void insertClueNotification(Long publisherUserId, Long clueId, String contentPreview) {
        YgmNotification n = new YgmNotification();
        n.setUserId(publisherUserId);
        n.setType(3);
        n.setTitle("您的寻猫启示有新线索");
        String body = contentPreview == null ? "有人提交了线索" : contentPreview;
        n.setBody(body.length() > 200 ? body.substring(0, 200) : body);
        n.setSourceType("lost_cat_clue");
        n.setSourceId(clueId);
        n.setExtra(null);
        n.setIsRead(0);
        n.setCreatedAt(new Date());
        ygmNotificationMapper.insert(n);
    }
}
