<template>


  <div class="team-page">


    <div class="header-banner">


      <div class="inner">
        <h1>组队大厅</h1>
        <p v-if="userStore.user?.role === 'student'">寻找志同道合的队友，共同征战赛场</p>
        <p v-else-if="userStore.user?.role === 'teacher'">浏览学生团队，寻找潜力项目</p>
        <p v-else>管理所有参赛团队信息</p>
        <el-button v-if="userStore.user?.role === 'student'" type="primary" size="large" icon="Plus" @click="openPublishDialog">发布招募</el-button>
        <el-input v-if="userStore.user?.role === 'admin'" v-model="searchText" placeholder="输入队伍名或队长姓名查找..." style="max-width: 400px; margin-top: 20px;">
           <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
      </div>


    </div>





    <div class="main-content">


      <div class="toolbar">
        <div class="filter-group">
          <el-radio-group v-model="filterType" size="default" class="mb-2">
            <el-radio-button label="全部" />
            <el-radio-button label="竞赛组队" />
            <el-radio-button label="项目合作" />
            <el-radio-button label="学习交流" />
          </el-radio-group>
          
          <el-radio-group v-model="mentorFilter" size="default">
            <el-radio-button label="全部">全部状态</el-radio-button>
            <el-radio-button label="已有导师" />
            <el-radio-button label="未有导师" />
          </el-radio-group>
          
          <el-radio-group v-if="userStore.user?.role === 'admin'" v-model="adminFilter" size="default">
             <el-radio-button label="全部">所有队伍</el-radio-button>
             <el-radio-button label="待解散">待解散</el-radio-button>
          </el-radio-group>
        </div>
        
        <div class="search-box">
          <el-input v-model="searchText" placeholder="搜索关键词..." prefix-icon="Search" />
        </div>
      </div>





      <el-row :gutter="20" v-if="pagedTeams.length > 0">
        <el-col :span="8" v-for="team in pagedTeams" :key="team.id">
          <el-card shadow="hover" class="team-card">


            <template #header>


              <div class="card-header">


                <span class="team-title">{{ team.title }}</span>


                <el-tag :type="team.type === '竞赛组队' ? 'danger' : 'info'" size="small">{{ team.type }}</el-tag>


              </div>


            </template>


            


            <div class="card-body">


              <div class="info-row">


                <span class="label">目标赛事:</span>


                <span class="value">{{ team.competition }}</span>


              </div>


              <div class="info-row">
                <span class="label">当前人数:</span>
                <span class="value">{{ team.currentMembers }}/{{ team.maxMembers }}</span>
              </div>
              <div class="info-row">
                <span class="label">指导导师:</span>
                <span class="value" :class="team.mentor ? 'text-primary' : 'text-info'">
                   {{ team.mentor || '暂无' }}
                </span>
              </div>
              <div class="info-row">
                <span class="label">需求角色:</span>
                <div class="tags">


                  <el-tag v-for="role in team.neededRoles" :key="role" size="small" type="warning">{{ role }}</el-tag>


                </div>


              </div>


              <p class="desc">{{ team.description }}</p>


            </div>





            <div class="card-footer">
              <div class="leader">
                <el-avatar :size="24" :src="team.avatar" />
                <span class="name">{{ team.leader }}</span>
              </div>
              <template v-if="userStore.user?.role === 'admin'">
                <el-button type="info" link @click="showTeamInfo(team)">查看</el-button>
                <el-button type="danger" link @click="handleDelete(team)">
                    {{ team.deletionRequested ? '处理请求' : '删除' }}
                </el-button>
              </template>
              <template v-else-if="userStore.user?.role === 'teacher'">
                 <el-button type="primary" link @click="showTeamInfo(team)">查看详情</el-button>
              </template>
              <template v-else>
                 <div class="action-group">
                   <el-button text bg size="small" type="default" @click="showTeamInfo(team)">详情</el-button>
                   <el-button v-if="team.isMember" text bg size="small" type="success" @click="enterTeamWorkspace(team)">进入队伍</el-button>
                   <el-button v-if="team.isLeader && (!team.mentor || team.mentor === '暂无')" text bg size="small" type="warning" @click="openMentorDialog(team)">请求导师</el-button>
                   <el-button v-if="team.isLeader" text bg size="small" type="primary" @click="openJoinRequests(team)">审批申请</el-button>
                   <el-button v-if="!team.isMember && !team.isPending" text bg size="small" type="primary" @click="handleApply(team)">申请加入</el-button>
                   <el-button v-if="!team.isMember && team.isPending" text bg size="small" type="info" disabled>已申请</el-button>
                   <el-button v-if="team.isLeader && !team.deletionRequested" text bg size="small" type="danger" @click="handleDelete(team)">申请解散</el-button>
                   <el-button v-if="team.isLeader && team.deletionRequested" text bg size="small" type="info" disabled>解散审核中</el-button>
                 </div>
              </template>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-empty v-else description="暂无队伍" :image-size="200"></el-empty>
      
      <!-- Mentor Requests Panel for Teachers -->
      <div v-if="userStore.user?.role === 'teacher'" class="mentor-section">
          <el-divider content-position="left">待处理的指导申请</el-divider>
          <el-table :data="mentorRequests" style="width: 100%" empty-text="暂无申请">
              <el-table-column prop="name" label="队伍名称" />
              <el-table-column prop="leaderName" label="队长" />
              <el-table-column prop="competitionName" label="目标赛事" />
              <el-table-column label="操作">
                  <template #default="scope">
                      <el-button size="small" type="success" @click="handleMentorResponse(scope.row, 'APPROVED')">接受</el-button>
                      <el-button size="small" type="danger" @click="handleMentorResponse(scope.row, 'REJECTED')">拒绝</el-button>
                  </template>
              </el-table-column>
          </el-table>
          <el-divider />
      </div>

      <div class="pagination-wrapper" v-if="filteredTeams.length > 0">
        <el-pagination
          background
          layout="prev, pager, next"
          :total="filteredTeams.length"
          :page-size="pageSize"
          v-model:current-page="currentPage"
          class="mt-4"
        />
      </div>
    </div>

    <!-- Publish Dialog -->
    <el-dialog v-model="dialogVisible" title="发布招募" width="50%">
      <el-form label-width="100px">
        <el-form-item label="队伍名称">
          <el-input v-model="publishForm.title" placeholder="如：互联网+备战，缺后端" />
        </el-form-item>
        <el-form-item label="招募类型">
          <el-radio-group v-model="publishForm.type">
            <el-radio label="竞赛组队">竞赛组队</el-radio>
            <el-radio label="项目合作">项目合作</el-radio>
            <el-radio label="学习交流">学习交流</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="目标赛事" v-if="publishForm.type === '竞赛组队'">
          <el-select 
            v-model="publishForm.competition" 
            placeholder="搜索并选择目标赛事" 
            style="width: 100%"
            filterable
            allow-create
            default-first-option
          >
            <!-- 动态获取的赛事列表 -->
            <el-option 
                v-for="comp in allCompetitions" 
                :key="comp.id" 
                :label="comp.title" 
                :value="comp.title" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="预期人数">
          <el-input-number v-model="publishForm.maxMembers" :min="2" :max="10" />
        </el-form-item>
        <el-form-item label="需求角色">
          <el-input v-model="publishForm.neededRole" placeholder="如：后端开发、UI设计" />
        </el-form-item>
        <el-form-item label="详细描述">
          <el-input type="textarea" v-model="publishForm.description" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePublish">发布</el-button>
      </template>
    </el-dialog>

    <!-- Request Mentor Dialog -->
    <el-dialog v-model="mentorDialogVisible" title="选择指导老师" width="800px">
      <el-table :data="mentorsList" style="width: 100%">
        <el-table-column label="用户名" width="150">
           <template #default="scope">
             <el-link type="primary" @click="openMentorDetails(scope.row)">{{ scope.row.username }}</el-link>
           </template>
        </el-table-column>
        <el-table-column property="displayName" label="显示名" width="150" />
        <el-table-column property="major" label="专业/方向" />
        <el-table-column label="操作" width="120">
           <template #default="scope">
             <el-button type="primary" size="small" @click="submitMentorRequest(scope.row)">选择</el-button>
           </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- Mentor Details Dialog -->
    <el-dialog v-model="mentorDetailsVisible" title="导师详情" width="500px">
      <div v-if="currentMentor" class="mentor-details">
        <p><strong>用户名：</strong> {{ currentMentor.username }}</p>
        <p><strong>姓名：</strong> {{ currentMentor.displayName || '未设置' }}</p>
        <p><strong>专业/方向：</strong> {{ currentMentor.major || '未填写' }}</p>
        <p><strong>邮箱：</strong> {{ currentMentor.email }}</p>
        <div class="bio-section">
            <strong>个人简介：</strong>
            <p class="bio-text">{{ currentMentor.bio || '暂无简介' }}</p>
        </div>
        <div v-if="currentMentor.skills">
             <strong>擅长领域：</strong>
             <div class="mt-1">
                 <el-tag v-for="tag in parseSkills(currentMentor.skills)" :key="tag" class="mr-1 mb-1">{{ tag }}</el-tag>
             </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="mentorDetailsVisible = false">关闭</el-button>
        <el-button type="primary" @click="selectMentorFromDetails">选择该导师</el-button>
      </template>
    </el-dialog>

    <!-- Join Requests Dialog -->
    <el-dialog v-model="joinRequestsVisible" title="入队申请处理" width="600px">
      <el-table :data="joinRequestsList" style="width: 100%" empty-text="暂无申请">
        <el-table-column prop="username" label="申请人" width="150" />
        <el-table-column prop="message" label="申请信息" /> 
        <el-table-column label="操作">
          <template #default="scope">
            <el-button type="success" size="small" @click="handleJoinRequest(scope.row, true)">同意</el-button>
            <el-button type="danger" size="small" @click="handleJoinRequest(scope.row, false)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- Team Info Dialog -->
    <el-dialog v-model="teamInfoDialogVisible" title="队伍详细信息" width="600px">
      <div v-if="currentTeamInfo" class="team-info-content">
         <div class="mb-2"><p><strong>队伍名称:</strong> {{ currentTeamInfo.title }}</p></div>
         <div class="mb-2"><p><strong>队长:</strong> {{ currentTeamInfo.leader }}</p></div>
         <div class="mb-2"><p><strong>目标赛事:</strong> {{ currentTeamInfo.competition }}</p></div>
         <div class="mb-2"><p><strong>指导导师:</strong> <span :class="currentTeamInfo.mentor ? 'text-primary' : 'text-info'">{{ currentTeamInfo.mentor || '暂无' }}</span></p></div>
         <div class="mb-2"><p><strong>描述:</strong> {{ currentTeamInfo.description }}</p></div>
         
         <el-divider content-position="left">团队成员</el-divider>
         <el-table :data="currentTeamMembers" style="width: 100%" stripe empty-text="暂无成员信息">
             <el-table-column prop="username" label="用户名" />
             <el-table-column prop="role" label="队内角色" width="120">
                 <template #default="scope">
                     <el-tag :type="scope.row.role === 'leader' ? 'danger' : 'success'" effect="plain">
                         {{ scope.row.role === 'leader' ? '队长' : '成员' }}
                     </el-tag>
                 </template>
             </el-table-column>
         </el-table>
      </div>
      <template #footer>
        <el-button @click="teamInfoDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { Search, Plus, User, Timer, Trophy } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store'
import api from '../utils/api'

const router = useRouter()
const userStore = useUserStore()

const allCompetitions = ref<any[]>([])

const fetchAllCompetitions = async () => {
    try {
        const res = await api.get('/competitions')
        if (res.data) {
            allCompetitions.value = res.data
        }
    } catch(e) {
        console.error("Failed to fetch competitions", e)
    }
}

const mentorDialogVisible = ref(false)
const mentorsList = ref([])
const currentOperatingTeam = ref<any>(null)
const mentorRequests = ref([])

// Mentor Details Logic
const mentorDetailsVisible = ref(false)
const currentMentor = ref<any>(null)

const openMentorDetails = (mentor: any) => {
    currentMentor.value = mentor
    mentorDetailsVisible.value = true
}

const selectMentorFromDetails = () => {
    if (currentMentor.value) {
        submitMentorRequest(currentMentor.value)
        mentorDetailsVisible.value = false
    }
}

const parseSkills = (jsonStr: string) => {
    if (!jsonStr) return []
    try {
        const parsed = JSON.parse(jsonStr)
        return Array.isArray(parsed) ? parsed : []
    } catch {
        return []
    }
}

// Join Requests Logic
const joinRequestsVisible = ref(false)
const joinRequestsList = ref([])

const openJoinRequests = async (team: any) => {
    try {
        const res = await api.get(`/teams/${team.id}/requests`)
        joinRequestsList.value = res.data.filter((r:any) => r.status === 'PENDING')
        joinRequestsVisible.value = true
    } catch(e) {
        ElMessage.error('获取申请列表失败')
    }
}

const handleJoinRequest = async (req: any, approve: boolean) => {
    try {
        await api.post(`/teams/requests/${req.id}/respond?approve=${approve}`)
        ElMessage.success('操作成功')
        joinRequestsList.value = joinRequestsList.value.filter((r:any) => r.id !== req.id)
    } catch(e) {
        ElMessage.error('操作失败')
    }
}

const openMentorDialog = async (team: any) => {
    currentOperatingTeam.value = team
    try {
        const res = await api.get('/users/teachers')
        mentorsList.value = res.data
        mentorDialogVisible.value = true
    } catch (e) {
        ElMessage.error('无法获取导师列表')
    }
}

const submitMentorRequest = async (mentor: any) => {
    if(!currentOperatingTeam.value) return
    try {
        await api.post(`/teams/${currentOperatingTeam.value.id}/request-mentor?mentorId=${mentor.id}`)
        ElMessage.success(`已向 ${mentor.displayName} 发送请求`)
        mentorDialogVisible.value = false
        // refresh
        fetchTeams()
    } catch(e) {
        ElMessage.error('请求失败')
    }
}

const fetchMentorRequests = async () => {
    if (userStore.user?.role !== 'teacher') return;
    
    try {
        const res = await api.get(`/teams/mentor-requests?mentorId=${userStore.user.id}`)
        if (res.data && Array.isArray(res.data)) {
            mentorRequests.value = res.data.map((item: any) => {
                let meta: any = {};
                try {
                    if (typeof item.metadata === 'string') {
                        meta = JSON.parse(item.metadata);
                    } else {
                        meta = item.metadata || {};
                    }
                } catch(e) { 
                    meta = {};
                }
                
                return {
                    id: item.id,
                    name: item.name,
                    leaderName: meta.leaderName || 'Unknown',
                    competitionName: meta.competitionName || 'Unknown'
                }
            })
        }
    } catch(e) {
        console.error('Fetch requests error', e)
    }
}

const handleMentorResponse = async (team: any, status: string) => {
    try {
        await api.post(`/teams/${team.id}/respond-mentor?mentorId=${userStore.user.id}&status=${status}`)
        ElMessage.success(status === 'APPROVED' ? '已接受指导请求' : '已拒绝')
        fetchMentorRequests()
        fetchTeams()
    } catch(e) {
        ElMessage.error('操作失败')
    }
}

const dialogVisible = ref(false)
const currentPage = ref(1)
const pageSize = ref(6)

const publishForm = reactive({
  title: '',
  type: '竞赛组队',
  competition: '',
  maxMembers: 3,
  neededRole: '',
  description: ''
})

const teamInfoDialogVisible = ref(false)
const currentTeamInfo = ref<any>({})
const currentTeamMembers = ref<any[]>([])

const showTeamInfo = async (team: any) => {
  currentTeamInfo.value = team
  teamInfoDialogVisible.value = true
  currentTeamMembers.value = []
  try {
      const res = await api.get(`/teams/${team.id}/members`)
      if(res.data) {
          currentTeamMembers.value = res.data
      }
  } catch(e) { console.error(e) }
}

const filterType = ref('全部')
const mentorFilter = ref('全部')
const adminFilter = ref('全部')
const searchText = ref('')





const teams = ref<any[]>([])

// Check if user is a member of any team (Need API support or fetch all user's teams)
// For now, we can check if user is the leader or if we fetch members data.
// Simpler: assume the frontend logic is just frontend for now, or fetch user's projects to verify membership.
// Since we don't have a "am I a member" API on each team without extra calls, let's just check leader for now
// OR better: fetch user's projects to know which teams they are in.
const myTeamIds = ref<number[]>([])
const myPendingTeamIds = ref<number[]>([])

const fetchTeams = async () => {
    try {
        if (userStore.user) {
             // Get my memberships
             try {
                const membersRes = await api.get(`/teams/my-memberships?userId=${userStore.user.id}`)
                if (membersRes.data) {
                    myTeamIds.value = membersRes.data.map((m:any) => m.teamId)
                }
             } catch(e) { console.error("Fetch memberships failed", e)}

             // Get my requests
             try {
                const reqRes = await api.get(`/teams/my-requests?userId=${userStore.user.id}`)
                if (reqRes.data) {
                    // Filter pending requests
                    myPendingTeamIds.value = reqRes.data
                        .filter((r:any) => r.status === 'PENDING')
                        .map((r:any) => r.teamId)
                }
             } catch(e) { console.error("Fetch requests failed", e)}
        }
        
        const res = await api.get('/teams');
        if (res.data && res.data.length > 0) {
            teams.value = res.data.map((t: any) => {
                let metadata: any = {};
                try {
                    if (t.metadata) {
                         metadata = typeof t.metadata === 'string' ? JSON.parse(t.metadata) : t.metadata;
                    }
                } catch (e) {
                    console.error("Failed to parse metadata", e);
                }
                if (!metadata) metadata = {};
                
                const leaderName = metadata.leaderName || 'Unknown';
                // Use loose equality (==) to handle potential string/number mismatch in IDs
                const isLeader = userStore.user?.id == t.leaderId;
                return {
                    id: t.id,
                    leaderId: t.leaderId,
                    title: t.name,
                    leader: leaderName,
                    avatar: metadata.avatar || '',
                    type: metadata.type || '其他',
                    competition: metadata.competitionName || '未指定',
                    currentMembers: metadata.currentMembers || 1,
                    maxMembers: metadata.maxMembers || 3,
                    neededRoles: metadata.neededRoles || [],
                    description: metadata.description || '暂无描述',
                    mentor: metadata.mentor || '',
                    isLeader: isLeader,
                    isMember: myTeamIds.value.includes(t.id) || isLeader,
                    isPending: myPendingTeamIds.value.includes(t.id),
                    deletionRequested: t.deletionRequested
                };
            });
        } else {
             teams.value = [];
        }
    } catch (e) {
        console.error("Fetch teams failed", e);
        teams.value = [];
    }
}

const filteredTeams = computed(() => {
  return teams.value.filter(team => {
    const matchType = filterType.value === '全部' || team.type === filterType.value;
    
    // Mentor Filter Logic
    const matchMentor = mentorFilter.value === '全部' || 
                        (mentorFilter.value === '已有导师' && team.mentor && team.mentor.trim() !== '') ||
                        (mentorFilter.value === '未有导师' && (!team.mentor || team.mentor.trim() === ''));

    const matchText = !searchText.value || 
                      team.title.includes(searchText.value) || 
                      team.competition.includes(searchText.value);
    
    const matchAdmin = adminFilter.value === '全部' || 
                       (adminFilter.value === '待解散' && team.deletionRequested);

    return matchType && matchMentor && matchText && matchAdmin;
  })
})

onMounted(() => {
    fetchTeams();
    fetchAllCompetitions();
    if(userStore.user?.role === 'teacher') {
        fetchMentorRequests()
    }
})

watch(() => userStore.user?.id, () => {
    fetchTeams()
})

const pagedTeams = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredTeams.value.slice(start, end)
})

const openPublishDialog = () => {
  publishForm.title = ''
  publishForm.competition = ''
  publishForm.maxMembers = 3
  publishForm.neededRole = ''
  publishForm.description = ''
  dialogVisible.value = true
}

const handlePublish = async () => {
  if (!publishForm.title || !publishForm.description) {
    ElMessage.warning('请补全队伍信息')
    return
  }

  const newTeam = {
      name: publishForm.title,
      status: 'OPEN',
      leaderId: userStore.user?.id || null, // Send Leader ID
      metadata: JSON.stringify({
          type: publishForm.type,
          competitionName: publishForm.competition || '无',
          maxMembers: publishForm.maxMembers,
          currentMembers: 1, // default creator only
          neededRoles: [publishForm.neededRole || '通用队友'],
          description: publishForm.description,
          leaderName: userStore.user?.username || '我',
          avatar: userStore.user?.avatar || '',
          mentor: ''
      })
  }
  
  try {
      await api.post('/teams', newTeam)
      ElMessage.success('发布成功')
      dialogVisible.value = false
      fetchTeams()
  } catch(e) {
      console.error(e)
      ElMessage.error('发布失败')
  }
}

const handleApply = async (team: any) => {
  try {
      if (!userStore.user) {
          ElMessage.warning('请先登录');
          return;
      }
      // Join as 'member'
      await api.post(`/teams/${team.id}/join?userId=${userStore.user.id}`)
      ElMessage.success(`已向【${team.title}】发送加入申请，等待队长审核`)
      // Refresh to update member count if we tracked it in real-time, 
      // but metadata 'currentMembers' is just JSON, so we might not see immediate update unless backend updates JSON.
      fetchTeams()
  } catch (e:any) {
      if (e.response && e.response.data && typeof e.response.data === 'string') {
           if (e.response.data.includes('pending')) {
               ElMessage.warning('您已发送过申请，请等待审核');
           } else if (e.response.data.includes('already a member')) {
               ElMessage.warning('您已在该队伍中');
           } else {
               // 包含 "人员已满" 或其他后端错误
               ElMessage.error(e.response.data);
           }
      } else {
           console.error(e)
           ElMessage.error('加入申请失败')
      }
  }
}

const enterTeamWorkspace = (team: any) => {
    // Navigate to Project Collaboration page
    // In real app, might pass teamId to filter specific project workspace
    router.push('/project-collaboration')
}

const handleDelete = (team: any) => {
  const isAdmin = userStore.user?.role === 'admin'
  const message = isAdmin 
      ? (team.deletionRequested ? '该队伍已申请解散，确定要永久删除吗？' : '确定要删除该队伍吗？')
      : '确定要申请解散队伍吗？需管理员审核。'
  
  ElMessageBox.confirm(message, '提示', {
    type: 'warning'
  }).then(async () => {
    try {
        if (isAdmin) {
            await api.delete(`/teams/${team.id}`)
            ElMessage.success('已删除')
        } else {
            await api.post(`/teams/${team.id}/request-deletion`)
            ElMessage.success('已提交解散申请')
        }
        fetchTeams()
    } catch(e: any) {
        console.error(e)
        const msg = e.response?.data?.message || e.response?.data || '操作失败'
        ElMessage.error(msg)
    }
  }).catch(() => {})
}
</script>





<style scoped>


.team-page {


  background-color: #f5f7fa;


  min-height: calc(100vh - 60px);


}

.mb-2 {
  margin-right: 16px;
}





.header-banner {


  background: white;


  padding: 40px 0;


  border-bottom: 1px solid #eee;


  display: flex;


  justify-content: center;


}


.header-banner .inner {


  text-align: center;


}


.header-banner h1 {


  margin: 0 0 10px 0;


  font-size: 28px;


  color: #303133;


}


.header-banner p {


  color: #909399;


  margin-bottom: 20px;


}





.main-content {


  max-width: 1200px;


  margin: 0 auto;


  padding: 40px 20px;


}





.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  flex-wrap: wrap;
  gap: 10px;
}

.filter-group {
    display: flex;
    gap: 10px;
    flex-wrap: wrap;
}


.search-box {


  width: 300px;


}





.team-card {


  margin-bottom: 20px;


  border-radius: 8px;


}


.card-header {


  display: flex;


  justify-content: space-between;


  align-items: center;


}


.team-title {


  font-weight: bold;


  font-size: 16px;


  white-space: nowrap;


  overflow: hidden;


  text-overflow: ellipsis;


  max-width: 70%;


}





.card-body {


  min-height: 160px;


}


.info-row {


  display: flex;


  margin-bottom: 10px;


  font-size: 14px;


}


.label {


  color: #909399;


  width: 70px;


  flex-shrink: 0;


}


.value {


  color: #303133;


}


.tags {


  display: flex;


  flex-wrap: wrap;


  gap: 5px;


}


.desc {


  color: #606266;


  font-size: 13px;


  line-height: 1.5;


  margin-top: 15px;


  display: -webkit-box;


  -webkit-line-clamp: 3;


  -webkit-box-orient: vertical;


  overflow: hidden;


}





.card-footer {


  margin-top: 20px;


  padding-top: 15px;


  border-top: 1px solid #f2f6fc;


  display: flex;


  justify-content: space-between;


  align-items: center;


}


.leader {


  display: flex;


  align-items: center;


}


.leader .name {
  margin-left: 8px;
  font-size: 12px;
  color: #909399;
}

.pagination-wrapper {
  display: flex;
  justify-content: center;
  margin-top: 20px;
}

.action-group {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  justify-content: flex-end;
}

.action-group .el-button + .el-button {
  margin-left: 0;
}

.team-info-content p {
    margin-bottom: 12px;
    line-height: 1.5;
}
</style>