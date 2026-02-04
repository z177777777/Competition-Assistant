<template>
  <div class="news-container">
    <div class="header">
      <h2>所有资讯</h2>
      <el-button @click="$router.push('/')">返回首页</el-button>
    </div>
    
    <el-card>
      <el-timeline>
        <el-timeline-item
          v-for="(activity, index) in newsList"
          :key="index"
          :timestamp="activity.timestamp"
        >
          <h4 class="news-title" @click="openLink(activity.url)">{{ activity.title }}</h4>
          <p @click="openLink(activity.url)" style="cursor: pointer">{{ activity.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import api from '../utils/api'

const newsList = ref<any[]>([])

const openLink = (url: string) => {
  if (url && url !== '#') {
    window.open(url, '_blank')
  }
}

const fetchNews = async () => {
  try {
    const res = await api.get('/news/latest')
    if (res.data) {
      newsList.value = res.data.map((item: any) => ({
        title: item.source, 
        content: item.title, 
        timestamp: item.timestamp,
        url: item.link || '#'
      }))
    }
  } catch (error) {
    console.error('Failed to fetch news', error)
    // Fallback data - showing everything including old ones
    newsList.value = [
       { content: '网络更新服务连接超时，目前显示离线数据', timestamp: '2026-01-30', title: '系统消息', url: '#' },
       { content: '2026年度学科竞赛获奖名单公示', timestamp: '2025-02-28', title: '获奖公示', url: '#' },
       { content: '计算机学院各类竞赛加分政策解读说明会', timestamp: '2025-02-25', title: '政策解读', url: '#' },
       { content: '2025春季学期校历发布', timestamp: '2025-01-15', title: '教务通知', url: '#' },
       { content: '关于寒假留校申请的通知', timestamp: '2025-01-10', title: '学生处', url: '#' }
    ]
  }
}

onMounted(() => {
  fetchNews()
})
</script>

<style scoped>
.news-container {
    padding: 20px;
    max-width: 1000px;
    margin: 0 auto;
}
.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
}
.news-title {
  margin: 0 0 5px 0;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
}
.news-title:hover {
  color: #409EFF;
}
</style>
