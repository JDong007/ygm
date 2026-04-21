import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import type { MomentCommentVo, MomentFeedItemVo, MomentFeedPageVo } from '@/types/domain'

/**
 * 喵圈动态 HTTP 封装：统一走 {@link ApiClient}，失败时由客户端默认 toast（勿在页面里静默吞掉）。
 */
export async function fetchMomentsFeed(
  pageNum: number,
  pageSize: number,
): Promise<MomentFeedPageVo | null | undefined> {
  return ApiClient.get<MomentFeedPageVo | null | undefined>(ApiPaths.momentsFeed, { pageNum, pageSize })
}

export async function fetchMomentDetail(id: number | string): Promise<MomentFeedItemVo | null | undefined> {
  return ApiClient.get<MomentFeedItemVo | null | undefined>(ApiPaths.momentsDetail(id))
}

export async function fetchMomentComments(momentId: number | string): Promise<MomentCommentVo[] | null | undefined> {
  return ApiClient.get<MomentCommentVo[] | null | undefined>(ApiPaths.momentsComments(momentId))
}

export async function publishMoment(body: Record<string, unknown>): Promise<number | string> {
  return ApiClient.post<number | string>(ApiPaths.momentsPublish, body)
}
