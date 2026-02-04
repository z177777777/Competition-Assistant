<template>

  <div class="competitions-container">

      <div class="page-header">
        <div class="inner">
          <h1>竞赛大厅</h1>
          <p>汇聚全球高含金量赛事，助你从零开始挑战自我</p>
        </div>
      </div>



    <div class="main-body">

      <!-- 筛选栏 -->

      <el-card class="filter-card" shadow="never">

        <div class="filter-row">

          <span class="label">竞赛等级：</span>

          <div class="tags">

            <el-tag 

              v-for="level in levels" 

              :key="level" 

              :effect="activeLevel === level ? 'dark' : 'plain'"

              @click="activeLevel = level"

              class="filter-tag"

            >

              {{ level }}

            </el-tag>

          </div>

        </div>

        <div class="filter-row">

          <span class="label">竞赛类别：</span>

          <div class="tags">

             <el-tag 

              v-for="cat in categories" 

              :key="cat" 

              :effect="activeCategory === cat ? 'dark' : 'plain'"

               @click="activeCategory = cat"

              class="filter-tag"

            >

              {{ cat }}

            </el-tag>

          </div>

        </div>

        <div class="search-row">
          <el-input v-model="searchText" placeholder="搜索感兴趣的竞赛..." clearable style="width: 400px">
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
          <el-button type="primary" class="search-btn" icon="Search">搜索</el-button>
          <el-button 
            v-if="currentRole === 'admin'" 
            type="success" 
            class="publish-btn" 
            icon="Plus" 
            @click="handlePublish"
          >
            发布竞赛
          </el-button>
        </div>
      </el-card>

      <!-- 列表 -->
      <div v-loading="loading" class="comp-list">
        <el-row :gutter="20">
          <el-col :span="24" v-for="item in pagedCompetitions" :key="item.id">
             <el-card shadow="hover" class="list-item">
               <div class="item-content">
                 <div class="item-img-wrapper">
                   <el-image :src="item.img" fit="cover" class="comp-list-img">
                      <template #placeholder>
                        <div class="image-slot">Loading...</div>
                      </template>
                   </el-image>
                 </div>

                 <div class="item-info">

                   <h3 class="item-title">{{ item.title }}</h3>

                   <div class="item-meta">

                     <el-tag size="small">{{ item.level }}</el-tag>

                     <span class="separator">|</span>

                     <span>{{ item.organizer }}</span>

                     <span class="separator">|</span>

                     <span>{{ item.category }}</span>

                   </div>

                   <div class="item-desc">

                     {{ item.description }}

                   </div>

                 </div>

                 <div class="item-action">
                    <div class="status-badge" :class="item.status === '报名中' ? 'active' : ''">
                      {{ item.status }}
                    </div>
                    <div class="date">截止: {{ item.deadline }}</div>
                    
                    <div class="action-btns">
                      <template v-if="currentRole === 'admin'">
                        <el-button type="primary" link class="option-btn" @click="handleEdit(item.id)">编辑</el-button>
                        <el-button type="danger" link class="option-btn" @click="handleDelete(item.id)">下架</el-button>
                      </template>
                      <el-button type="primary" :plain="currentRole === 'admin'" class="detail-btn" @click="goDetail(item.url)">
                        {{ currentRole === 'admin' ? '预览' : '查看详情' }}
                      </el-button>
                    </div>
                 </div>

               </div>

             </el-card>

          </el-col>

        </el-row>

      </div>



      <div class="pagination">
        <el-pagination 
          background 
          layout="prev, pager, next" 
          :total="filteredCompetitions.length" 
          :page-size="pageSize"
          v-model:current-page="currentPage"
        />
      </div>
    </div>

    <!-- 编辑/发布对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditMode ? '编辑竞赛' : '发布新竞赛'"
      width="50%"
    >
      <el-form :model="form" label-width="100px">
        <el-form-item label="竞赛名称">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="主办方">
          <el-input v-model="form.organizer" />
        </el-form-item>
        <el-form-item label="级别">
          <el-select v-model="form.level">
            <el-option v-for="l in levels.slice(1)" :key="l" :label="l" :value="l" />
          </el-select>
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker v-model="form.deadline" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="官网链接">
          <el-input v-model="form.url" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="form.description" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">确认</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>



<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store'
import api from '../utils/api'

const userStore = useUserStore()
const currentRole = computed(() => {
  return userStore.user?.role || 'student'
})

const dialogVisible = ref(false)
const isEditMode = ref(false)
const form = ref({
  id: 0,
  title: '',
  organizer: '',
  level: '',
  deadline: '',
  description: '',
  url: '',
  status: '报名中',
  category: '计算机/IT',
  img: 'https://dummyimage.com/200x200/409EFF/ffffff?text=New'
})

const loading = ref(false)

const searchText = ref('')

const activeLevel = ref('全部')

const activeCategory = ref('全部')

const currentPage = ref(1)

const pageSize = ref(5) // Default to 5 items per page

const levels = ['全部', '国际级', '国家级', '省部级', '校级', '其他']

const categories = ['全部', '计算机/IT', '数学建模', '创业商业', '软件开发', '移动开发']



const competitions = ref<any[]>([])

const fetchCompetitions = async () => {
  loading.value = true
  try {
    const res = await api.get('/competitions')
    if (res.data && res.data.length > 0) {
      // Filter out OFFLINE/ARCHIVED
      const validData = res.data.filter((c: any) => c.status !== 'OFFLINE' && c.status !== 'ARCHIVED');
      
      if (validData.length > 0) {
          competitions.value = validData.map((c: any) => {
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
              category: tags.category || '计算机/IT',     
              organizer: '竞赛组委会',
              status: c.status || '报名中',
              deadline: c.registrationEnd ? c.registrationEnd.split('T')[0] : '2026-12-31',
              description: c.summary || '暂无简介',
              url: tags.url || '#',
              img: tags.img || ('https://dummyimage.com/200x200/409EFF/ffffff?text=' + encodeURIComponent(c.title ? c.title.substring(0, 2) : 'New'))
            };
          })
      } else {
         competitions.value = getFallbackCompetitions()
      }
    } else {
      competitions.value = getFallbackCompetitions()
    }
  } catch (error) {
    console.error('Fetch competitions failed', error)
    competitions.value = getFallbackCompetitions()
  } finally {
    loading.value = false
  }
}

const getFallbackCompetitions = () => [
 { 
   id: 101, 
   title: '2025 ACM国际大学生程序设计竞赛', 
   level: '国际级', 
   category: '计算机/IT', 
   organizer: 'ICPC Foundation', 
   status: '报名中', 
   deadline: '2025-05-20', 
   description: '全球最具影响力的大学生程序设计竞赛，由于其含金量高，被誉为IT行业的“奥林匹克”。', 
   url: 'https://icpc.global/',
   img: 'https://dummyimage.com/200x200/c0392b/ffffff?text=ICPC'
 },
 { 
   id: 102, 
   title: '全国大学生数学建模竞赛', 
   level: '国家级', 
   category: '数学建模', 
   organizer: '中国工业与应用数学学会', 
   status: '预热中', 
   deadline: '2025-09-01', 
   description: '培养学生解决实际问题的能力，全国规模最大的基础学科竞赛之一。', 
   url: 'http://www.mcm.edu.cn/',
   img: 'https://dummyimage.com/200x200/7f8c8d/ffffff?text=Math+Model'
 },
 { 
   id: 103, 
   title: '中国“互联网+”大学生创新创业大赛', 
   level: '国家级', 
   category: '创业商业', 
   organizer: '教育部', 
   status: '进行中', 
   deadline: '2025-04-15', 
   description: '旨在深化高等教育综合改革，激发大学生的创造力，培养造就“大众创业、万众创新”的生力军。', 
   url: 'https://cy.ncss.cn/',
   img: 'https://dummyimage.com/200x200/f39c12/ffffff?text=Internet%2B'
 },
 { 
   id: 104, 
   title: '中国软件杯大学生软件设计大赛', 
   level: '国家级', 
   category: '软件开发', 
   organizer: '工信部', 
   status: '报名中', 
   deadline: '2025-06-15', 
   description: '致力于推动软件产业发展，培养和发拔高端软件人才，是国内软件行业最高规格赛事之一。', 
   url: 'http://www.cnsoftbei.com/',
   img: 'https://dummyimage.com/200x200/8e44ad/ffffff?text=SoftBei'
 },
  { 
    id: 105, 
    title: '微信小程序应用开发赛', 
    level: '省部级', 
    category: '移动开发', 
    organizer: '腾讯微信', 
    status: '报名中', 
    deadline: '2025-05-30', 
    description: '鼓励大学生通过微信小程序平台进行创新开发，解决实际问题，挖掘商业价值。', 
    url: 'https://developers.weixin.qq.com/community/competition',
    img: 'https://dummyimage.com/200x200/2ecc71/ffffff?text=WeChat'
  },
]

onMounted(() => {
  fetchCompetitions()
})



const filteredCompetitions = computed(() => {

  return competitions.value.filter(c => {

    const matchLevel = activeLevel.value === '全部' || c.level === activeLevel.value

    const matchCategory = activeCategory.value === '全部' || c.category === activeCategory.value

    const matchText = !searchText.value || c.title.includes(searchText.value)

    return matchLevel && matchCategory && matchText

  })

})



const pagedCompetitions = computed(() => {

  const start = (currentPage.value - 1) * pageSize.value

  const end = start + pageSize.value

  return filteredCompetitions.value.slice(start, end)

})



const getRandomColor = () => {

   const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']

  return colors[Math.floor(Math.random() * colors.length)]

}



const goDetail = (url: string) => {
  if (url && url !== '#') {
    window.open(url, '_blank')
  } else {
    console.log('No URL provided or URL is placeholder')
  }
}

const handlePublish = () => {
  isEditMode.value = false
  form.value = {
    id: 0,
    title: '',
    organizer: '',
    level: '国家级',
    deadline: '',
    description: '',
    url: '',
    status: '报名中',
    category: '计算机/IT',
    img: 'https://placehold.co/200x200/409EFF/ffffff?text=New'
  }
  dialogVisible.value = true
}

const handleEdit = (id: number) => {
  const item = competitions.value.find(c => c.id === id)
  if (item) {
    isEditMode.value = true
    form.value = { ...item } // Clone data
    dialogVisible.value = true
  }
}

const handleSave = async () => {
  try {
    if (isEditMode.value) {
      // Update existing: Need backend API for update. 
      // Ensure we persist extended fields in 'tags' JSON since backend schema is limited
      const payload = {
          id: form.value.id,
          title: form.value.title,
          organizerId: 1, 
          summary: form.value.description,
          status: form.value.status,
          registrationEnd: form.value.deadline,
          tags: JSON.stringify({ 
               level: form.value.level, 
               category: form.value.category, 
               img: form.value.img,
               url: form.value.url
            })
      }
      await api.put(`/competitions/${form.value.id}`, payload)
      ElMessage.success('更新成功')
    } else {
      // Add new
      const payload = {
           title: form.value.title,
           organizerId: 1, 
           status: form.value.status,
           summary: form.value.description,
           registrationEnd: form.value.deadline,
           tags: JSON.stringify({ 
               level: form.value.level, 
               category: form.value.category, 
               img: form.value.img,
               url: form.value.url
            })
      }
      
      await api.post('/competitions', payload)
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    fetchCompetitions() // Refresh list from backend
  } catch(e) {
      console.error(e)
      ElMessage.error('操作失败')
  }
}

const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要下架该竞赛吗?', 'Warning', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(async () => {
    try {
        const res = await api.get(`/competitions/${id}`)
        const data = res.data
        data.status = 'OFFLINE'
        await api.put(`/competitions/${id}`, data)
        ElMessage.success('下架成功')
        fetchCompetitions()
    } catch (e: any) {
        console.error('Offline failed:', e)
        ElMessage.error(e.response?.data?.message || e.message || '操作失败')
    }
  })
}
</script>



<style scoped>

.competitions-container {

  min-height: calc(100vh - 60px);

  background-color: #f5f7fa;

}



.page-header {

  background: white;

  padding: 40px 0;

  border-bottom: 1px solid #e4e7ed;

  margin-bottom: 20px;

}

.page-header .inner {

  max-width: 1200px;

  margin: 0 auto;

  padding: 0 20px;

}

.page-header h1 {

  margin: 0 0 10px 0;

  font-size: 28px;

  color: #303133;

}

.page-header p {

  color: #909399;

  font-size: 16px;

}



.main-body {

  max-width: 1200px;

  margin: 0 auto;

  padding: 0 20px 40px;

}



.filter-card {

  margin-bottom: 20px;

}

.filter-row {

  display: flex;

  align-items: center;

  margin-bottom: 15px;

  border-bottom: 1px dashed #eee;

  padding-bottom: 10px;

}

.filter-row:last-child {

  border-bottom: none;

}

.label {

  font-weight: bold;

  color: #606266;

  width: 80px;

}

.filter-tag {

  margin-right: 10px;

  cursor: pointer;

}

.search-row {
  margin-top: 10px;
  display: flex;
  gap: 10px;
  align-items: center;
}

.publish-btn {
  background: linear-gradient(135deg, #67C23A 0%, #42d392 100%);
  border: none;
  font-weight: bold;
  padding: 10px 25px;
  height: auto;
  min-height: 32px;
  box-shadow: 0 4px 10px rgba(103, 194, 58, 0.3);
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  justify-content: center;
}

.publish-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(103, 194, 58, 0.4);
  background: linear-gradient(135deg, #85ce61 0%, #64e0a5 100%);
}

.search-btn {
  background: linear-gradient(135deg, #409EFF 0%, #79bbff 100%);
  border: none;
  padding: 10px 20px;
  box-shadow: 0 4px 10px rgba(64, 158, 255, 0.3);
  transition: all 0.3s ease;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 15px rgba(64, 158, 255, 0.4);
}

.detail-btn {
  border-radius: 20px;
  padding: 8px 20px;
  transition: all 0.3s ease;
}

.detail-btn:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.option-btn {
  font-weight: 500;
  transition: opacity 0.3s;
}

.option-btn:hover {
  opacity: 0.8;
}

.action-btns {
  margin-top: 15px; 
  display: flex; 
  align-items: center; 
  justify-content: flex-end; 
  gap: 12px;
}



.list-item {

  margin-bottom: 15px;

  transition: transform 0.2s;

}

.list-item:hover {

  transform: translateY(-2px);

}



.item-content {

  display: flex;

  align-items: center;

}



.item-img-wrapper {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #eee;
  margin-right: 20px;
  flex-shrink: 0;
}

.comp-list-img {
  width: 100%;
  height: 100%;
  transition: transform 0.3s;
}

.comp-list-img:hover {
  transform: scale(1.1);
}



.item-info {

  flex: 1;

}

.item-title {

  margin: 0 0 8px 0;

  font-size: 18px;

  color: #303133;

}

.item-meta {

  font-size: 13px;

  color: #909399;

  margin-bottom: 10px;

}

.separator {

  margin: 0 8px;

  color: #dcdfe6;

}

.item-desc {

  font-size: 14px;

  color: #606266;

  line-height: 1.5;

  display: -webkit-box;

  -webkit-line-clamp: 2;

  -webkit-box-orient: vertical;

  overflow: hidden;

}



.item-action {
  width: 200px;
  text-align: right;
  border-left: 1px solid #eee;
  padding-left: 20px;
  margin-left: 20px;
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  justify-content: center;

  gap: 10px;

}

.status-badge {

  font-size: 14px;

  font-weight: bold;

  color: #909399;

  white-space: nowrap;

}

.status-badge.active {

  color: #67C23A;

}

.date {

  font-size: 12px;

  color: #c0c4cc;

  white-space: nowrap;

}



.pagination {

  margin-top: 30px;

  display: flex;

  justify-content: center;

}

</style>