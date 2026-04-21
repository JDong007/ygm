<template>
  <YgmPageShell>
    <view class="ygm-section">
      <text class="ygm-section-title">档案快照</text>
      <view class="ygm-card hint-card">
        <text class="ygm-text-muted">
          下列为下单时可选的 cat_info 快照字段子集（与订单创建联动时由后端写入订单）。
        </text>
      </view>
      <YgmEmptyState
        v-if="errorMsg"
        variant="error"
        title="加载失败"
        :description="errorMsg"
        show-retry
        @retry="load"
      />
      <view v-else-if="loading" class="ygm-card">
        <text class="ygm-text-muted">加载中…</text>
      </view>
      <YgmEmptyState
        v-else-if="!items.length"
        variant="empty"
        title="暂无快照"
        show-retry
        retry-text="刷新"
        @retry="load"
      />
      <view v-else class="ygm-card list-wrap">
        <uni-list>
          <uni-list-item
            v-for="(row, idx) in items"
            :key="`${row.id ?? idx}`"
            :title="multiMode ? (isSelected(row) ? `✓ ${titleOf(row)}` : titleOf(row)) : titleOf(row)"
            :note="noteOf(row)"
            clickable
            @click="onRowClick(row)"
          />
        </uni-list>
      </view>

      <view v-if="pickMode && multiMode" class="bottom-bar">
        <view class="bottom-inner">
          <view class="btn btn--ghost" hover-class="btn--active" @click="cancel">
            <text class="btn-text btn-text--ghost">取消</text>
          </view>
          <view
            class="btn btn--primary"
            :class="{ 'btn--disabled': !selectedRows.length }"
            hover-class="btn--active"
            @click="confirmMulti"
          >
            <text class="btn-text">确定（{{ selectedRows.length }}）</text>
          </view>
        </view>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { BOOK_PICK_CAT_KEY } from '@/constants/bookingPickKeys'
import type { CatProfileSnapshotVo } from '@/types/domain'
import { ThemeUtil } from '@/utils/theme'
import { StorageUtil } from '@/utils/storage'

const loading = ref(true)
const errorMsg = ref('')
const items = ref<CatProfileSnapshotVo[]>([])
const pickMode = ref(false)
const from = ref('')
const multiMode = ref(false)

const selectedIds = ref<Record<string, true>>({})

const selectedRows = computed(() => {
  const m = selectedIds.value
  return items.value.filter((r) => {
    const id = r.id
    if (id === null || id === undefined) return false
    return m[String(id)] === true
  })
})

function isSelected(row: CatProfileSnapshotVo): boolean {
  const id = row.id
  if (id === null || id === undefined) return false
  return selectedIds.value[String(id)] === true
}

function titleOf(row: CatProfileSnapshotVo): string {
  const n = row.catName
  return typeof n === 'string' && n.length > 0 ? n : `快照 #${row.id ?? ''}`
}

function noteOf(row: CatProfileSnapshotVo): string {
  const parts: string[] = []
  if (row.catNo) parts.push(String(row.catNo))
  if (row.breed) parts.push(String(row.breed))
  if (row.weight != null) parts.push(`体重 ${row.weight}`)
  return parts.join(' · ') || '—'
}

async function load(): Promise<void> {
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<unknown>(ApiPaths.catProfileSnapshots)
    const list = Array.isArray(data) ? data : []
    items.value = list as CatProfileSnapshotVo[]
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
}

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void load()
})

onLoad((q) => {
  pickMode.value = String(q?.mode || '') === 'pick'
  from.value = String(q?.from || '')
  multiMode.value = String(q?.multi || '') === '1'
})

function toggle(row: CatProfileSnapshotVo): void {
  const id = row.id
  if (id === null || id === undefined) return
  const key = String(id)
  const next = { ...selectedIds.value }
  if (next[key]) delete next[key]
  else next[key] = true
  selectedIds.value = next
}

function onRowClick(row: CatProfileSnapshotVo): void {
  if (!pickMode.value) return
  if (multiMode.value) {
    toggle(row)
    return
  }
  emitSingle(row)
}

function emitSingle(row: CatProfileSnapshotVo): void {
  try {
    const ec = (uni as unknown as { getOpenerEventChannel?: () => { emit: (n: string, d: unknown) => void } }).getOpenerEventChannel?.()
    ec?.emit('picked', { row })
  } catch {
    // ignore
  }
  if (from.value === 'book') {
    StorageUtil.set(BOOK_PICK_CAT_KEY, { row })
  }
  uni.navigateBack()
}

function confirmMulti(): void {
  const rows = selectedRows.value
  if (!rows.length) return
  try {
    const ec = (uni as unknown as { getOpenerEventChannel?: () => { emit: (n: string, d: unknown) => void } }).getOpenerEventChannel?.()
    ec?.emit('picked', { rows })
  } catch {
    // ignore
  }
  if (from.value === 'book') {
    StorageUtil.set(BOOK_PICK_CAT_KEY, { rows })
  }
  uni.navigateBack()
}

function cancel(): void {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
.hint-card {
  margin-bottom: var(--ygm-space-block);
}

.list-wrap {
  padding: 0;
  overflow: hidden;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 10;
  padding: 14rpx 18rpx calc(14rpx + env(safe-area-inset-bottom));
  background: var(--ygm-bg-page);
  border-top: 1rpx solid var(--ygm-border);
}

.bottom-inner {
  display: flex;
  gap: 20rpx;
  max-width: 920rpx;
  margin: 0 auto;
}

.btn {
  flex: 1;
  height: 92rpx;
  border-radius: 999rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.btn--primary {
  background: var(--ygm-primary);
  box-shadow: 0 10rpx 32rpx var(--ygm-shadow);
}

.btn--ghost {
  background: var(--ygm-bg-elevated);
  border: 1rpx solid var(--ygm-border);
}

.btn--active {
  opacity: 0.92;
}

.btn--disabled {
  opacity: 0.55;
  pointer-events: none;
}

.btn-text {
  font-size: var(--ygm-font-body);
  font-weight: 700;
  color: var(--ygm-primary-contrast);
}

.btn-text--ghost {
  color: var(--ygm-text-primary);
}
</style>
