/**
 * 列表/分页展示用 VO（字段以后端 JSON 为准逐步补全）。
 */

export interface MomentFeedItemVo {
  id?: string | number
  content?: string
  userId?: string | number
  contentType?: number
  mediaUrls?: string
  mediaOssIds?: string
  /** 视频动态：列表/封面用图片 ossId（与 mediaOssIds 内视频文件分离） */
  coverOssId?: string
  location?: string
  likeCount?: number
  commentCount?: number
  collectCount?: number
  viewCount?: number
  createdAt?: string
  /** 登录态下：当前用户是否已点赞 */
  likedMe?: boolean
  /** 登录态下：当前用户是否已收藏 */
  collectedMe?: boolean
  /** 若后端扩展用户信息 */
  nickName?: string
  avatar?: string
  /** 审核/可见性等（字段名以后端为准） */
  auditStatus?: number
  visible?: number
  [key: string]: unknown
}

/** `/social/comments?momentId=` 列表项 */
export interface MomentCommentVo {
  id?: number | string
  momentId?: number | string
  userId?: number | string
  parentId?: number | string
  replyToUserId?: number | string
  content?: string
  createdAt?: string
  /** 审核状态等（若后端返回） */
  auditStatus?: number
  [key: string]: unknown
}

/** `/user/profile` 精简字段 */
export interface UserProfileBriefVo {
  id?: number | string
  nickname?: string
  avatar?: string
  [key: string]: unknown
}

/** `GET /user/profile` 个人中心完整资料（字段以后端为准） */
export interface ProfileUserVo extends UserProfileBriefVo {
  username?: string
  phone?: string
  email?: string
  userNo?: string
  /** 若后端单独返回头像 OSS 主键，优先用于 `/resource/oss/list` */
  avatarOssId?: number | string
}

/** MyBatis-Plus `Page<YgmMoment>` 在 JSON 中的常见字段 */
export interface MomentFeedPageVo {
  records?: MomentFeedItemVo[]
  total?: number
  size?: number
  current?: number
  pages?: number
  [key: string]: unknown
}

export interface CatProfileListItemVo {
  id?: number
  catName?: string
  catNo?: string
  breed?: string
  avatar?: string
  /** 资源服务 OSS 主键，可与 avatar URL 并存 */
  avatarOssId?: number | string
  [key: string]: unknown
}

/** 订单 cat_info 下拉用的快照行（与 Mapper 别名一致） */
export interface CatProfileSnapshotVo {
  id?: number
  catNo?: string
  catName?: string
  avatar?: string
  breed?: string
  gender?: number
  weight?: number
  healthStatus?: number
  [key: string]: unknown
}

export interface UserAddressListItemVo {
  id?: number
  contactName?: string
  contactPhone?: string
  province?: string
  city?: string
  district?: string
  address?: string
  isDefault?: number
  [key: string]: unknown
}

/** `/orders/{id}/available/cleaners` 列表项（与 CleanerBriefVo 一致） */
export interface CleanerBriefVo {
  id?: number
  mjsNo?: string
  rating?: number
  level?: number
  nickname?: string
  avatar?: string
  [key: string]: unknown
}

export interface CleanerApplyVo {
  id?: number | string
  userId?: number | string
  mjsNo?: string
  serviceYears?: number
  catTypes?: string
  intro?: string
  hasFirstAid?: number
  /** 身份证正面 OSS 主键（字符串保存以防 JS 精度丢失） */
  idCardFrontOssId?: number | string
  /** 身份证反面 OSS 主键（字符串保存以防 JS 精度丢失） */
  idCardBackOssId?: number | string
  applyStatus?: number
  depositAmount?: number | string
  depositStatus?: number
  insuranceStatus?: number
  level?: number
  levelName?: string
  createdAt?: string
  updatedAt?: string
  [key: string]: unknown
}
