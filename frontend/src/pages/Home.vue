<template>



  <div class="home-container">



    <!-- Hero Banner -->



    <el-carousel trigger="click" height="400px" class="hero-carousel">
      <el-carousel-item v-for="(item, index) in banners" :key="index">
        <div class="carousel-content clickable" :style="{ backgroundImage: 'url(' + item.img + ')' }" @click="openLink(item.link)">
          <div class="carousel-mask">
            <h1>{{ item.title }}</h1>
            <p>{{ item.subtitle }}</p>
            <el-button type="primary" size="large">立即查看</el-button>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>







    <div class="main-content">



      <!-- 热门竞赛 -->



      <section class="section-block">
        <div class="section-header">
          <h2> 热门竞赛</h2>
          <el-button link type="primary" @click="goToPage('/competitions')">查看更多 <el-icon><ArrowRight /></el-icon></el-button>
        </div>
        <el-row :gutter="20">
          <el-col :span="6" v-for="comp in hotCompeitions" :key="comp.id">
            <el-card shadow="hover" :body-style="{ padding: '0px' }" class="comp-card clickable" @click="openLink(comp.url)">
              <div class="comp-image-wrapper">
                <el-image :src="comp.img" fit="cover" class="comp-image" />
              </div>
              <div style="padding: 14px">
                <div class="card-title">{{ comp.title }}</div>
                <div class="card-tags">
                  <el-tag size="small" effect="plain">{{ comp.level }}</el-tag>
                  <el-tag size="small" type="success" effect="plain">{{ comp.status }}</el-tag>
                </div>
                <div class="card-desc">
                  <span>主办方: {{ comp.organizer }}</span>
                </div>



                <div class="bottom">



                  <time class="time">{{ comp.deadline }} 截止</time>



                  <el-button text class="button">详情</el-button>



                </div>



              </div>



            </el-card>



          </el-col>



        </el-row>



      </section>







      <!-- 双栏布局：最新资讯 & 组队广场 -->



      <el-row :gutter="40" class="section-block">



        <!-- 最新资讯 -->



        <el-col :span="isAdmin ? 24 : 14">



          <div class="section-header">



            <h2>最新资讯</h2>



             <el-button link type="primary" @click="goToPage('/news')">更多</el-button>



          </div>



          <div v-if="newsList.length === 0" class="news-empty">
             <el-empty description="最近暂无资讯" :image-size="100">
                <template #default>
                  <p class="empty-text">最近一个月没有相关资讯</p>
                  <div class="empty-subtext" style="margin-top: 5px; color: #909399; font-size: 14px;">
                    详细请点击 <el-button type="primary" link @click="goToPage('/news')" style="padding: 0; vertical-align: baseline;">更多</el-button> 查看历史资讯
                  </div>
                </template>
             </el-empty>
          </div>

          <el-timeline v-else>



            <el-timeline-item



              v-for="(activity, index) in newsList"




              :key="index"



              :timestamp="activity.timestamp"



              :type="index === 0 ? 'primary' : ''"



            >



              <h4 class="news-title" @click="openLink(activity.url)">{{ activity.title }}</h4>



              <p @click="openLink(activity.url)" style="cursor: pointer">{{ activity.content }}</p>



            </el-timeline-item>



          </el-timeline>



        </el-col>







        <!-- 组队喊话 -->
        <el-col :span="10" v-if="!isAdmin">
           <div class="section-header">
            <h2> 组队广场</h2>
             <el-button link type="primary" @click="goToPage('/team-building')">
                {{ isTeacher ? '浏览组队大厅' : '发布组队' }}
             </el-button>
          </div>
          <div class="team-square">
            <el-empty v-if="teams.length === 0" description="暂无组队信息" :image-size="80" />
            <el-card v-for="team in teams" :key="team.id" shadow="always" class="team-card mb-2">
              <div class="team-header">
                <span class="team-comp">{{ team.competition }}</span>
                <el-tag size="small" type="warning">缺{{ team.need }}人</el-tag>
              </div>
              <p class="team-desc">{{ team.description || team.desc }}</p>
              <div class="team-footer">
                <el-avatar :size="24" :src="team.avatar" icon="UserFilled" />
                <span class="leader-name">{{ team.leader }}</span>
                <el-button v-if="isTeacher" type="primary" size="small" plain class="join-btn" @click="goToPage('/team-building')">查看详情</el-button>
                <el-button v-else type="primary" size="small" plain class="join-btn" @click="handleJoin(team)">申请加入</el-button>
              </div>
            </el-card>
          </div>
        </el-col>



      </el-row>



    </div>



  </div>



</template>







<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store'
import api from '../utils/api'
import { ArrowRight, UserFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'admin')
const isTeacher = computed(() => userStore.user?.role === 'teacher')

const banners = ref([
  { 
    id: 1, 
    title: '2025 全国大学生软件创新大赛', 
    subtitle: '汇聚英才，共创未来', 
    img: 'https://placehold.co/1920x400/2980b9/ffffff?text=Software+Innovation+2025', 
    link: 'http://www.swcontest.com.cn/' 
  },
  { 
    id: 2, 
    title: 'AI 深度学习训练营', 
    subtitle: '从入门到精通，实战项目驱动', 
    img: 'https://placehold.co/1920x400/8e44ad/ffffff?text=AI+Deep+Learning+Camp', 
    link: 'https://www.deeplearning.ai/' 
  },
  { 
    id: 3, 
    title: '蓝桥杯全国软件大赛', 
    subtitle: '以赛促学，行业认可度高', 
    img: 'https://placehold.co/1920x400/27ae60/ffffff?text=LanQiao+Cup', 
    link: 'https://dasai.lanqiao.cn/' 
  },
  { 
    id: 4, 
    title: '互联网+ 创新创业讲座', 
    subtitle: '专家指导，助力项目落地', 
    img: 'https://placehold.co/1920x400/e67e22/ffffff?text=Internet+Plus+Lecture', 
    link: 'https://cy.ncss.cn/' 
  }
])

interface Competition {
  id: number;
  title: string;
  level: string;
  status: string;
  organizer: string;
  deadline: string;
  img: string;
  url: string;
}

const hotCompeitions = ref<Competition[]>([])

const fetchCompetitions = async () => {
    try {
        const res = await api.get('/competitions')
        if (res.data && res.data.length > 0) {
            // Filter: only show active competitions on Home Page
            // If status is null, treat as Active/Draft. If OFFLINE, hide it.
            const validCompetitions = res.data.filter((c:any) => c.status !== 'OFFLINE' && c.status !== 'ARCHIVED');

            if (validCompetitions.length > 0) {
                hotCompeitions.value = validCompetitions.map((c: any) => {
                    let tags: any = {};
                    try {
                        if (c.tags && typeof c.tags === 'string') {
                             tags = JSON.parse(c.tags);
                        } else if (c.tags && typeof c.tags === 'object') {
                             tags = c.tags;
                        }
                    } catch (e) {
                        console.warn('Tag parse error', c.id);
                    }
                    return {
                        id: c.id,
                        title: c.title,
                        level: tags.level || '校级/省级', 
                        status: c.status || '报名中',
                        organizer: '竞赛组委会',
                        deadline: c.registrationEnd ? c.registrationEnd.split('T')[0] : '2026-12-31',
                        img: tags.img || ('https://dummyimage.com/600x400/34495e/ffffff?text=' + encodeURIComponent(c.title ? c.title.substring(0,2) : 'New')),
                        url: tags.url || '#'
                    };
                }).slice(0, 4)
            } else {
                 // Fallback list when backend works but has no active competitions
                 hotCompeitions.value = getFallbackCompetitions()
            }
        } else {
             // If completely empty from backend
             hotCompeitions.value = getFallbackCompetitions()
        }
    } catch (e) {
        console.error("Fetch competitions failed", e)
        hotCompeitions.value = getFallbackCompetitions()
    }
}

const getFallbackCompetitions = () => [
    {
        id: 101,
        title: '示例：2026 全国大学生软件创新大赛',
        level: '国家级',
        status: '报名中',
        organizer: '教育部',
        deadline: '2026-06-30',
        img: 'https://dummyimage.com/600x400/2980b9/ffffff?text=Software+Contest',
        url: '#'
    },
    {
        id: 102,
        title: '示例：第十五届蓝桥杯大赛',
        level: '省级',
        status: '即将截止',
        organizer: '工信部',
        deadline: '2026-03-15',
        img: 'https://dummyimage.com/600x400/27ae60/ffffff?text=LanQiao',
        url: '#'
    },
    {
        id: 103,
        title: '示例：互联网+ 创新创业大赛',
        level: '国家级',
        status: '预热中',
        organizer: '各高校',
        deadline: '2026-05-20',
        img: 'https://dummyimage.com/600x400/e67e22/ffffff?text=Internet+Plus',
        url: '#'
    },
    {
        id: 104,
        title: '示例：ACM-ICPC 校内选拔赛',
        level: '校级',
        status: '进行中',
        organizer: '计算机学院',
        deadline: '2026-02-28',
        img: 'https://dummyimage.com/600x400/8e44ad/ffffff?text=ACM+ICPC',
        url: '#'
    }
]








const newsList = ref<any[]>([])

const fetchNews = async () => {
  try {
    const res = await api.get('/news/latest')
    if (res.data) {
      const allNews = res.data.map((item: any) => ({
        title: item.source, 
        content: item.title, 
        timestamp: item.timestamp,
        url: item.link || '#'
      }))
      
      // Filter: Only show news from the last 30 days
      const limitDate = new Date();
      limitDate.setDate(limitDate.getDate() - 30);
      
      newsList.value = allNews.filter((item: any) => {
          // Handle various date formats if necessary, but assuming YYYY-MM-DD or compatible
          const itemDate = new Date(item.timestamp);
          return itemDate >= limitDate;
      });
    }
  } catch (error) {
    console.error('Failed to fetch news', error)
    // Fallback: If network fails, we just show empty list or a very recent system status
    // To match requirement: "If no news within a month, show 'No recent news...'"
    // We will leave the list empty so the UI can show the empty state.
    newsList.value = []
  }
}

onMounted(() => {
  fetchNews()
  fetchCompetitions()
  fetchTeams()
})







const teams = ref<any[]>([])

const fetchTeams = async () => {
  try {
    const res = await api.get('/teams')
    if (res.data && res.data.length > 0) {
      // Get latest 3 OPEN teams
      const openTeams = res.data
        .filter((t: any) => t.status === 'OPEN')
        .reverse()
        .slice(0, 3);
      
      if (openTeams.length > 0) {
        teams.value = openTeams.map((t: any) => {
            let metadata = {};
            try {
                metadata = typeof t.metadata === 'string' ? JSON.parse(t.metadata) : t.metadata;
            } catch (e) { }
            
            const max = (metadata as any).maxMembers || 0;
            const current = (metadata as any).currentMembers || 0;
            
            return {
              id: t.id,
              competition: (metadata as any).competitionName || '未指定',
              need: Math.max(0, max - current),
              desc: (metadata as any).description || '暂无描述',
              leader: (metadata as any).leaderName || 'Unknown',
              avatar: (metadata as any).avatar || ''
            }
        })
      } else {
         // Fallback/Empty
         teams.value = []
      }
    }
  } catch (e) {
    console.error(e)
    teams.value = []
  }
}

const openLink = (url: string) => {
  if (url && url !== '#') {
    window.open(url, '_blank')
  }
}

const goToPage = (path: string) => {
  router.push(path)
}

const handleJoin = (team: any) => {
   // Just a placeholder alert, real logic in TeamBuilding page
   ElMessage.success(`请前往组队大厅申请加入 ${team.leader} 的队伍`)
   router.push('/team-building')
}

const goDetail = (id: number) => {
  console.log('Go to Detail', id)
  // 查找对应banner跳转
  const banner = banners.value.find(b => b.id === id)
  if (banner && banner.link) {
    openLink(banner.link)
  }
}
</script>







<style scoped>



.hero-carousel {



  margin-bottom: 30px;



}



.carousel-content {



  height: 100%;



  background-color: #334;



  background-size: cover;



  background-position: center;



  display: flex;



  align-items: center;



  justify-content: center;



  position: relative;



}



.carousel-mask {



  width: 100%;



  height: 100%;



  background: rgba(0, 0, 0, 0.4);



  display: flex;



  flex-direction: column;



  align-items: center;



  justify-content: center;



  color: #fff;



}



.carousel-mask h1 {



  font-size: 3em;



  margin-bottom: 20px;



  text-shadow: 0 2px 4px rgba(0,0,0,0.5);



}



.carousel-mask p {



  font-size: 1.5em;



  margin-bottom: 40px;



  opacity: 0.9;



}







.main-content {



  max-width: 1200px;



  margin: 0 auto;



  padding: 0 20px 40px;



}







.section-block {



  margin-bottom: 40px;



}







.section-header {



  display: flex;



  justify-content: space-between;



  align-items: center;



  margin-bottom: 20px;



  border-bottom: 1px solid #eee;



  padding-bottom: 10px;



}







.comp-card {



  transition: all 0.3s;



  cursor: pointer;



}



.comp-card:hover {



  transform: translateY(-5px);



  box-shadow: 0 10px 20px rgba(0,0,0,0.1);



}







.comp-image-wrapper {
  height: 150px;
  overflow: hidden;
  position: relative;
  background-color: #f5f7fa;
}
.comp-image {
  width: 100%;
  height: 100%;
  display: block;
  transition: transform 0.5s ease;
}
.comp-card:hover .comp-image {
  transform: scale(1.1);
}
.clickable {
  cursor: pointer;
}







.card-title {



  font-size: 16px;



  font-weight: bold;



  white-space: nowrap;



  overflow: hidden;



  text-overflow: ellipsis;



  margin-bottom: 10px;



}



.card-tags {



  margin-bottom: 10px;



}



.card-desc {



  font-size: 12px;



  color: #999;



  margin-bottom: 10px;



}







.bottom {



  display: flex;



  justify-content: space-between;



  align-items: center;



  font-size: 12px;



  color: #999;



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







.team-card {



  margin-bottom: 15px;



  border-radius: 8px;



}



.team-header {



  display: flex;



  justify-content: space-between;



  margin-bottom: 10px;



}



.team-comp {



  font-weight: bold;



  color: #303133;



}



.team-desc {



  font-size: 13px;



  color: #606266;



  line-height: 1.5;



  margin-bottom: 12px;



}



.team-footer {



  display: flex;



  align-items: center;



  font-size: 12px;



  color: #909399;



}



.leader-name {



  margin-left: 8px;



  margin-right: auto;



}



</style>