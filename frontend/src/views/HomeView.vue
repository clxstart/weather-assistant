<script setup lang="ts">
/**
 * 首页：查天气、看建议、生成播报、分享二维码
 * 骨架阶段后端多为占位数据，联调真实 API 后无需改页面结构
 */
import { onMounted } from 'vue'
import { storeToRefs } from 'pinia'
import { ElMessage } from 'element-plus'
import { useWeatherStore } from '@/stores/weather'
import { fetchHealth } from '@/api/weather'

const store = useWeatherStore()
const { city, loading, error, now, briefing, share } = storeToRefs(store)

onMounted(async () => {
  try {
    await fetchHealth()
  } catch {
    // 后端未启动时仅提示，不阻断页面
    ElMessage.warning('后端健康检查失败，请确认 8080 已启动')
  }
})

async function onQuery() {
  await store.loadNow()
  if (store.error) ElMessage.error(store.error)
}

async function onBriefing() {
  await store.loadBriefing()
  if (store.error) ElMessage.error(store.error)
  else ElMessage.success('播报已生成')
}

async function onShare() {
  await store.doShare()
  if (store.error) ElMessage.error(store.error)
  else ElMessage.success('分享已创建')
}

/** 温度展示 */
function formatTemp(value: string | null | undefined) {
  if (!value) return '—'
  return value.includes('℃') ? value : `${value}℃`
}

/** 湿度展示 */
function formatHumidity(value: string | null | undefined) {
  if (!value) return '—'
  return value.includes('%') ? value : `${value}%`
}
</script>

<template>
  <div class="page">
    <section class="panel search">
      <h1>智能天气助手</h1>
      <p class="muted">实时天气（聚合数据）· 自然语言播报 · 穿衣出行 · 分享二维码</p>
      <div class="row">
        <el-input v-model="city" placeholder="输入城市，如 北京" clearable style="max-width: 280px" />
        <el-button type="primary" :loading="loading" @click="onQuery">查实况</el-button>
        <el-button :loading="loading" @click="onBriefing">生成播报</el-button>
        <el-button :loading="loading" :disabled="!briefing" @click="onShare">分享</el-button>
      </div>
      <p v-if="error" class="err">{{ error }}</p>
    </section>

    <section v-if="now" class="panel block">
      <h2>实况</h2>
      <dl class="kv">
        <div><dt>城市</dt><dd>{{ now.city }}</dd></div>
        <div><dt>状态</dt><dd>{{ now.status }}</dd></div>
        <div><dt>天气</dt><dd>{{ now.weather ?? '—' }}</dd></div>
        <div><dt>温度</dt><dd>{{ formatTemp(now.temperature) }}</dd></div>
        <div><dt>湿度</dt><dd>{{ formatHumidity(now.humidity) }}</dd></div>
        <div><dt>风力</dt><dd>{{ now.wind ?? '—' }}</dd></div>
        <div><dt>AQI</dt><dd>{{ now.aqi ?? '—' }}</dd></div>
      </dl>
      <p class="muted">{{ now.message }}</p>
      <p v-if="now.status === 'NOT_CONFIGURED'" class="err">
        请配置环境变量 JUHE_API_KEY，或 backend/src/main/resources/application-local.yml
      </p>
    </section>

    <section v-if="briefing" class="panel block">
      <h2>播报与建议</h2>
      <p class="brief">{{ briefing.text }}</p>
      <div class="two">
        <div>
          <h3>穿衣</h3>
          <ul>
            <li v-for="(item, i) in briefing.clothing" :key="'c' + i">{{ item }}</li>
          </ul>
        </div>
        <div>
          <h3>出行</h3>
          <ul>
            <li v-for="(item, i) in briefing.outing" :key="'o' + i">{{ item }}</li>
          </ul>
        </div>
      </div>
      <p class="muted">语音播报：接入讯飞 TTS 后在此播放</p>
    </section>

    <section v-if="share" class="panel block">
      <h2>分享</h2>
      <p>
        链接：
        <a :href="share.pageUrl" target="_blank" rel="noreferrer">{{ share.pageUrl }}</a>
      </p>
      <img v-if="share.qrCodeBase64" class="qr" :src="share.qrCodeBase64" alt="分享二维码" />
    </section>
  </div>
</template>

<style scoped>
h1 {
  margin: 0 0 4px;
  font-size: 22px;
}

h2 {
  margin: 0 0 12px;
  font-size: 16px;
}

h3 {
  margin: 0 0 8px;
  font-size: 14px;
}

.search .row {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 12px;
  align-items: center;
}

.block {
  margin-top: 16px;
}

.err {
  color: #b91c1c;
  margin: 8px 0 0;
  font-size: 14px;
}

.kv {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 8px 16px;
  margin: 0;
}

.kv div {
  display: flex;
  gap: 8px;
}

.kv dt {
  color: #6b7280;
  margin: 0;
}

.kv dd {
  margin: 0;
  font-weight: 500;
}

.brief {
  background: #f8fafc;
  border-radius: 6px;
  padding: 12px;
  margin: 0 0 12px;
}

.two {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.two ul {
  margin: 0;
  padding-left: 18px;
}

.qr {
  width: 160px;
  height: 160px;
  border: 1px solid #e5e7eb;
  border-radius: 4px;
}

@media (max-width: 640px) {
  .two {
    grid-template-columns: 1fr;
  }
}
</style>
