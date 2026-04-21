package com.ygm.social.service;

import com.ygm.social.domain.dto.LostCatCandidateHumanRequest;
import com.ygm.social.domain.dto.LostCatClueCreateRequest;
import com.ygm.social.domain.dto.LostCatCloseRequest;
import com.ygm.social.domain.dto.LostCatCreateRequest;
import com.ygm.social.domain.vo.LostCatMatchCandidateVo;
import com.ygm.social.domain.vo.LostCatVo;

import java.util.List;

/**
 * 寻猫启示与线索
 */
public interface ILostCatService {

    Long publish(Long userId, LostCatCreateRequest body);

    Long submitClue(Long userId, Long lostCatId, LostCatClueCreateRequest body);

    LostCatVo detail(Long lostCatId);

    List<LostCatMatchCandidateVo> listMatchCandidates(Long publisherUserId, Long lostCatId);

    void updateCandidateHumanStatus(Long publisherUserId, Long lostCatId, Long candidateId,
                                    LostCatCandidateHumanRequest body);

    void close(Long userId, Long lostCatId, LostCatCloseRequest body);
}
