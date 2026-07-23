/**
 * Axios 实例：统一走 /api，开发时由 Vite 代理到后端
 */
import axios from 'axios'

export const http = axios.create({
  baseURL: '/api',
  timeout: 15000,
})

/** 后端统一响应包装 */
export interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

http.interceptors.response.use(
  (res) => {
    const body = res.data as ApiResponse<unknown>
    // 业务码非 0 时抛错，方便页面统一 catch
    if (body && typeof body.code === 'number' && body.code !== 0) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return res
  },
  (err) => Promise.reject(err),
)
