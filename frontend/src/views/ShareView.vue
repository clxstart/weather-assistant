<script setup lang="ts">
/**
 * 公开分享页：扫码打开后展示快照文案
 */
import { onMounted, ref } from 'vue'
import { fetchShare, type ShareSnapshot } from '@/api/weather'

const props = defineProps<{ shareId: string }>()
const loading = ref(true)
const error = ref<string | null>(null)
const snapshot = ref<ShareSnapshot | null>(null)

onMounted(async () => {
  try {
    snapshot.value = await fetchShare(props.shareId)
  } catch (e) {
    error.value = e instanceof Error ? e.message : '加载失败'
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page">
    <section class="panel">
      <h1>天气分享</h1>
      <p v-if="loading" class="muted">加载中…</p>
      <p v-else-if="error" class="err">{{ error }}</p>
      <template v-else-if="snapshot">
        <p><strong>{{ snapshot.city }}</strong></p>
        <p class="brief">{{ snapshot.text }}</p>
        <img
          v-if="snapshot.qrCodeBase64"
          class="qr"
          :src="snapshot.qrCodeBase64"
          alt="分享二维码"
        />
      </template>
    </section>
  </div>
</template>

<style scoped>
h1 {
  margin: 0 0 12px;
  font-size: 20px;
}

.err {
  color: #b91c1c;
}

.brief {
  background: #f8fafc;
  border-radius: 6px;
  padding: 12px;
}

.qr {
  margin-top: 12px;
  width: 140px;
  height: 140px;
}
</style>
