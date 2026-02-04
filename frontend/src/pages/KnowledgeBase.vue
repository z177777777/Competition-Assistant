<template>
  <div class="kb-page">
    <div class="page-header">
      <div class="inner">
        <h1>知识库</h1>
        <p>竞赛攻略、经验分享、模板资源，应有尽有</p>
      </div>
    </div>

    <div class="main-content">
      <el-row :gutter="40">
        <!-- Sidebar -->
        <el-col :span="6">
          <el-card class="category-card" shadow="never">
            <template #header>
              <div class="card-header">
                <span>分类导航</span>
              </div>
            </template>
            <el-menu :default-active="activeCategory" class="category-menu" @select="handleCategorySelect">
              <el-menu-item index="全部">
                <el-icon><Files /></el-icon>
                <span>全部文章</span>
              </el-menu-item>
              <el-menu-item index="推荐阅读">
                <el-icon><Reading /></el-icon>
                <span>推荐阅读</span>
              </el-menu-item>
              <el-menu-item index="竞赛攻略">
                <el-icon><Trophy /></el-icon>
                <span>竞赛攻略</span>
              </el-menu-item>
              <el-menu-item index="经验分享">
                <el-icon><ChatLineSquare /></el-icon>
                <span>经验分享</span>
              </el-menu-item>
               <el-menu-item index="模板资源">
                <el-icon><Files /></el-icon>
                <span>模板资源</span>
              </el-menu-item>
            </el-menu>
          </el-card>

          <el-card class="hot-tags-card" shadow="never" style="margin-top: 20px;">
             <template #header>
              <div class="card-header">
                <span>热门标签</span>
              </div>
            </template>
            <div class="tags">
              <el-tag v-for="tag in hotTags" :key="tag" class="tag-item" effect="plain" size="small" @click="searchText=tag">{{ tag }}</el-tag>
            </div>
          </el-card>
        </el-col>

        <!-- Content -->
        <el-col :span="18">
          <div class="content-toolbar">
            <el-input 
              v-model="searchText" 
              placeholder="搜索文章标题或内容..." 
              prefix-icon="Search" 
              clearable
              style="width: 300px" 
            />
            <el-button v-if="isAdmin" type="primary" icon="Plus" @click="openEditDialog()">发布文章</el-button>
          </div>

          <div v-loading="loading" class="article-list">
             <el-empty v-if="pagedArticles.length === 0" description="暂无相关文章" />
             
             <el-card v-for="article in pagedArticles" :key="article.id" class="article-card" shadow="hover">
               <div class="article-header">
                 <h3 class="article-title" @click="viewArticle(article)">{{ article.title }}</h3>
                 <div class="article-actions" v-if="isAdmin">
                   <el-button type="primary" link icon="Edit" @click="openEditDialog(article)">编辑</el-button>
                   <el-button type="danger" link icon="Delete" @click="handleDelete(article.id)">删除</el-button>
                 </div>
               </div>
               <div class="article-meta">
                 <el-tag size="small" :type="getCategoryType(article.category)">{{ article.category }}</el-tag>
                 <span class="meta-item"><el-icon><User /></el-icon> {{ article.author }}</span>
                 <span class="meta-item"><el-icon><Clock /></el-icon> {{ article.date }}</span>
                 <span class="meta-item"><el-icon><View /></el-icon> {{ article.views }}</span>
               </div>
               <p class="article-summary">{{ article.summary }}</p>
               <div class="article-footer">
                  <div class="article-tags">
                    <el-tag v-for="tag in article.tags" :key="tag" size="small" type="info" class="mr-2">{{ tag }}</el-tag>
                  </div>
                  <el-button link type="primary" @click="viewArticle(article)">阅读全文 <el-icon><ArrowRight /></el-icon></el-button>
               </div>
             </el-card>
          </div>

          <div class="pagination-wrapper" v-if="filteredArticles.length > 0">
             <el-pagination
                background
                layout="prev, pager, next"
                :total="filteredArticles.length"
                :page-size="pageSize"
                v-model:current-page="currentPage"
              />
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEditMode ? '编辑文章' : '发布文章'" width="60%">
      <el-form label-width="80px">
        <el-form-item label="标题">
          <el-input v-model="form.title" placeholder="请输入文章标题" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.category" placeholder="选择分类" style="width: 100%">
            <el-option label="推荐阅读" value="推荐阅读" />
            <el-option label="竞赛攻略" value="竞赛攻略" />
            <el-option label="经验分享" value="经验分享" />
            <el-option label="模板资源" value="模板资源" />
          </el-select>
        </el-form-item>
        <el-form-item label="摘要">
          <el-input type="textarea" v-model="form.summary" :rows="3" placeholder="简短的介绍文章内容..." />
        </el-form-item>
        <el-form-item label="内容">
           <el-input type="textarea" v-model="form.content" :rows="10" placeholder="支持 Markdown 格式..." />
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tags" multiple filterable allow-create default-first-option placeholder="输入标签并回车">
            <el-option v-for="tag in hotTags" :key="tag" :label="tag" :value="tag" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>

    <!-- View Dialog -->
    <el-dialog v-model="viewDialogVisible" :title="currentArticle.title" width="60%">
      <div class="article-view-meta">
        <el-tag size="small" :type="getCategoryType(currentArticle.category)" class="mr-2">{{ currentArticle.category }}</el-tag>
        <span class="mr-2 text-gray" style="color: #909399; margin-right: 15px;"><el-icon><User /></el-icon> {{ currentArticle.author }}</span>
        <span class="mr-2 text-gray" style="color: #909399;"><el-icon><Clock /></el-icon> {{ currentArticle.date }}</span>
      </div>
      <div class="article-view-content" style="white-space: pre-wrap; margin-top: 20px; line-height: 1.8; color: #303133; font-size: 16px;">
        {{ currentArticle.content }}
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { Reading, Trophy, ChatLineSquare, Files, Search, User, Clock, View, ArrowRight, Edit, Delete } from '@element-plus/icons-vue'
import { useUserStore } from '../store'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api'

const userStore = useUserStore()
const isAdmin = computed(() => userStore.user?.role === 'admin')

const activeCategory = ref('全部')
const searchText = ref('')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(5)

const dialogVisible = ref(false)
const isEditMode = ref(false)
const viewDialogVisible = ref(false)
const currentArticle = ref<any>({})
const form = reactive({
  id: 0,
  title: '',
  category: '',
  summary: '',
  content: '',
  tags: [] as string[]
})

const hotTags = ['数学建模', 'ACM', '互联网+', '答辩PPT', 'Python', 'Java', '论文写作']

const articles = ref([])

const fetchArticles = async () => {
    try {
        const res = await api.get('/knowledge')
        if (res.data) {
           articles.value = res.data.map((k: any) => {
               let parsedTags = [];
               try { parsedTags = JSON.parse(k.tags) } catch(e) {}
               return {
                   id: k.id,
                   title: k.title,
                   category: k.category,
                   author: k.authorId === 1 ? 'Admin' : 'User',
                   date: k.createdAt ? k.createdAt.split('T')[0] : '2024-01-01',
                   views: k.views || 0,
                   summary: k.content ? k.content.substring(0, 50) + '...' : '',
                   content: k.content,
                   tags: Array.isArray(parsedTags) ? parsedTags : []
               }
           })
        }
    } catch(e) {
        console.error(e)
    }
}

onMounted(() => {
    fetchArticles()
})

const handleCategorySelect = (index: string) => {
  activeCategory.value = index
  currentPage.value = 1
}

const filteredArticles = computed(() => {
  return articles.value.filter(item => {
    const matchCategory = activeCategory.value === '全部' || item.category === activeCategory.value
    const matchText = !searchText.value || item.title.includes(searchText.value) || item.summary.includes(searchText.value)
    return matchCategory && matchText
  })
})

const pagedArticles = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredArticles.value.slice(start, end)
})

const getCategoryType = (cat: string) => {
  const map: any = {
    '竞赛攻略': 'danger',
    '经验分享': 'success',
    '模板资源': 'warning',
    '推荐阅读': 'primary'
  }
  return map[cat] || 'info'
}

const viewArticle = (article: any) => {
  currentArticle.value = article
  viewDialogVisible.value = true
}

// Admin Actions
const openEditDialog = (article?: any) => {
  if (article) {
    isEditMode.value = true
    Object.assign(form, article)
    // Clone tags to avoid direct ref
    form.tags = article.tags ? [...article.tags] : []
  } else {
    isEditMode.value = false
    form.id = 0
    form.title = ''
    form.category = '推荐阅读'
    form.summary = ''
    form.content = ''
    form.tags = []
  }
  dialogVisible.value = true
}

const handleSave = async () => {
  if (!form.title || !form.category) {
    ElMessage.warning('请填写必要信息')
    return
  }
  
  try {
      const payload = {
          title: form.title,
          category: form.category,
          content: form.content || '',
          tags: JSON.stringify(form.tags),
          authorId: userStore.user?.id || 1,
          views: 0
      }

      if (isEditMode.value) {
        await api.put(`/knowledge/${form.id}`, payload)
        ElMessage.success('更新成功')
      } else {
        await api.post('/knowledge', payload)
        ElMessage.success('发布成功')
      }
      dialogVisible.value = false
      fetchArticles()
  } catch(e) {
      console.error(e)
      ElMessage.error('保存失败')
  }
}

const handleDelete = (id: number) => {
  ElMessageBox.confirm('确定要删除这篇文章吗？', '警告', {
    type: 'warning'
  }).then(async () => {
    try {
        await api.delete(`/knowledge/${id}`)
        ElMessage.success('已删除')
        fetchArticles()
    } catch(e) {
        ElMessage.error('删除失败')
    }
  }).catch(() => {})
}
</script>

<style scoped>
.kb-page {
  background-color: #f5f7fa;
  min-height: calc(100vh - 60px);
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
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px 40px;
}

.category-card, .hot-tags-card {
  border: none;
}
.card-header {
  font-weight: bold;
}
.category-menu {
  border-right: none;
}
.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}
.tag-item {
  cursor: pointer;
}

.content-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.article-card {
  margin-bottom: 20px;
}
.article-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
}
.article-title {
  margin: 0;
  font-size: 18px;
  color: #303133;
  cursor: pointer;
}
.article-title:hover {
  color: #409EFF;
}
.article-meta {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 15px;
  font-size: 12px;
  color: #909399;
  margin-bottom: 15px;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.article-summary {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 15px;
}
.article-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px dashed #eee;
}
.mr-2 {
  margin-right: 8px;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}
</style>