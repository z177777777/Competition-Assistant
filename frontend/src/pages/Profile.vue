<template>
  <div class="page-container">
    <el-row :gutter="20">
      <!-- 用户头像和基本信息 -->
      <el-col :span="6">
        <el-card class="profile-card" shadow="hover">
          <div class="avatar-section">
            <el-avatar :size="100" :src="userForm.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
            <h2 class="username">{{ userForm.username }}</h2>
            <p class="role-tag">{{ roleDisplayText }}</p>
          </div>
          <el-divider />
          <div class="info-list">
            <div class="info-item">
              <el-icon><School /></el-icon>
              <span>{{ userForm.school || '智赛理工大学' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Reading /></el-icon>
              <span>{{ userForm.major || '软件工程' }}</span>
            </div>
            <div class="info-item">
              <el-icon><Message /></el-icon>
              <span>{{ userForm.email || '未绑定邮箱' }}</span>
            </div>
          </div>
          <div class="skills-section" v-if="!isAdmin">
            <div class="section-title">技能标签</div>
            <div class="tags">
               <el-tag 
                 v-for="tag in skills" 
                 :key="tag" 
                 class="skill-tag" 
                 size="small"
                 closable
                 @close="handleRemoveSkill(tag)"
               >
                 {{ tag }}
               </el-tag>
               <el-tag class="skill-tag" type="info" size="small" effect="plain" @click="addSkill">+ 添加</el-tag>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 用户详细信息区域 -->
      <el-col :span="18">
        <el-card shadow="hover" class="content-card">
          <el-tabs v-model="activeTab">
            
            <!-- 公共：基本资料 -->
            <el-tab-pane label="基本资料" name="info">
               <el-form label-position="top" :model="userForm">
                 <el-row :gutter="20">
                   <el-col :span="12">
                     <el-form-item label="昵称">
                       <el-input v-model="userForm.nickname" />
                     </el-form-item>
                   </el-col>
                   <el-col :span="12">
                     <el-form-item label="真实姓名">
                       <el-input v-model="userForm.realName" />
                     </el-form-item>
                   </el-col>
                 </el-row>
                 <el-form-item label="个人简介">
                   <el-input type="textarea" :rows="4" v-model="userForm.bio" placeholder="介绍一下你的特长和经历..." />
                 </el-form-item>
                 <el-form-item>
                   <el-button type="primary" @click="saveProfile">保存修改</el-button>
                 </el-form-item>
               </el-form>
            </el-tab-pane>
            
            <!-- 学生特有：我的比赛 -->
            <el-tab-pane label="我的比赛" name="competitions" v-if="!isAdmin">
              <el-empty description="暂无比赛记录" v-if="myCompetitions.length === 0" />
              <el-timeline v-else>
                <el-timeline-item v-for="(comp, index) in myCompetitions" :key="index" :timestamp="comp.timestamp || '进行中'" placement="top" type="primary">
                  <el-card>
                    <h4>{{ comp.title }}</h4>
                    <p>状态：<el-tag :type="comp.status === '已结束' ? 'info' : 'success'">{{ comp.status || '进行中' }}</el-tag></p>
                    <p>担任角色：{{ comp.role }}</p>
                  </el-card>
                </el-timeline-item>
              </el-timeline>
            </el-tab-pane>

            <!-- 学生特有：我的组队 -->
            <el-tab-pane label="我的组队" name="teams" v-if="!isAdmin">
               <el-empty description="暂无组队信息" v-if="myTeams.length === 0">
                 <el-button type="primary" @click="$router.push('/team-building')">去组队大厅</el-button>
               </el-empty>
               <div v-else>
                 <el-card v-for="team in myTeams" :key="team.id" class="team-card mb-2">
                   <div class="team-header">
                     <span>{{ team.name }}</span>
                     <el-tag size="small">{{ team.role }}</el-tag>
                   </div>
                   <p>{{ team.desc }}</p>
                 </el-card>
               </div>
            </el-tab-pane>

            <!-- 管理员特有：系统通知 -->
            <el-tab-pane label="系统通知" name="notices" v-if="isAdmin">
               <el-alert title="系统维护通知：将于今晚 24:00 进行服务器升级" type="warning" show-icon style="margin-bottom: 10px;" />
               <el-alert title="新用户注册量激增，请关注服务器负载" type="info" show-icon />
            </el-tab-pane>

            <!-- 管理员特有：操作日志 -->
            <el-tab-pane label="操作日志" name="audit" v-if="isAdmin">
               <el-table :data="auditLogs" style="width: 100%">
                 <el-table-column prop="date" label="时间" width="180" />
                 <el-table-column prop="action" label="操作" width="180" />
                 <el-table-column prop="detail" label="详情" />
                 <el-table-column label="操作" width="100">
                    <template #default="scope">
                        <el-button 
                           v-if="scope.row.action === 'UPDATE_USER'" 
                           size="small" 
                           type="warning" 
                           @click="handleRollback(scope.row.id)"
                        >
                           回退
                        </el-button>
                    </template>
                 </el-table-column>
               </el-table>
            </el-tab-pane>

            <!-- 公共：安全设置 -->
            <el-tab-pane label="安全设置" name="security">
               <div class="security-item">
                 <div class="sec-info">
                   <div class="sec-title">登录密码</div>
                   <div class="sec-desc">已设置。定期修改密码可以保护账号安全。</div>
                 </div>
                 <el-button link type="primary" @click="passwordDialog = true">修改</el-button>
               </div>
               <el-divider />
               <div class="security-item">
                 <div class="sec-info">
                   <div class="sec-title">绑定邮箱</div>
                   <div class="sec-desc">当前邮箱：{{ userForm.email || '未绑定' }}</div>
                 </div>
                 <el-button link type="primary" @click="emailDialog = true">换绑</el-button>
               </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>

    <!-- Change Password Dialog -->
    <el-dialog v-model="passwordDialog" title="修改密码" width="400px">
       <el-form label-width="80px">
           <el-form-item label="旧密码">
               <el-input v-model="passwordForm.oldPassword" type="password" show-password />
           </el-form-item>
           <el-form-item label="新密码">
               <el-input v-model="passwordForm.newPassword" type="password" show-password />
           </el-form-item>
           <el-form-item label="确认密码">
               <el-input v-model="passwordForm.confirmPassword" type="password" show-password />
           </el-form-item>
       </el-form>
       <template #footer>
           <el-button @click="passwordDialog = false">取消</el-button>
           <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
       </template>
    </el-dialog>

    <!-- Change Email Dialog -->
    <el-dialog v-model="emailDialog" title="换绑邮箱" width="400px">
       <el-form label-width="80px">
           <el-form-item label="新邮箱">
               <el-input v-model="emailForm.newEmail" />
           </el-form-item>
       </el-form>
       <template #footer>
           <el-button @click="emailDialog = false">取消</el-button>
           <el-button type="primary" @click="handleChangeEmail">确认修改</el-button>
       </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { onBeforeRouteLeave } from 'vue-router'
import { School, Reading, Message } from '@element-plus/icons-vue'
import { useUserStore } from '../store'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const checkUnsavedParams = ['info'] // Tabs to check for changes

const isAdmin = computed(() => userStore.user?.role === 'admin' || userStore.user?.role === 'ROLE_ADMIN')
const roleDisplayText = computed(() => {
    const r = userStore.user?.role
    if (r === 'admin' || r === 'ROLE_ADMIN') return '系统管理员'
    if (r === 'teacher' || r === 'tutor' || r === 'ROLE_TEACHER' || r === 'ROLE_TUTOR') return '导师用户'
    return '学生用户'
})

const userForm = reactive({
  username: '',
  role: '',
  nickname: '',
  realName: '',
  school: '',
  major: '',
  email: '',
  bio: '',
  avatar: ''
})
const initialUserForm = ref('')

const isDirty = computed(() => {
    return initialUserForm.value && JSON.stringify(userForm) !== initialUserForm.value
})

const skills = ref(['Java', 'Vue.js', 'Spring Boot', 'MySQL', 'Python', '算法设计'])
// We don't track skills dirty state as requested? Only "Personal Info". Skills are in the left card or bottom... 
// Wait, prompt says "Personal info modification". Skills are saved separately or with profile?
// Current implementation: saveProfile sends skills too. 
// But skills are modified via separate tags UI.
// Let's stick to userForm being the main "Personal Info".

const myTeams = ref([])
const myCompetitions = ref([])

// Mock Data replaced by Real API
const auditLogs = ref([])

const fetchAuditLogs = async () => {
  try {
    const res = await api.get('/audit/logs')
    if (res.data) {
        auditLogs.value = res.data.map((l: any) => ({
            id: l.id,
            date: l.createdAt,
            action: l.action,
            detail: l.detail,
            canRollback: !!l.previousState
        }))
    }
  } catch (e) {
      console.error('Failed to fetch audit logs', e)
  }
}

const handleRollback = async (logId: number) => {
    ElMessageBox.confirm('确定要回退这条操作吗？此操作将覆盖当前用户信息。', '确认回退', {
        confirmButtonText: '确定回退',
        cancelButtonText: '取消',
        type: 'warning'
    }).then(async () => {
        try {
            await api.post(`/audit/${logId}/rollback`)
            ElMessage.success('操作已回退')
            fetchAuditLogs() // Refresh logs
        } catch(e: any) {
            ElMessage.error(e.response?.data || '回退失败')
        }
    })
}

const fetchTeams = async () => {
  if (!userStore.user?.id) return
  try {
    const res = await api.get(`/teams/user/${userStore.user.id}/detailed`)
    if (res.data) {
       myTeams.value = res.data.map((t:any) => ({
           id: t.id,
           name: t.name,
           role: t.role === 'leader' ? '队长' : '队员',
           desc: t.desc || '暂无描述',
           status: t.status,
           competitionName: t.competitionName
       }))

       // Derive competitions from teams
       const compMap = new Map()
       res.data.forEach((t:any) => {
           if (t.competitionName && t.competitionName !== '自主项目' && t.competitionName !== 'null') {
               // Key by competitionName to unique
               if (!compMap.has(t.competitionName)) {
                   compMap.set(t.competitionName, {
                       title: t.competitionName,
                       status: t.status === 'active' ? '进行中' : (t.status === 'archived' ? '已结束' : '组队中'),
                       role: t.role === 'leader' ? '队长' : '队员',
                       timestamp: '' // Could use created date if available
                   })
               }
           }
       })
       myCompetitions.value = Array.from(compMap.values())
    }
  } catch(e) {
      console.error('Fetch teams failed', e)
  }
}

const fetchProfile = async () => {
  if (!userStore.user?.id) return
  try {
    const res = await api.get('/users/profile', { params: { userId: userStore.user.id } })
    if (res.data) {
      const p = res.data
      userForm.nickname = p.displayName || userForm.nickname
      userForm.realName = p.realName || ''
      userForm.school = p.school || ''
      userForm.major = p.major || ''
      userForm.bio = p.bio || ''
      
      // Use email from backend response (real data)
      if (p.email) userForm.email = p.email
      // Fallback to store only if backend fetch failed to provide email
      else if (userStore.user.email) userForm.email = userStore.user.email

      if (p.avatar) userForm.avatar = p.avatar
      if (p.skills) {
        try { skills.value = JSON.parse(p.skills) } catch { }
      }
      
      // Save initial state for dirty check
      initialUserForm.value = JSON.stringify(userForm)
    }
  } catch (e) {
    console.log('Profile fetch error or empty', e)
  }
}

// Navigation Guard for Unsaved Changes
onBeforeRouteLeave((to, from, next) => {
    if (isDirty.value) {
        ElMessageBox.confirm('您的个人信息已修改但未保存，离开页面将丢失更改。', '信息未保存', {
            confirmButtonText: '保存并离开',
            cancelButtonText: '不保存',
            distinguishCancelAndClose: true,
            type: 'warning',
        })
        .then(async () => {
             // Save
             await saveProfile()
             next()
        })
        .catch((action) => {
             if (action === 'cancel') {
                 // Discard changes
                 next()
             } else {
                 // Close/Cancel dialog -> Stay
                 next(false)
             }
        })
    } else {
        next()
    }
})

onMounted(async () => {
  // Init form from store (basics)
  if (userStore.user) {
    userForm.username = userStore.user.username
    userForm.role = userStore.user.role || (isAdmin.value ? 'admin' : 'student')
    userForm.nickname = userStore.user.username 
    userForm.avatar = userStore.user.avatar
    // Email will be populated by fetchProfile now, or store if available
    userForm.email = userStore.user.email || '' 
    
    // Defaults
    userForm.school = '智赛理工大学'
    userForm.major = '软件工程'
    
    await fetchProfile()
    if (!isAdmin.value) {
        await fetchTeams()
    } else {
        await fetchAuditLogs()
    }
  }
})

// Password & Email Dialog Logic
const passwordDialog = ref(false)
const passwordForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

const handleChangePassword = async () => {
    if (passwordForm.newPassword !== passwordForm.confirmPassword) {
        ElMessage.warning('两次输入密码不一致')
        return
    }
    try {
        await api.post('/users/change-password', {
            userId: userStore.user.id,
            oldPassword: passwordForm.oldPassword,
            newPassword: passwordForm.newPassword
        })
        ElMessage.success('密码修改成功')
        passwordDialog.value = false
        passwordForm.oldPassword = ''
        passwordForm.newPassword = ''
        passwordForm.confirmPassword = ''
    } catch(e: any) {
        ElMessage.error(e.response?.data || '修改失败，请检查旧密码')
    }
}

const emailDialog = ref(false)
const emailForm = reactive({ newEmail: '' })

const handleChangeEmail = async () => {
    if(!emailForm.newEmail) return
    try {
        // Reuse generic user update: PUT /users/{id}
        // Backend expects Map<String, String> payload
        await api.put(`/users/${userStore.user.id}`, {
            email: emailForm.newEmail
        })
        ElMessage.success('邮箱修改成功')
        userForm.email = emailForm.newEmail
        emailDialog.value = false
        
        // Update store if needed? Ideally yes but refresh fixes it too.
        if (userStore.user) {
           userStore.user.email = emailForm.newEmail
           userStore.setSession(userStore.user, userStore.token)
        }
    } catch(e) { ElMessage.error('修改失败') }
}

const saveProfile = async () => {
  if (!userStore.user?.id) return
  try {
    const payload = {
      userId: userStore.user.id,
      displayName: userForm.nickname,
      realName: userForm.realName,
      school: userForm.school,
      major: userForm.major,
      bio: userForm.bio,
      avatar: userForm.avatar,
      skills: JSON.stringify(skills.value),
      year: 2023 // Default
    }
    await api.post('/users/profile', payload)
    ElMessage.success('个人资料保存成功')
    
    // Update initial state
    initialUserForm.value = JSON.stringify(userForm)
  } catch (e) {
    ElMessage.error('保存失败')
  }
}

const addSkill = () => {
  ElMessageBox.prompt('请输入新技能', '添加技能', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
  }).then(({ value }) => {
    if (value) {
      skills.value.push(value)
      ElMessage.success(`已添加技能: ${value}`)
    }
  }).catch(() => {})
}

const handleRemoveSkill = (skill: string) => {
    skills.value = skills.value.filter(s => s !== skill)
    ElMessage.info('技能已移除，请点击保存修改以生效')
}
</script>

<style scoped>
.page-container {
  padding: 20px 0;
}

.profile-card {
  text-align: center;
  padding-bottom: 20px;
}

.avatar-section {
  padding: 20px 0;
}

.username {
  margin: 15px 0 5px 0;
  font-size: 20px;
  color: #303133;
}

.role-tag {
  color: #909399;
  font-size: 14px;
  margin: 0;
}

.info-list {
  text-align: left;
  padding: 0 10px;
}

.info-item {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
  color: #606266;
  font-size: 14px;
}

.info-item .el-icon {
  margin-right: 10px;
  font-size: 16px;
}

.skills-section {
  text-align: left;
  padding: 10px 10px 0 10px;
}

.section-title {
  font-size: 14px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #303133;
}

.tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.content-card {
  min-height: 600px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
}

.sec-title {
  font-size: 16px;
  color: #303133;
  margin-bottom: 5px;
}

.sec-desc {
  font-size: 14px;
  color: #909399;
}
</style>





