/** 喵圈领域常量；动态列表/详情/发布 HTTP 请走 `src/api/socialMoments.ts` 统一封装。 */
/** 与动态 {@code content_type} 一致 */
export const MomentContentType = {
  IMAGE_TEXT: 1,
  VIDEO: 2,
} as const

/** 动态审核状态（以后端枚举为准；此处为常见约定） */
export const MomentAuditStatus = {
  PENDING: 0,
  APPROVED: 1,
  REJECTED: 2,
} as const

export function isMomentAuditRejected(auditStatus: unknown): boolean {
  const n = typeof auditStatus === 'number' ? auditStatus : typeof auditStatus === 'string' ? Number(auditStatus) : NaN
  return Number.isFinite(n) && n === MomentAuditStatus.REJECTED
}

/** 与后端 {@code ygm_like.target_type} 一致 */
export const SocialLikeTarget = {
  MOMENT: 1,
  COMMENT: 2,
  CAT: 3,
} as const

/** 与后端 {@code ygm_follow.follow_type} 一致 */
export const SocialFollowType = {
  USER: 1,
  CAT: 2,
} as const
