<template>
  <div>
    <h1>智赛通 — 首页</h1>
    <router-link to="/login">登录</router-link>
    <div v-if="loading">加载中...</div>
    <div v-else>
      <ul>
        <li v-for="c in competitions" :key="c.id">{{ c.title }} — {{ c.status }}</li>
      </ul>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, onMounted } from 'vue'
import api from '../utils/api'
export default defineComponent({
  setup() {
    const competitions = ref<any[]>([])
    const loading = ref(true)
    const fetch = async () => {
      try {
        const res = await api.get('/competitions')
        competitions.value = res.data.items || []
      } catch (e) {
        console.error(e)
      } finally {
        loading.value = false
      }
    }
    onMounted(fetch)
    return { competitions, loading }
  }
})
</script>
