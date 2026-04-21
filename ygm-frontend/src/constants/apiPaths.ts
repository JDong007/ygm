/**
 * 与 `openapi-app-cat-care.yaml` 的 paths 键一致（不含网关 global-prefix）。
 * 006 对齐：新增接口时同步更新 `specs/001-cat-care-platform/contracts/openapi-app-cat-care.yaml` 与此文件。
 */

export const ApiPaths = {
  /** 登录（非 OpenAPI：后端网关常见前缀 /prod-api） */
  authLogin: '/auth/login',
  /** 注册 */
  authRegister: '/auth/register',
  /** 获取验证码（base64 图片 + uuid） */
  authCode: '/auth/code',

  orders: '/orders',
  /** 当前用户作为下单人的订单列表 */
  orderMine: '/order/mine',
  orderById: (id: number | string) => `/order/${id}`,
  orderAvailableCleaners: (id: number | string) => `/order/${id}/available/cleaners`,
  /** 不创建订单，按表单参数计算候选喵洁士 */
  orderAvailableCleanersByRequest: '/order/available/cleaners',
  /** 创建订单并直接分配给指定喵洁士 */
  orderSubmitAssigned: '/order/submit/assigned',
  /** 预下单（微信/支付宝），与网关 `/order/**` 一致 */
  orderPayPrepay: (id: number | string) => `/order/${id}/pay/prepay`,
  orderAccept: (id: number | string) => `/order/${id}/accept`,
  orderComplete: (id: number | string) => `/order/${id}/complete`,

  catProfiles: '/user/cat/profiles',
  catProfileById: (id: number | string) => `/user/cat/profiles/${id}`,
  catProfileSnapshots: '/user/cat/profiles/snapshots',

  /** 资源服务：上传 OSS 文件（网关 /resource/**，StripPrefix 后为服务内路径） */
  resourceOssUpload: '/resource/oss/upload',
  /** 按 ossId 下载/预览（若依常见接口，实际以资源服务为准） */
  resourceOssDownload: (ossId: number | string) => `/resource/oss/download/${ossId}`,
  /** 批量查询 OSS 文件信息（逗号分隔 ossIds） */
  resourceOssList: (ossIds: string) => `/resource/oss/list/${ossIds}`,

  userAddresses: '/user/address',
  userAddressById: (id: number | string) => `/user/address/${id}`,

  cleanerLevelThresholds: '/mjs/cleaner/levels/thresholds',
  /** 铲屎官申请成为喵洁士：查询状态 */
  cleanerApplyMine: '/mjs/cleaner/apply',
  /** 铲屎官申请成为喵洁士：提交申请 */
  cleanerApplySubmit: '/mjs/cleaner/apply',
  /** 铲屎官申请成为喵洁士：撤销申请（未通过前） */
  cleanerApplyRevoke: '/mjs/cleaner/apply/revoke',
  /** 喵洁士推荐（首页模块） */
  cleanerRecommend: '/mjs/cleaner/recommend',
  /** 猫洁士列表（更多页） */
  cleanerList: '/mjs/cleaner/list',
  /** 猫洁士详情 */
  cleanerDetail: (id: number | string) => `/mjs/cleaner/${id}`,
  /** 喵洁士资料（已通过审核）：用于开关接单状态等 */
  cleanerProfile: '/mjs/cleaner-profile',

  momentsFeed: '/social/moments/feed',
  /** 发布动态 */
  momentsPublish: '/social/moments',
  /** 动态详情 */
  momentsDetail: (id: number | string) => `/social/moments/${id}`,
  /** 某动态评论列表 */
  momentsComments: (momentId: number | string) => `/social/comments?momentId=${momentId}`,
  /** 发表评论（POST body：momentId、content、可选 parentId / replyToUserId） */
  socialCommentCreate: '/social/comments',
  /** 删除本人评论 */
  socialCommentDelete: (id: number | string) => `/social/comments/${id}`,
  /** 点赞（POST body：targetType、targetId） */
  socialLike: '/social/likes',
  /** 取消点赞（query：targetType、targetId） */
  socialUnlike: (targetType: number, targetId: number | string) =>
    `/social/likes?targetType=${targetType}&targetId=${targetId}`,
  /** 收藏动态 */
  socialCollect: '/social/collects',
  /** 取消收藏 */
  socialUncollect: (momentId: number | string) => `/social/collects?momentId=${momentId}`,
  /** 当前用户资料（含 id，用于互动归属） */
  userProfile: '/user/profile',
  /** 绑定用户头像（ossId 为资源服务上传返回的主键） */
  userProfileAvatar: (ossId: number | string) => `/user/profile/avatar/${ossId}`,
  /** 关注用户/猫咪 */
  socialFollow: '/social/follows',

  catScoreScore: '/ai/cat/score',
  /** 本地上传图片 multipart（字段名 file），可选 formData：catId */
  catScoreScoreUpload: '/ai/cat/score/upload',

  /** 商城（网关 `/mall/**` → ygm-mall，契约见 `openapi-app-follow-on.yaml`） */
  mallProducts: '/mall/products',
  mallProductById: (id: number | string) => `/mall/products/${id}`,
  mallCart: '/mall/cart',
  mallCartItems: '/mall/cart/items',
  mallCartItemBySku: (skuId: number | string) => `/mall/cart/items/${skuId}`,
  mallOrders: '/mall/orders',
  mallOrderById: (id: number | string) => `/mall/orders/${id}`,
  mallOrderPayPrepay: (id: number | string) => `/mall/orders/${id}/pay/prepay`,
  mallOrderLogistics: (id: number | string) => `/mall/orders/${id}/logistics`,
} as const
