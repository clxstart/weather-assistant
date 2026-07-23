/**
 * 路由表：首页查询 + 分享页
 */
import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import ShareView from '@/views/ShareView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/s/:shareId', name: 'share', component: ShareView, props: true },
  ],
})

export default router
