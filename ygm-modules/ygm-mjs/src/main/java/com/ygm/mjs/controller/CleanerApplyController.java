package com.ygm.mjs.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.ygm.common.core.domain.R;
import com.ygm.common.core.utils.MapstructUtils;
import com.ygm.common.satoken.utils.LoginHelper;
import com.ygm.mjs.constants.BizConfigKeys;
import com.ygm.mjs.domain.CleanerProfile;
import com.ygm.mjs.domain.SysConfig;
import com.ygm.mjs.domain.vo.CleanerProfileVo;
import com.ygm.mjs.mapper.CleanerProfileMapper;
import com.ygm.mjs.mapper.SysConfigMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ygm.common.core.utils.StringUtils;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 铲屎官升级为喵洁士：提交申请与查询申请状态。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/cleaner/apply")
public class CleanerApplyController {

    /** 申请状态：0未申请 1待审核 2培训中 3已通过 4拒绝 */
    private static final int APPLY_NONE = 0;
    private static final int APPLY_PENDING = 1;
    private static final int APPLY_TRAINING = 2;
    private static final int APPLY_PASSED = 3;
    private static final int APPLY_REJECTED = 4;

    private final CleanerProfileMapper cleanerProfileMapper;
    private final SysConfigMapper sysConfigMapper;

    /**
     * 查询当前用户的喵洁士申请/资料（任何状态）。
     */
    @SaCheckLogin
    @GetMapping
    public R<CleanerProfileVo> mine() {
        Long userId = LoginHelper.getUserId();
        CleanerProfile row = cleanerProfileMapper.selectOne(Wrappers.<CleanerProfile>lambdaQuery()
            .eq(CleanerProfile::getUserId, userId)
            .isNull(CleanerProfile::getDeletedAt)
            .last("limit 1"));
        return R.ok(MapstructUtils.convert(row, CleanerProfileVo.class));
    }

    /**
     * 提交申请：若不存在则创建资料行并置为待审核；若已存在且被拒绝则重置为待审核。
     */
    @SaCheckLogin
    @PostMapping
    public R<Long> submit(@RequestBody ApplyRequest body) {
        if (body == null) {
            return R.fail("请填写申请资料");
        }
        if (body.getServiceYears() == null || body.getServiceYears() < 0) {
            return R.fail("请填写正确的养猫年限");
        }
        if (StringUtils.isBlank(body.getCatTypes())) {
            return R.fail("请填写擅长类型");
        }
        if (StringUtils.isBlank(body.getIntro())) {
            return R.fail("请填写个人简介");
        }
        if (body.getIdCardFrontOssId() == null || body.getIdCardBackOssId() == null) {
            return R.fail("请上传身份证正反面");
        }
        Long userId = LoginHelper.getUserId();
        CleanerProfile row = cleanerProfileMapper.selectOne(Wrappers.<CleanerProfile>lambdaQuery()
            .eq(CleanerProfile::getUserId, userId)
            .isNull(CleanerProfile::getDeletedAt)
            .last("limit 1"));
        Date now = new Date();
        if (row == null) {
            CleanerProfile created = new CleanerProfile();
            created.setUserId(userId);
            created.setMjsNo(buildMjsNo(userId));
            created.setServiceYears(body.getServiceYears());
            created.setCatTypes(body.getCatTypes().trim());
            created.setIdCardFrontOssId(body.getIdCardFrontOssId());
            created.setIdCardBackOssId(body.getIdCardBackOssId());
            created.setIntro(body.getIntro().trim());
            created.setLevel(1);
            created.setLevelName("新手喵洁士");
            created.setTotalOrders(0);
            created.setCompletedOrders(0);
            created.setRating(new BigDecimal("5.0"));
            created.setGoodRate(new BigDecimal("100.00"));
            created.setRepurchaseRate(new BigDecimal("0.00"));
            created.setDepositAmount(readDepositAmount());
            created.setDepositStatus(0);
            created.setInsuranceStatus(0);
            created.setApplyStatus(APPLY_PENDING);
            created.setStatus(0);
            created.setCreatedAt(now);
            created.setUpdatedAt(now);
            cleanerProfileMapper.insert(created);
            return R.ok(created.getId());
        }
        // 已存在资料：允许在未申请/待审核/培训中/已通过时更新资料；
        // 若当前为未申请，则视为重新提交，切到待审核
        if (row.getApplyStatus() == null
            || row.getApplyStatus() == APPLY_NONE
            || row.getApplyStatus() == APPLY_PENDING
            || row.getApplyStatus() == APPLY_TRAINING
            || row.getApplyStatus() == APPLY_PASSED) {
            row.setServiceYears(body.getServiceYears());
            row.setCatTypes(body.getCatTypes().trim());
            row.setIdCardFrontOssId(body.getIdCardFrontOssId());
            row.setIdCardBackOssId(body.getIdCardBackOssId());
            row.setIntro(body.getIntro().trim());
            if (row.getApplyStatus() == null || row.getApplyStatus() == APPLY_NONE) {
                row.setApplyStatus(APPLY_PENDING);
            }
            row.setUpdatedAt(now);
            cleanerProfileMapper.updateById(row);
            return R.ok(row.getId());
        }
        // 被拒绝允许重新提交
        if (row.getApplyStatus() == APPLY_REJECTED) {
            // 重新提交时同步更新资料
            row.setServiceYears(body.getServiceYears());
            row.setCatTypes(body.getCatTypes().trim());
            row.setIdCardFrontOssId(body.getIdCardFrontOssId());
            row.setIdCardBackOssId(body.getIdCardBackOssId());
            row.setIntro(body.getIntro().trim());
            row.setApplyStatus(APPLY_PENDING);
            row.setUpdatedAt(now);
            cleanerProfileMapper.updateById(row);
            return R.ok(row.getId());
        }
        return R.ok(row.getId());
    }

    /**
     * 修改资料（不改变申请状态）：用于已提交/培训中/已通过场景下更新表单内容。
     */
    @SaCheckLogin
    @PutMapping
    public R<Long> update(@RequestBody ApplyRequest body) {
        if (body == null) {
            return R.fail("请填写申请资料");
        }
        if (body.getServiceYears() == null || body.getServiceYears() < 0) {
            return R.fail("请填写正确的养猫年限");
        }
        if (StringUtils.isBlank(body.getCatTypes())) {
            return R.fail("请填写擅长类型");
        }
        if (StringUtils.isBlank(body.getIntro())) {
            return R.fail("请填写个人简介");
        }
        if (body.getIdCardFrontOssId() == null || body.getIdCardBackOssId() == null) {
            return R.fail("请上传身份证正反面");
        }
        Long userId = LoginHelper.getUserId();
        CleanerProfile row = cleanerProfileMapper.selectOne(Wrappers.<CleanerProfile>lambdaQuery()
            .eq(CleanerProfile::getUserId, userId)
            .isNull(CleanerProfile::getDeletedAt)
            .last("limit 1"));
        if (row == null) {
            return R.fail("未提交申请");
        }
        Date now = new Date();
        row.setServiceYears(body.getServiceYears());
        row.setCatTypes(body.getCatTypes().trim());
        row.setIdCardFrontOssId(body.getIdCardFrontOssId());
        row.setIdCardBackOssId(body.getIdCardBackOssId());
        row.setIntro(body.getIntro().trim());
        // 允许在“撤回后再次提交”场景通过 PUT 提升状态为待审核
        if (body.getApplyStatus() != null) {
            Integer next = body.getApplyStatus();
            if (next == APPLY_NONE || next == APPLY_PENDING || next == APPLY_TRAINING || next == APPLY_PASSED || next == APPLY_REJECTED) {
                row.setApplyStatus(next);
            }
        }
        row.setUpdatedAt(now);
        cleanerProfileMapper.updateById(row);
        return R.ok(row.getId());
    }

    /**
     * 撤销申请：将资料标记为删除（不再参与候选池，也不在端上展示为已申请）。
     * 之后可重新提交以创建新的资料行。
     */
    @SaCheckLogin
    @PostMapping("/revoke")
    public R<Void> revoke() {
        Long userId = LoginHelper.getUserId();
        CleanerProfile row = cleanerProfileMapper.selectOne(Wrappers.<CleanerProfile>lambdaQuery()
            .eq(CleanerProfile::getUserId, userId)
            .isNull(CleanerProfile::getDeletedAt)
            .last("limit 1"));
        if (row == null) {
            return R.ok();
        }
        // 已通过审核不允许在此撤回申请；请使用「禁用接单」开关
        if (row.getApplyStatus() != null && row.getApplyStatus() == APPLY_PASSED) {
            return R.fail("已通过审核，无法撤回申请；可在喵洁士功能中禁用接单");
        }
        Date now = new Date();
        // 撤回：保留记录，仅将状态改为“未申请”
        row.setApplyStatus(APPLY_NONE);
        row.setUpdatedAt(now);
        cleanerProfileMapper.updateById(row);
        return R.ok();
    }

    private BigDecimal readDepositAmount() {
        SysConfig row = sysConfigMapper.selectByConfigKey(BizConfigKeys.MJS_DEPOSIT_AMOUNT);
        String v = row != null ? row.getConfigValue() : null;
        try {
            if (v == null || v.trim().isEmpty()) return new BigDecimal("500.00");
            return new BigDecimal(v.trim());
        } catch (Exception e) {
            return new BigDecimal("500.00");
        }
    }

    private static String buildMjsNo(Long userId) {
        // 简单可读且足够唯一（userId + 毫秒后 6 位）
        long ts = System.currentTimeMillis() % 1_000_000L;
        return "MJS" + userId + String.format("%06d", ts);
    }

    public static class ApplyRequest {
        private Integer serviceYears;

        private String catTypes;

        private String intro;

        /** 身份证正面资源 OSS 主键（sys_oss.oss_id） */
        private Long idCardFrontOssId;
        /** 身份证反面资源 OSS 主键（sys_oss.oss_id） */
        private Long idCardBackOssId;
        /** 申请状态：0未申请 1待审核 2培训中 3已通过 4拒绝（可选，仅用于 PUT 修改状态） */
        private Integer applyStatus;

        public Integer getServiceYears() {
            return serviceYears;
        }

        public void setServiceYears(Integer serviceYears) {
            this.serviceYears = serviceYears;
        }

        public String getCatTypes() {
            return catTypes;
        }

        public void setCatTypes(String catTypes) {
            this.catTypes = catTypes;
        }

        public String getIntro() {
            return intro;
        }

        public void setIntro(String intro) {
            this.intro = intro;
        }

        public Long getIdCardFrontOssId() {
            return idCardFrontOssId;
        }

        public void setIdCardFrontOssId(Long idCardFrontOssId) {
            this.idCardFrontOssId = idCardFrontOssId;
        }

        public Long getIdCardBackOssId() {
            return idCardBackOssId;
        }

        public void setIdCardBackOssId(Long idCardBackOssId) {
            this.idCardBackOssId = idCardBackOssId;
        }

        public Integer getApplyStatus() {
            return applyStatus;
        }

        public void setApplyStatus(Integer applyStatus) {
            this.applyStatus = applyStatus;
        }
    }
}

