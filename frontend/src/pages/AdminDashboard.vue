<template>


  <div class="admin-container">


    <el-tabs type="border-card" class="admin-tabs">


      <el-tab-pane label="工作台">


        <div class="dashboard-overview">


          <el-row :gutter="20">


            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <template #header>用户总数</template>
                <div class="stat-value">{{ stats.userCount }}</div>
                <div class="stat-trend text-success">活跃</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <template #header>竞赛项目</template>
                <div class="stat-value">{{ stats.compCount }}</div>
                <div class="stat-trend text-primary">进行中 {{ stats.activeCompCount }}</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <template #header>待审核/删除队伍</template>
                <div class="stat-value text-danger">{{ stats.pendingTeamCount }}</div>
                <div class="stat-trend">急需处理</div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card shadow="hover" class="stat-card">
                <template #header>项目总数</template>
                <div class="stat-value">{{ stats.projectCount }}</div>
                <div class="stat-trend text-success">持续增长</div>
              </el-card>
            </el-col>
          </el-row>

          <div class="audit-section">
            <h3>待办事项 (申请解散的队伍)</h3>
            <el-table :data="todoList" style="width: 100%" empty-text="暂无待办事项">
              <el-table-column prop="type" label="类型" width="120">
                <template #default="scope">
                  <el-tag type="danger">{{ scope.row.type }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="content" label="内容概要" />
              <el-table-column prop="user" label="申请人" width="150" />
              <el-table-column prop="date" label="申请时间" width="180" />
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button type="danger" link @click="handleDeleteTeam(scope.row.realId)">批准删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>


        </div>


      </el-tab-pane>





      <el-tab-pane label="用户管理">


        <div class="table-toolbar">


          <el-input placeholder="搜索用户..." class="search-box" prefix-icon="Search" />


          <el-button type="primary" @click="createUserDialog = true">新增用户</el-button>


        </div>


        <el-table :data="users" stripe style="width: 100%">


          <el-table-column type="index" label="序号" width="60" />


          <el-table-column prop="username" label="用户名" width="150" />


          <el-table-column prop="role" label="角色" width="120">


             <template #default="scope">


               <el-tag :type="scope.row.role === 'admin' ? 'danger' : ''">{{ scope.row.role }}</el-tag>


             </template>


          </el-table-column>


          <el-table-column prop="email" label="邮箱" />


          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-switch v-model="scope.row.status" @change="handleToggleStatus(scope.row)" />
            </template>
          </el-table-column>


          <el-table-column label="操作" width="220">
            <template #default="scope">
              <el-button size="small" @click="handleEditUser(scope.row)">编辑</el-button>
              <el-button size="small" type="warning" @click="handleResetPassword(scope.row)">重置密码</el-button>
              <el-button size="small" type="danger" @click="handleDeleteUser(scope.row)">删除</el-button>
            </template>
          </el-table-column>


        </el-table>


      </el-tab-pane>





      <el-tab-pane label="竞赛发布管理">
        <div class="table-toolbar">
          <el-button type="primary" @click="fetchCompetitions">刷新列表</el-button>
          <el-button type="success" @click="router.push('/competitions')">前往竞赛大厅发布</el-button>
        </div>
        
        <el-table :data="competitions" stripe style="width: 100%">
          <el-table-column type="index" label="序号" width="60" />
          <el-table-column prop="title" label="竞赛名称" />
          <el-table-column prop="status" label="状态" width="100">
             <template #default="scope">
               <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'info'">{{ scope.row.status }}</el-tag>
             </template>
          </el-table-column>
          <el-table-column prop="organizerId" label="主办方ID" width="100" />
          <el-table-column label="操作" width="180">
            <template #default="scope">
              <el-button size="small" type="danger" @click="handleOffline(scope.row)">下架</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- Create User Dialog -->
    <el-dialog v-model="createUserDialog" title="新增用户" width="500px">
        <el-form label-width="80px">
            <el-form-item label="用户名">
                <el-input v-model="userForm.username" placeholder="建议使用学号" />
            </el-form-item>
            <el-form-item label="邮箱">
                <el-input v-model="userForm.email" />
            </el-form-item>
            <el-form-item label="密码">
                <el-input v-model="userForm.password" type="password" show-password />
            </el-form-item>
            <el-form-item label="角色">
                <el-select v-model="userForm.role" style="width: 100%">
                    <el-option label="学生 (student)" value="student" />
                    <el-option label="教师/导师 (teacher)" value="teacher" />
                </el-select>
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="createUserDialog = false">取消</el-button>
            <el-button type="primary" @click="handleCreateUser">创建</el-button>
        </template>
    </el-dialog>

    <!-- Edit User Dialog -->
    <el-dialog v-model="editUserDialog" title="编辑用户" width="500px">
        <el-form label-width="80px">
            <el-form-item label="用户名">
                <el-input v-model="editForm.username" />
            </el-form-item>
            <el-form-item label="邮箱">
                <el-input v-model="editForm.email" />
            </el-form-item>
            <el-form-item label="角色">
                <el-select v-model="editForm.role" style="width: 100%">
                    <el-option label="学生 (student)" value="student" />
                    <el-option label="教师/导师 (teacher)" value="teacher" />
                    <el-option label="管理员 (admin)" value="admin" />
                </el-select>
            </el-form-item>
             <el-form-item label="状态">
                <el-switch v-model="editForm.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="editUserDialog = false">取消</el-button>
            <el-button type="primary" @click="handleUpdateUser">保存</el-button>
        </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import api from '../utils/api'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

const router = useRouter() // Add router

interface Competition {
  id: number
  title: string
  status: string
  organizerId: number
}

const competitions = ref<Competition[]>([])
const users = ref<any[]>([])
const todoList = ref<any[]>([])
const stats = reactive({
  userCount: 0,
  compCount: 0,
  activeCompCount: 0,
  pendingTeamCount: 0,
  projectCount: 0
})

// Create User Form
const createUserDialog = ref(false)
const userForm = reactive({
    username: '',
    password: '',
    email: '',
    role: 'student'
})

const handleCreateUser = async () => {
    if(!userForm.username || !userForm.password) {
        ElMessage.warning('用户名和密码必填')
        return
    }
    
    try {
        // Use auth/register endpoint as it handles role logic
        // Use userForm.role directly from the form
        await api.post('/auth/register', {
            username: userForm.username,
            password: userForm.password,
            email: userForm.email,
            role: userForm.role, 
            password_confirm: userForm.password
        })
        ElMessage.success('用户创建成功')
        createUserDialog.value = false
        // Reset form
        userForm.username = ''
        userForm.password = ''
        userForm.email = ''
        userForm.role = 'student'
        // Refresh list
        fetchDashboardData()
    }catch(e:any) {
        const msg = e.response?.data?.message || '创建失败'
        ElMessage.error(msg)
    }
}

// Edit User Form
const editUserDialog = ref(false)
const editForm = reactive({
    id: 0,
    username: '',
    email: '',
    role: '',
    status: 1
})

const handleEditUser = (row: any) => {
    editForm.id = row.id
    editForm.username = row.username
    editForm.email = row.email === '未填写' ? '' : row.email
    editForm.role = row.role
    editForm.status = row.status ? 1 : 0
    editUserDialog.value = true
}

const handleUpdateUser = async () => {
    try {
        await api.put(`/users/${editForm.id}`, {
            username: editForm.username,
            email: editForm.email,
            role: editForm.role,
            status: String(editForm.status) // Backend expects Map<String, String> so convert to string
        })
        ElMessage.success('更新成功')
        editUserDialog.value = false
        fetchDashboardData()
    } catch(e) { 
        ElMessage.error('更新失败') 
    }
}

const handleResetPassword = (row: any) => {
    ElMessageBox.confirm(
        `确定要重置用户 "${row.username}" 的密码为 123456 吗？`,
        '重置密码',
        { type: 'warning' }
    ).then(async () => {
        try {
            await api.put(`/users/${row.id}/reset-password`)
            ElMessage.success('密码重置成功')
        } catch(e) { ElMessage.error('重置失败') }
    }).catch(() => {})
}

const formatRole = (roleStr: string) => {
    if(!roleStr) return 'user'
    if(roleStr.includes('ROLE_ADMIN')) return 'admin'
    if(roleStr.includes('ROLE_TEACHER') || roleStr.includes('ROLE_TUTOR')) return 'teacher'
    return 'user'
}

const fetchDashboardData = async () => {
    // 1. Users
    try {
        const res = await api.get('/users')
        if (res.data) {
            users.value = res.data.map((u:any) => ({
                id: u.id,
                username: u.username,
                role: formatRole(u.role),
                email: u.email || '未填写',
                status: u.status === 1 || u.status === undefined // Default active if undefined
            }))
            stats.userCount = users.value.length
        }
    } catch (e) { console.error('Fetch users error', e) }

    // 2. Competitions
    try {
        const res = await api.get('/competitions')
        if (res.data) {
            competitions.value = res.data
            // Count all competitions
            // stats.compCount = res.data.length
            // Count NOT OFFLINE for display
            stats.compCount = res.data.filter((c:any) => c.status !== 'OFFLINE').length
            stats.activeCompCount = res.data.filter((c:any) => c.status === 'ACTIVE').length
        }
    } catch (e) { console.error('Fetch competitions error', e) }
    
    // 3. Teams (Pending Deletion)
    try {
        const res = await api.get('/teams')
        if(res.data) {
            const pending = res.data.filter((t:any) => t.deletionRequested)
            stats.pendingTeamCount = pending.length
            // Metadata parsing is needed if team leader name is in metadata
            todoList.value = pending.map((t:any) => {
                let leaderName = '未知队长'
                try {
                    const meta = JSON.parse(t.metadata || '{}')
                    if(meta.leaderName) leaderName = meta.leaderName
                } catch(e){}
                
                // Format date manually if needed, or use t.updatedAt / t.createdAt of request
                // The endpoint GET /teams returns basic info. If deletionRequested is flag, we assume request time is recent or check updatedAt
                let requestTime = '刚刚'
                if(t.updatedAt) {
                    try {
                        const d = new Date(t.updatedAt)
                        requestTime = d.toLocaleString()
                    } catch(e){}
                }

                return {
                    type: '申请解散',
                    content: `队伍 "${t.name}" 申请解散`,
                    user: leaderName,
                    date: requestTime, 
                    realId: t.id
                }
            })
        }
    } catch(e) { console.error('Fetch teams error', e) }

    // 4. Projects
    try {
        const res = await api.get('/projects')
        const allTeams = await api.get('/teams')
        // Count projects as long as their team exists in DB (including pending deletion)
        const validTeamIds = new Set(allTeams.data.map((t:any) => t.id))
        
        if(res.data) {
            const activeProjects = res.data.filter((p:any) => validTeamIds.has(p.teamId))
            stats.projectCount = activeProjects.length
        }
    } catch(e) {}
}

const fetchCompetitions = async () => {
  // Alias to refresh dashboard
  fetchDashboardData()
}

const handleOffline = (row: Competition) => {
  ElMessageBox.confirm(
    `确定要下架竞赛 "${row.title}" 吗？（下架后将在列表中标记为 OFFICE/ARCHIVED，但不会删除数据）`,
    '下架确认',
    {
      confirmButtonText: '仅下架',
      cancelButtonText: '取消',
      type: 'warning',
      distinguishCancelAndClose: true
    }
  ).then(async () => {
    try {
      const fullRes = await api.get(`/competitions/${row.id}`)
      const competitionData = fullRes.data
      competitionData.status = 'OFFLINE'
      await api.put(`/competitions/${row.id}`, competitionData)
      ElMessage.success('已下架，数据已保留')
      fetchDashboardData()
    } catch (error) {
      console.error(error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleDeleteTeam = async (id: number) => {
    try {
        await api.delete(`/teams/${id}`)
        ElMessage.success('已批准删除')
        fetchDashboardData()
    } catch(e) { ElMessage.error('操作失败') }
}

const handleDeleteUser = async (row: any) => {
    try {
        await ElMessageBox.confirm(
            `确定要删除用户 "${row.username}" 吗？此操作不可逆，且可能导致关联数据错误。`,
            '危险操作',
            {
                confirmButtonText: '确定删除',
                cancelButtonText: '取消',
                type: 'warning'
            }
        )
        await api.delete(`/users/${row.id}`)
        ElMessage.success('用户已删除')
        users.value = users.value.filter(u => u.id !== row.id)
        stats.userCount--
    } catch(e: any) {
        if(e !== 'cancel') {
            console.error(e)
            ElMessage.error('删除失败，可能存在关联数据')
        }
    }
}

const handleToggleStatus = async (row: any) => {
    try {
        const newStatus = row.status ? 1 : 0
        await api.put(`/users/${row.id}/status?status=${newStatus}`)
        ElMessage.success('用户状态已更新')
    } catch(e) {
        ElMessage.error('更新失败')
        row.status = !row.status 
    }
}

const handleCreateSample = async () => {
  try {
     await api.post('/competitions', {
       title: '示例竞赛：第' + Math.floor(Math.random() * 100) + '届创新挑战赛',
       status: 'ACTIVE',
       organizerId: 1,
       registrationStart: new Date(),
       registrationEnd: new Date(new Date().getTime() + 86400000 * 30) // +30 days
     })
     ElMessage.success('已发布一个测试竞赛')
     fetchDashboardData()
  } catch (err) {
    ElMessage.error('发布失败')
  }
}

onMounted(() => {
  fetchDashboardData()
})


</script>





<style scoped>


.admin-container {


  padding: 20px;


}





.admin-tabs {


  min-height: 600px;


}





.stat-card {


  text-align: center;


}





.stat-value {


  font-size: 28px;


  font-weight: bold;


  margin: 10px 0;


  color: #303133;


}





.stat-trend {


  font-size: 14px;


  color: #909399;


}





.text-success { color: #67C23A; }


.text-danger { color: #F56C6C; }


.text-primary { color: #409EFF; }





.audit-section {


  margin-top: 30px;


}


.audit-section h3 {


  border-left: 4px solid #409EFF;


  padding-left: 10px;


  margin-bottom: 20px;


}





.table-toolbar {


  margin-bottom: 20px;


  display: flex;


  justify-content: space-between;


}





.search-box {


  width: 300px;


}


</style>





