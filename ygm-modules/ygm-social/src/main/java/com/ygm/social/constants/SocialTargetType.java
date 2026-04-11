package com.ygm.social.constants;

/**
 * 与 {@code ygm_like.target_type} / {@code ygm_follow.follow_type} 语义对齐的常量（点赞与关注类型字段含义不同，勿混用）。
 */
public final class SocialTargetType {

    private SocialTargetType() {
    }

    /** {@code ygm_like.target_type}：动态 */
    public static final int LIKE_MOMENT = 1;
    /** {@code ygm_like.target_type}：评论 */
    public static final int LIKE_COMMENT = 2;
    /** {@code ygm_like.target_type}：猫咪 */
    public static final int LIKE_CAT = 3;

    /** {@code ygm_follow.follow_type}：用户 */
    public static final int FOLLOW_USER = 1;
    /** {@code ygm_follow.follow_type}：猫咪档案 */
    public static final int FOLLOW_CAT = 2;
}
