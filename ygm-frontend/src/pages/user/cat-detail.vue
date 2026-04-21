<template>
  <YgmPageShell>
    <view class="ygm-section">
      <text class="ygm-section-title">基础信息</text>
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
        v-else-if="!detail"
        variant="empty"
        title="暂无数据"
        show-retry
        retry-text="重新加载"
        @retry="load"
      />
      <template v-else>
        <view class="ygm-card block">
          <view v-for="line in baseLines" :key="line.k" class="row">
            <text class="k">{{ line.label }}</text>
            <text class="v">{{ line.v }}</text>
          </view>
        </view>
        <text class="ygm-section-title">备注与健康</text>
        <view class="ygm-card block">
          <view v-for="line in extraLines" :key="line.k" class="row">
            <text class="k">{{ line.label }}</text>
            <text class="v multiline">{{ line.v }}</text>
          </view>
        </view>
      </template>
    </view>
  </YgmPageShell>
</template>

<script setup lang="ts">
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ref } from 'vue'
import { ApiClient } from '@/api/client'
import { ApiPaths } from '@/constants/apiPaths'
import { ThemeUtil } from '@/utils/theme'

const loading = ref(true)
const errorMsg = ref('')
const detail = ref<Record<string, unknown> | null>(null)
const catId = ref<number | null>(null)

type Line = { k: string; label: string; v: string }

const baseLines = ref<Line[]>([])
const extraLines = ref<Line[]>([])

function str(v: unknown): string {
  if (v === null || v === undefined) return '—'
  if (typeof v === 'string') return v.length ? v : '—'
  return String(v)
}

function formatGender(g: unknown): string {
  const n = typeof g === 'number' ? g : typeof g === 'string' ? Number.parseInt(g, 10) : Number.NaN
  if (n === 1) return '公'
  if (n === 2) return '母'
  return str(g)
}

function formatYesNo01(v: unknown): string {
  if (v === 1 || v === '1' || v === true) return '是'
  if (v === 0 || v === '0' || v === false) return '否'
  return str(v)
}

function buildLines(d: Record<string, unknown>): { base: Line[]; extra: Line[] } {
  const base: Line[] = [
    { k: 'catName', label: '昵称', v: str(d.catName) },
    { k: 'catNo', label: '编号', v: str(d.catNo) },
    { k: 'breed', label: '品种', v: str(d.breed) },
    { k: 'birthday', label: '生日', v: str(d.birthday) },
    { k: 'gender', label: '性别', v: formatGender(d.gender) },
    { k: 'weight', label: '体重(kg)', v: str(d.weight) },
    { k: 'color', label: '毛色', v: str(d.color) },
    { k: 'avatar', label: '头像 URL', v: str(d.avatar) },
  ]
  const extra: Line[] = [
    { k: 'characterTags', label: '性格标签', v: str(d.characterTags) },
    { k: 'emergencyNotes', label: '应急备注', v: str(d.emergencyNotes) },
    { k: 'medicalHistory', label: '病史', v: str(d.medicalHistory) },
    { k: 'dietHabits', label: '饮食习惯', v: str(d.dietHabits) },
    { k: 'healthStatus', label: '健康状态', v: str(d.healthStatus) },
    { k: 'isNeutered', label: '是否绝育', v: formatYesNo01(d.isNeutered) },
    { k: 'neuterDate', label: '绝育日期', v: str(d.neuterDate) },
  ]
  return { base, extra }
}

async function load(): Promise<void> {
  if (catId.value == null) {
    errorMsg.value = '缺少档案 id'
    loading.value = false
    return
  }
  errorMsg.value = ''
  loading.value = true
  try {
    const data = await ApiClient.get<Record<string, unknown> | null | undefined>(
      ApiPaths.catProfileById(catId.value)
    )
    if (!data || typeof data !== 'object') {
      detail.value = null
      baseLines.value = []
      extraLines.value = []
    } else {
      detail.value = data
      const { base, extra } = buildLines(data)
      baseLines.value = base
      extraLines.value = extra
    }
  } catch (e) {
    errorMsg.value = e instanceof Error ? e.message : '加载失败'
    detail.value = null
  } finally {
    loading.value = false
  }
}

onLoad((q) => {
  const raw = q?.id
  const n = typeof raw === 'string' ? Number.parseInt(raw, 10) : Number.NaN
  catId.value = Number.isFinite(n) ? n : null
})

onShow(() => {
  ThemeUtil.refreshNavigationBar()
  void load()
})
</script>

<style lang="scss" scoped>
.block .row {
  display: flex;
  padding: 12rpx 0;
  border-bottom: 1px solid var(--ygm-border);
  gap: 24rpx;
}

.block .row:last-child {
  border-bottom: none;
}

.k {
  flex: 0 0 200rpx;
  color: var(--ygm-text-secondary);
  font-size: var(--ygm-font-sm);
}

.v {
  flex: 1;
  color: var(--ygm-text);
  font-size: var(--ygm-font-sm);
  word-break: break-all;
}

.v.multiline {
  white-space: pre-wrap;
}
</style>
