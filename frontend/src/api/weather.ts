/**
 * 天气相关 API 封装
 */
import { http, type ApiResponse } from './http'

/** 实时天气出参（与后端 WeatherNowResponse 对齐） */
export interface WeatherNow {
  city: string
  status: string
  weather: string | null
  temperature: string | null
  humidity: string | null
  wind: string | null
  aqi: string | null
  wid: string | null
  message: string | null
}

/** 播报接口出参 */
export interface Briefing {
  weather: WeatherNow
  clothing: string[]
  outing: string[]
  text: string
  ttsUrl: string | null
}

/** 分享创建结果 */
export interface ShareCreated {
  shareId: string
  pageUrl: string
  qrCodeBase64: string | null
  imageUrl: string | null
}

/** 分享快照 */
export interface ShareSnapshot {
  shareId: string
  city: string
  text: string
  pageUrl: string
  qrCodeBase64: string | null
}

/** 查询实时天气 */
export async function fetchWeatherNow(city: string) {
  const { data } = await http.get<ApiResponse<WeatherNow>>('/weather/now', {
    params: { city },
  })
  return data.data
}

/** 生成自然语言播报 + 穿衣出行建议 */
export async function fetchBriefing(city: string, style?: string) {
  const { data } = await http.post<ApiResponse<Briefing>>('/weather/briefing', {
    city,
    style,
  })
  return data.data
}

/** 创建分享（二维码 + 链接） */
export async function createShare(city: string, text: string) {
  const { data } = await http.post<ApiResponse<ShareCreated>>('/share', {
    city,
    text,
  })
  return data.data
}

/** 读取分享快照 */
export async function fetchShare(shareId: string) {
  const { data } = await http.get<ApiResponse<ShareSnapshot>>(`/share/${shareId}`)
  return data.data
}

/** 健康检查 */
export async function fetchHealth() {
  const { data } = await http.get<ApiResponse<{ status: string; service: string }>>('/health')
  return data.data
}
