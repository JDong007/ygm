<template>
  <YgmPageShell>
    <view class="ygm-section">
      <view class="head-row">
        <text class="ygm-section-title">服务地址</text>
        <view class="add-entry" hover-class="add-entry--active" @click="goCreate">
          <uni-icons type="plusempty" :size="20" :color="iconPrimary" />
          <text class="add-entry-text">新增</text>
        </view>
      </view>
      <view class="ygm-card hint-card">
        <text class="ygm-text-muted">下单选点将使用此处地址；后续可与创建订单页联动。</text>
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
        title="暂无地址"
        show-retry
        retry-text="刷新"
        @retry="load"
      />
      <view v-else class="ygm-card list-wrap">
        <uni-list>
          <uni-list-item
            v-for="row in items"
            :key="String(row.id)"
            :title="titleOf(row)"
            :note="noteOf(row)"
            show-arrow
            clickable
            @click="openDetail(row)"
          />
        </uni-list>
      </view>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { BOOK_PICK_ADDR_KEY } from '@/constants/bookingPickKeys'
import type { UserAddressListItemVo } from '@/types/domain'
import { ThemeUtil, themeRef } from '@/utils/theme'
import { StorageUtil } from '@/utils/storage'

const loading = ref(true)
const errorMsg = ref('')
const items = ref<UserAddressListItemVo[]>([])
const pickMode = ref(false)
const from = ref('')

const iconPrimary = computed(() => {
  const t = themeRef.value
  return t === 'dark' ? '#e8a55f' : t === 'cream-yellow' ? '#c97a2e' : '#d97757'
})

function titleOf(row: UserAddressListItemVo): string {
  const c = row.contactName
  return typeof c === 'string' && c.length > 0 ? c : `地址 #${row.id ?? ''}`
}

function noteOf(row: UserAddressListItemVo): string {
  const p = [row.province, row.city, row.district, row.address].filter(Boolean).join('')
  const def = row.isDefault === 1 ? '默认 · ' : ''
  return def + (p || '—')
}

function openDetail(row: UserAddressListItemVo): void {
  if (row.id == null) return
  if (pickMode.value) {
    try {
      const ec = (uni as unknown as { getOpenerEventChannel: () => { emit: (evt: string, payload: unknown) => void } })
        .getOpenerEventChannel()
      const label = noteOf(row)
      ec.emit('picked', { id: row.id, label, snapshot: row })
    } catch {
      // ignore
    }
    if (from.value === 'book') {
      StorageUtil.set(BOOK_PICK_ADDR_KEY, { id: row.id, label: noteOf(row), snapshot: row })
    }
    uni.navigateBack()
    return
  }
  uni.navigateTo({ url: `/pages/user/address-detail?id=${row.id}` })
}

function goCreate(): void {
  uni.navigateTo({ url: '/pages/user/address-create' })
}

async function load(): Promise<void> {
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<unknown>(ApiPaths.userAddresses)
    const list = Array.isArray(data) ? data : []
    items.value = list as UserAddressListItemVo[]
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
})
</script>

<style lang="scss" scoped>
.hint-card {
  margin-bottom: var(--ygm-space-block);
}

.head-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: var(--ygm-space-block);
}

.add-entry {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 12rpx 24rpx;
  border-radius: 999rpx;
  background: rgba(217, 119, 87, 0.12);
  border: 1rpx solid rgba(217, 119, 87, 0.28);
}

.add-entry--active {
  opacity: 0.88;
}

.add-entry-text {
  font-size: var(--ygm-font-caption);
  font-weight: 700;
  color: var(--ygm-primary);
}

.list-wrap {
  padding: 0;
  overflow: hidden;
}
</style>
