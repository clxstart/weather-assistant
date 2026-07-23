/**
 * 天气页状态：城市、实况、播报、分享结果
 */
import { defineStore } from 'pinia'
import { ref } from 'vue'
import {
  createShare,
  fetchBriefing,
  fetchWeatherNow,
  type Briefing,
  type ShareCreated,
  type WeatherNow,
} from '@/api/weather'

export const useWeatherStore = defineStore('weather', () => {
  const city = ref('北京')
  const loading = ref(false)
  const error = ref<string | null>(null)
  const now = ref<WeatherNow | null>(null)
  const briefing = ref<Briefing | null>(null)
  const share = ref<ShareCreated | null>(null)

  /** 查询实况 */
  async function loadNow() {
    loading.value = true
    error.value = null
    try {
      now.value = await fetchWeatherNow(city.value)
    } catch (e) {
      error.value = e instanceof Error ? e.message : '查询失败'
    } finally {
      loading.value = false
    }
  }

  /** 查询播报（含规则建议） */
  async function loadBriefing() {
    loading.value = true
    error.value = null
    try {
      briefing.value = await fetchBriefing(city.value)
      now.value = briefing.value.weather
    } catch (e) {
      error.value = e instanceof Error ? e.message : '播报生成失败'
    } finally {
      loading.value = false
    }
  }

  /** 基于当前播报文案生成分享 */
  async function doShare() {
    if (!briefing.value) {
      error.value = '请先生成播报再分享'
      return
    }
    loading.value = true
    error.value = null
    try {
      share.value = await createShare(city.value, briefing.value.text)
    } catch (e) {
      error.value = e instanceof Error ? e.message : '分享失败'
    } finally {
      loading.value = false
    }
  }

  return {
    city,
    loading,
    error,
    now,
    briefing,
    share,
    loadNow,
    loadBriefing,
    doShare,
  }
})
