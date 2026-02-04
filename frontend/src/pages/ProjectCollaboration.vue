<template>


  <div class="project-page">


    <div class="page-header">


      <div class="inner">


        <h1>项目协作</h1>


        <p>高效管理你的竞赛项目，记录每一次进步</p>


      </div>


    </div>





    <div class="main-content">


      <div class="toolbar">


        <h2 class="title">{{ isTeacher ? '指导项目' : (isAdmin ? '所有项目归档' : '我的项目') }}</h2>


        <el-button v-if="isStudent" type="primary" icon="Plus" @click="$router.push('/team-building')">新建项目（去组队）</el-button>
        <el-button v-if="isAdmin" type="warning" icon="DataAnalysis">导出归档</el-button>


      </div>





      <el-row :gutter="20">


        <el-col :span="6" v-for="project in projects" :key="project.id">


          <el-card shadow="hover" class="project-card" @click="goToProjectDetail(project)" style="cursor: pointer">


            <template #header>


              <div class="card-header">


                <span class="p-title">{{ project.name }}</span>


                <el-dropdown v-if="!isTeacher">
                  <el-icon class="more-btn"><MoreFilled /></el-icon>
                  <template #dropdown>
                     <el-dropdown-menu>
                       <el-dropdown-item v-if="isStudent || isAdmin">编辑</el-dropdown-item>
                       <el-dropdown-item v-if="isStudent || isAdmin">归档</el-dropdown-item>
                       <el-dropdown-item v-if="isAdmin" divided>删除</el-dropdown-item>
                     </el-dropdown-menu>
                  </template>
                </el-dropdown>
                <el-tag v-else size="small" type="success">指导中</el-tag>
              </div>
            </template>


            


            <div class="p-body">


              <div class="progress-section">


                <span>进度</span>


                <el-progress :percentage="project.progress" :color="customColorMethod" />


              </div>


              <p class="last-active">最近更新: {{ project.lastActive }}</p>


              


              <div class="members">


                <el-avatar v-for="m in project.members" :key="m" :size="24" :src="m" class="member-avatar" />


                 <div class="more-members" v-if="project.memberCount > 3">+{{ project.memberCount - 3 }}</div>


              </div>


            </div>


            


             <div class="p-footer">
               <el-button text bg size="small" type="primary" v-if="isTeacher" @click.stop="handleProjectRate(project)">项目评优</el-button>
               <template v-if="isStudent">
                 <el-button text bg size="small">进入工作台</el-button>
                 <el-button v-if="!project.mentor && project.leaderId === userStore.user?.id" text bg size="small" type="warning" @click.stop="findMentor(project)">寻找导师</el-button>
                 <!-- Leader Actions -->
                 <template v-if="project.leaderId === userStore.user?.id">
                    <el-button text bg size="small" type="primary" @click.stop="openAssignTask(project)">分配任务</el-button>
                    <el-button v-if="project.mentor" text bg size="small" type="primary" @click.stop="openAskMentor(project)">问导师</el-button>
                 </template>
                 <el-tag v-else-if="project.mentor" type="success" size="small">{{ project.mentor }}</el-tag>
               </template>
               <el-button text bg size="small" v-if="isAdmin">进入工作台</el-button>
             </div>


          </el-card>


        </el-col>


        





      </el-row>





      <el-divider />

      <div class="tasks-overview">
        <template v-if="isStudent">
            <el-tabs type="border-card">
                <el-tab-pane label="待办任务">
                     <el-table :data="pendingTasks" stripe style="width: 100%">
                        <el-table-column prop="title" label="任务名称" />
                        <el-table-column prop="priority" label="优先级" width="100">
                             <template #default="scope">
                               <el-tag :type="getPriorityType(scope.row.priority)">{{ scope.row.priority }}</el-tag>
                             </template>
                        </el-table-column>
                        <el-table-column prop="project" label="所属项目" />
                        <el-table-column prop="deadline" label="截止时间" width="150" />
                        <el-table-column label="操作" width="240">
                            <template #default="scope">
                                <el-button link type="primary" @click="handleAskQuestion(scope.row)">提问</el-button>
                                <el-button link type="success" @click="handleFinishTask(scope.row)">完成</el-button>
                            </template>
                        </el-table-column>
                     </el-table>
                </el-tab-pane>
                <el-tab-pane label="项目提问">
                     <el-table :data="myQuestions" stripe style="width: 100%" empty-text="暂无提问">
                        <el-table-column prop="title" label="问题摘要" />
                        <el-table-column prop="creatorName" label="提问人" width="120">
                                 <template #default="scope">
                                     <el-tag size="small">{{ scope.row.creatorName }}</el-tag>
                                 </template>
                        </el-table-column>
                        <el-table-column prop="deadline" label="期望时间" width="150" />
                        <el-table-column prop="project" label="所属项目" />
                        <el-table-column label="状态" width="100">
                             <template #default="scope">
                                <el-tag :type="scope.row.status === 'COMPLETED' ? 'success' : 'warning'">
                                    {{ scope.row.status === 'COMPLETED' ? '已回复' : '待回复' }}
                                </el-tag>
                             </template>
                        </el-table-column>
                        <el-table-column label="操作" width="200">
                            <template #default="scope">
                                 <el-button link type="primary" @click="viewFeedback(scope.row)">查看反馈</el-button>
                                 <el-button v-if="scope.row.status !== 'COMPLETED' && scope.row.creatorId === userStore.user?.id" link type="danger" @click="handleDeleteTask(scope.row)">删除</el-button>
                            </template>
                        </el-table-column>
                     </el-table>
                </el-tab-pane>
                <el-tab-pane label="已发布任务" v-if="isAnyProjectLeader">
                     <el-table :data="publishedTasks" stripe style="width: 100%" empty-text="暂无发布的任务">
                        <el-table-column prop="title" label="任务名称" />
                        <el-table-column prop="assigneeName" label="执行人" width="150">
                             <template #default="scope">
                                 <el-tag size="small">{{ scope.row.assigneeName }}</el-tag>
                             </template>
                        </el-table-column>
                        <el-table-column prop="priority" label="优先级" width="100">
                             <template #default="scope">
                               <el-tag :type="getPriorityType(scope.row.priority)">{{ scope.row.priority }}</el-tag>
                             </template>
                        </el-table-column>
                        <el-table-column prop="project" label="所属项目" />
                        <el-table-column prop="deadline" label="截止时间" width="150" />
                        <el-table-column label="状态" width="100">
                             <template #default="scope">
                               <el-tag effect="plain">{{ scope.row.status }}</el-tag>
                             </template>
                        </el-table-column>
                        <el-table-column label="操作" width="100">
                            <template #default="scope">
                                 <el-button link type="danger" @click="handleDeleteTask(scope.row)">删除</el-button>
                            </template>
                        </el-table-column>
                     </el-table>
                </el-tab-pane>
                <el-tab-pane label="已完成任务">
                     <el-table :data="completedTasks" stripe style="width: 100%" empty-text="暂无已完成任务">
                        <el-table-column prop="title" label="任务名称" />
                        <el-table-column label="完成人/执行人" width="150">
                             <template #default="scope">
                                 <el-tag size="small" type="success">{{ scope.row.assigneeName }}</el-tag>
                             </template>
                        </el-table-column>
                        <el-table-column prop="project" label="所属项目" />
                        <el-table-column prop="deadline" label="截止时间" width="150" />
                        <el-table-column label="操作" width="150">
                           <template #default="scope">
                               <el-button link type="info" size="small" @click="viewTaskDetails(scope.row)">查看详情</el-button>
                           </template>
                        </el-table-column>
                     </el-table>
                </el-tab-pane>
            </el-tabs>
        </template>
        
        <template v-else>
            <template v-if="isTeacher">
                 <el-tabs type="border-card">
                    <el-tab-pane label="待指导任务">
                        <el-table :data="mentorPendingTasks" stripe style="width: 100%" empty-text="暂无待指导的任务">
                            <el-table-column prop="title" label="任务名称" />
                            <el-table-column prop="creatorName" label="提问人" width="120">
                                 <template #default="scope">
                                     <el-tag size="small">{{ scope.row.creatorName }}</el-tag>
                                 </template>
                            </el-table-column>
                            <el-table-column prop="priority" label="优先级" width="100">
                                <template #default="scope">
                                <el-tag :type="getPriorityType(scope.row.priority)">{{ scope.row.priority }}</el-tag>
                                </template>
                            </el-table-column>
                            <el-table-column prop="project" label="所属项目" />
                            <el-table-column prop="deadline" label="指导时间" width="150" />
                            <el-table-column label="操作" width="150">
                                <template #default="scope">
                                <el-button link type="primary" @click="handleTaskFeedback(scope.row)">反馈</el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-tab-pane>
                    <el-tab-pane label="已指导任务">
                         <el-table :data="mentorCompletedTasks" stripe style="width: 100%" empty-text="暂无已指导的任务">
                            <el-table-column prop="title" label="任务名称" />
                            <el-table-column prop="creatorName" label="提问人" width="120">
                                 <template #default="scope">
                                     <el-tag size="small">{{ scope.row.creatorName }}</el-tag>
                                 </template>
                            </el-table-column>
                            <el-table-column prop="project" label="所属项目" />
                            <el-table-column prop="deadline" label="指导时间" width="150" />
                            <el-table-column label="操作" width="200">
                                <template #default="scope">
                                <el-button link type="info" size="small" @click="viewTaskDetails(scope.row)">详情</el-button>
                                <el-button link type="primary" size="small" @click="handleTaskFeedback(scope.row)">修改反馈</el-button>
                                </template>
                            </el-table-column>
                        </el-table>
                    </el-tab-pane>
                 </el-tabs>
            </template>
            <template v-else>
                <h2 class="title">所有任务</h2>
                <el-table :data="tasks" stripe style="width: 100%">
                <el-table-column prop="title" label="任务名称" />
        
                <el-table-column prop="priority" label="优先级" width="100">
                    <template #default="scope">
                    <el-tag :type="getPriorityType(scope.row.priority)">{{ scope.row.priority }}</el-tag>
                    </template>
                </el-table-column>
        
                <el-table-column prop="status" label="状态" width="100">
                    <template #default="scope">
                    <el-tag effect="plain">{{ scope.row.status }}</el-tag>
                    </template>
                </el-table-column>
        
                <el-table-column prop="project" label="所属项目" />
        
                <el-table-column prop="deadline" label="截止时间" width="150" />
        
                <el-table-column label="操作" width="240">
                    <template #default="scope">
                        <el-button link>查看</el-button>
                    </template>
                </el-table-column>
                </el-table>
            </template>
        </template>
      </div>


    </div>

    <!-- Assign Task Dialog -->
    <el-dialog v-model="assignTaskDialogVisible" title="分配任务" width="500px">
        <el-form label-width="80px">
            <el-form-item label="任务标题">
                <el-input v-model="assignTaskForm.title" placeholder="简述任务内容" />
            </el-form-item>
            <el-form-item label="执行人">
                <el-select v-model="assignTaskForm.assigneeId" placeholder="选择成员">
                    <el-option v-for="m in projectMembers" :key="m.id" :label="m.username + (m.role==='leader'?' (队长)':'')" :value="m.id" />
                </el-select>
            </el-form-item>
            <el-form-item label="优先级">
                <el-radio-group v-model="assignTaskForm.priority">
                    <el-radio label="高">高</el-radio>
                    <el-radio label="中">中</el-radio>
                    <el-radio label="低">低</el-radio>
                </el-radio-group>
            </el-form-item>
            <el-form-item label="截止日期">
                <el-date-picker v-model="assignTaskForm.deadline" type="date" placeholder="选择日期" style="width: 100%" />
            </el-form-item>
            <el-form-item label="详细描述">
                <el-input v-model="assignTaskForm.description" type="textarea" :rows="3" />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="assignTaskDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleAssignTask">确认分配</el-button>
        </template>
    </el-dialog>

    <!-- Ask Mentor Dialog -->
    <el-dialog v-model="askMentorDialogVisible" title="向导师提问" width="500px">
        <el-form>
            <el-form-item>
                <el-input v-model="questionForm.content" type="textarea" :rows="5" placeholder="请详细描述您遇到的问题..." />
            </el-form-item>
        </el-form>
        <template #footer>
            <el-button @click="askMentorDialogVisible = false">取消</el-button>
            <el-button type="primary" @click="handleAskQuestionSubmit">提交问题</el-button>
        </template>
    </el-dialog>
  </div>
</template>





<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { MoreFilled, Plus, Monitor, DataAnalysis } from '@element-plus/icons-vue'
import { useUserStore } from '../store'
import api from '../utils/api'

const router = useRouter()
const userStore = useUserStore()
const currentRole = computed(() => userStore.user?.role || 'student')
const isStudent = computed(() => currentRole.value === 'student')
const isTeacher = computed(() => currentRole.value === 'teacher')
const isAdmin = computed(() => currentRole.value === 'admin')

const projects = ref<any[]>([])
const myTasks = ref<any[]>([])
const assignTaskDialogVisible = ref(false)
const askMentorDialogVisible = ref(false)
const currentProject = ref<any>(null)
const projectMembers = ref<any[]>([])

const assignTaskForm = reactive({
    title: '',
    description: '',
    assigneeId: '',
    priority: '中',
    deadline: ''
})

const questionForm = reactive({
    content: ''
})

const fetchAllTasks = async () => {
    if (!userStore.user?.id) return
    try {
        const res = await api.get(`/tasks?userId=${userStore.user.id}`)
        if (res.data) {
            myTasks.value = res.data.map((t: any) => ({
                id: t.id,
                title: t.title,
                priority: t.priority || '中',
                status: t.status,
                projectId: t.projectId,
                project: projects.value.find(p => p.id === t.projectId)?.name || '未知项目', 
                deadline: t.deadline ? t.deadline.split('T')[0] : '无',
                rawDeadline: t.deadline,
                type: t.type,
                description: t.description,
                feedback: t.feedback,
                // submissionContent removed as requested
                assigneeId: t.assigneeId,
                assigneeName: t.assigneeName || '未知',
                creatorId: t.creatorId,
                creatorName: t.creatorName || '未知用户'
            }))
        }
    } catch(e) {
        console.error("Fetch tasks failed", e)
    }
}

const fetchProjects = async () => {
    try {
        if (!userStore.user?.id) {
             console.warn("User not logged in, skipping project fetch");
             return;
        }
        const userId = userStore.user.id;
        console.log(`Fetching projects for userId: ${userId}`);
        const res = await api.get(`/projects?userId=${userId}`)
        if (res.data) {
            projects.value = res.data.map((p: any) => ({
                id: p.id,
                teamId: p.teamId, // Important
                name: p.title,
                progress: p.progress ? (typeof p.progress === 'string' ? JSON.parse(p.progress) : p.progress) : 0,
                lastActive: p.updatedAt ? (typeof p.updatedAt === 'string' ? p.updatedAt.split('T')[0] : '刚刚') : '刚刚',
                leaderId: p.leaderId,
                mentorId: p.mentorId,
                memberCount: p.memberCount || 1,
                members: [],
                mentor: p.mentorName,
                mentorStatus: p.mentorStatus,
                description: p.description
            }))
            // After fetching projects, fetch tasks so we can map project names
            fetchAllTasks()
        } else {
             // Fallback
             projects.value = []
        }
    } catch(e) {
        console.error("Fetch projects failed", e)
    }
}

onMounted(() => {
    fetchProjects()
})

const openAssignTask = async (project: any) => {
    currentProject.value = project
    // Fetch members
    try {
        const res = await api.get(`/teams/${project.teamId}/members`)
        projectMembers.value = res.data
        assignTaskForm.title = ''
        assignTaskForm.description = ''
        assignTaskForm.assigneeId = ''
        assignTaskForm.priority = '中'
        assignTaskForm.deadline = ''
        assignTaskDialogVisible.value = true
    } catch(e) {
        ElMessage.error('无法获取成员列表')
    }
}

const handleAssignTask = async () => {
    if (!assignTaskForm.title || !assignTaskForm.assigneeId) {
        ElMessage.warning('请填写完整任务信息')
        return
    }
    try {
        await api.post('/tasks', {
            projectId: currentProject.value.id,
            creatorId: userStore.user?.id,
            assigneeId: assignTaskForm.assigneeId,
            title: assignTaskForm.title,
            description: assignTaskForm.description,
            priority: assignTaskForm.priority,
            deadline: assignTaskForm.deadline,
            type: 'TASK',
            status: 'PENDING'
        })
        ElMessage.success('任务已分配')
        assignTaskDialogVisible.value = false
        // Optionally refresh tasks if I assigned to myself
        fetchAllTasks()
    } catch(e) {
        ElMessage.error('分配任务失败')
    }
}

const openAskMentor = (project: any) => {
    currentProject.value = project
    if (!project.mentorId) {
        ElMessage.warning('该项目暂无导师')
        return
    }
    questionForm.content = ''
    askMentorDialogVisible.value = true
}

const handleAskQuestionSubmit = async () => {
   if (!questionForm.content) return
   try {
        await api.post('/tasks', {
            projectId: currentProject.value.id,
            creatorId: userStore.user?.id,
            assigneeId: currentProject.value.mentorId, // Assign to Mentor
            title: `[提问] 来自 ${userStore.user?.username}`,
            description: questionForm.content,
            priority: '高',
            type: 'QUESTION',
            status: 'PENDING'
        })
        ElMessage.success('问题已提交给导师')
        askMentorDialogVisible.value = false
   } catch(e) {
       ElMessage.error('提问失败')
   }
}

const goToProjectDetail = (project: any) => {
    ElMessageBox.confirm(
        `正在进入项目【${project.name}】的工作空间。\n在此您可以管理任务、文档和进度。`, 
        '进入工作台', 
        {
          confirmButtonText: '进入任务看板',
          cancelButtonText: '查看文档',
          type: 'info',
          distinguishCancelAndClose: true
        }
    ).then(() => {
        // Mock navigation to tasks board
        ElMessage.success('已切换到任务视图 (Mock)')
    }).catch((action) => {
        if (action === 'cancel') {
           ElMessage.success('已切换到文档视图 (Mock)')
        }
    })
}




const findMentor = (project: any) => {
  ElMessageBox.confirm(`确定要为项目【${project.name}】发布寻找导师的需求吗？`, '寻找导师', {
    confirmButtonText: '发布',
    cancelButtonText: '取消',
    type: 'info'
  }).then(() => {
    ElMessage.success('导师招募需求已发布到教师端')
  }).catch(() => {})
}

const isAnyProjectLeader = computed(() => {
    return projects.value.some(p => p.leaderId === userStore.user?.id)
})

const pendingTasks = computed(() => {
    return myTasks.value.filter(t => t.status !== 'COMPLETED' && t.assigneeId === userStore.user?.id)
})

const publishedTasks = computed(() => {
    return myTasks.value.filter(t => 
        t.status !== 'COMPLETED' && 
        t.creatorId === userStore.user?.id && 
        t.assigneeId !== userStore.user?.id &&
        t.type !== 'QUESTION'
    )
})

const completedTasks = computed(() => {
     // Excluding questions from general 'Completed' tab as they have their own tab
     return myTasks.value.filter(t => t.status === 'COMPLETED' && t.type !== 'QUESTION')
})

const myQuestions = computed(() => {
    // Show all questions in the user's project(s) so everyone can learn from feedback.
    if (isTeacher.value) return []
    return myTasks.value.filter(t => t.type === 'QUESTION')
})

const mentorPendingTasks = computed(() => {
    return myTasks.value.filter(t => t.type === 'QUESTION' && t.status !== 'COMPLETED')
})

const mentorCompletedTasks = computed(() => {
    return myTasks.value.filter(t => t.type === 'QUESTION' && t.status === 'COMPLETED')
})

const tasks = computed(() => {
  if (isTeacher.value) {
    return myTasks.value.filter(t => t.type === 'QUESTION')
  }
  return myTasks.value
})

const handleProjectRate = (project: any) => {
  ElMessageBox.prompt('请输入对该项目的评分 (0-100)', '项目评优', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputPattern: /^(100|[1-9]?\d)$/,
    inputErrorMessage: '请输入0-100之间的数字'
  }).then(({ value }) => {
    ElMessage.success(`项目【${project.name}】评分成功: ${value}分`)
  }).catch(() => {})
}



const handleTaskFeedback = (task: any) => {
  ElMessageBox.prompt('请输入针对该任务的指导反馈意见', '任务反馈', {
    confirmButtonText: '发送反馈',
    cancelButtonText: '取消',
    inputType: 'textarea',
  }).then(async ({ value }) => {
    try {
        await api.put(`/tasks/${task.id}`, {
            ...task,
            deadline: task.rawDeadline, // Use raw deadline to avoid format issues
            feedback: value,
            status: 'COMPLETED' 
        })
        ElMessage.success(`已发送反馈给学生团队`)
        fetchAllTasks()
    } catch(e) { ElMessage.error('发送反馈失败') }
  }).catch(() => {})
}

const handleAskQuestion = (task: any) => {
  ElMessageBox.prompt('请输入您遇到的问题或疑惑', '向导师提问', {
    confirmButtonText: '提交问题',
    cancelButtonText: '取消',
    inputType: 'textarea',
  }).then(async ({ value }) => {
      try {
        await api.post('/tasks', {
              projectId: task.projectId,
              creatorId: userStore.user?.id,
              title: `提问：${task.title}`,
              description: value,
              priority: '高',
              type: 'QUESTION',
              status: 'PENDING',
              deadline: task.rawDeadline // Sync deadline
        })
        ElMessage.success('问题已提交给导师')
        fetchAllTasks()
      } catch(e) { ElMessage.error('发送问题失败') }
  }).catch(() => {})
}

const handleDeleteTask = (task: any) => {
    ElMessageBox.confirm('确定要删除这项内容吗？', '提示', {
        type: 'warning'
    }).then(async () => {
        try {
            await api.delete(`/tasks/${task.id}`)
            ElMessage.success('删除成功')
            fetchAllTasks() 
        } catch(e) { console.error(e) }
    }).catch(() => {})
}

const viewFeedback = (task: any) => {
  if (task.feedback) {
     ElMessageBox.alert(`<div style="white-space: pre-wrap;">${task.feedback}</div>`, '导师反馈', {
       dangerouslyUseHTMLString: true,
       confirmButtonText: '关闭'
     })
  } else {
     ElMessage.info('暂无反馈') 
  }
}

const handleFinishTask = (task: any) => {
  ElMessageBox.prompt('请简要描述您的工作内容（将追加到任务描述中）', '完成任务', {
    confirmButtonText: '提交',
    cancelButtonText: '取消',
    inputType: 'textarea',
  }).then(async ({ value }) => {
    try {
        const originalDesc = task.description || '（无初始描述）'
        const newDesc = `${originalDesc}\n\n【执行/工作内容】：\n${value}`
        
        await api.put(`/tasks/${task.id}`, {
            ...task,
            description: newDesc,
            deadline: task.rawDeadline, // Use raw deadline
            status: 'COMPLETED' 
        })
        ElMessage.success('任务已完成并更新描述')
        fetchAllTasks()
    } catch(e) { ElMessage.error('操作失败') }
  }).catch(() => {})
}

const viewTaskDetails = (task: any) => {
    ElMessageBox.alert(
        `<div>
            <div style="white-space: pre-wrap;"><strong>任务详情：</strong><br/>${task.description || '无'}</div>
            ${task.feedback ? `<hr/><p><strong>导师反馈：</strong>${task.feedback}</p>` : ''}
         </div>`,
        `【${task.title}】详情`,
        {
            dangerouslyUseHTMLString: true,
            confirmButtonText: '关闭',
            customStyle: { maxWidth: '600px' }
        }
    )
}







const customColorMethod = (percentage: number) => {


  if (percentage < 30) return '#909399'


  if (percentage < 70) return '#e6a23c'


  return '#67c23a'


}





const getPriorityType = (p: string) => {


  if (p === '高') return 'danger'


  if (p === '中') return 'warning'


  return 'info'


}








</script>





<style scoped>


.project-page {


   background-color: #f5f7fa;


   min-height: calc(100vh - 60px);


}





.page-header {


  background: white;


  padding: 40px 0;


  border-bottom: 1px solid #e4e7ed;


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


  padding: 40px 20px;


}





.toolbar {


  display: flex;


  justify-content: space-between;


  align-items: center;


  margin-bottom: 20px;


}


.title {


  font-size: 20px;


  color: #303133;


  margin: 0;


  border-left: 4px solid #409EFF;


  padding-left: 10px;


}





.project-card {


  margin-bottom: 20px;


  height: 220px;


  display: flex;


  flex-direction: column;


}


/* Adjust card body to fill space */


:deep(.el-card__body) {


  flex: 1;


  display: flex;


  flex-direction: column;


}





.card-header {


  display: flex;


  justify-content: space-between;


  align-items: center;


}


.p-title {


  font-weight: bold;


}


.more-btn {


  cursor: pointer;


  color: #909399;


}





.p-body {


  flex: 1;


}


.progress-section {


  margin-bottom: 15px;


}


.progress-section span {


  font-size: 12px;


  color: #909399;


  display: block;


  margin-bottom: 5px;


}


.last-active {


  font-size: 12px;


  color: #c0c4cc;


}


.members {


  display: flex;


  margin-top: 15px;


}


.member-avatar {


  margin-right: -8px;


  border: 2px solid white;


}


.more-members {


  width: 24px;


  height: 24px;


  border-radius: 50%;


  background-color: #f0f2f5;


  color: #909399;


  font-size: 10px;


  display: flex;


  align-items: center;


  justify-content: center;


  border: 2px solid white;


  margin-left: -8px;


  z-index: 1;


}





.p-footer {
  margin-top: auto;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
  flex-wrap: wrap;
}

.p-footer .el-button + .el-button {
  margin-left: 0;
}





.add-card {


  height: 220px;


  border: 1px dashed #dcdfe6;


  border-radius: 4px;


  background-color: white;


  display: flex;


  flex-direction: column;


  align-items: center;


  justify-content: center;


  cursor: pointer;


  color: #909399;


  transition: all 0.3s;


}


.add-card:hover {


  border-color: #409EFF;


  color: #409EFF;


}


.add-card span {


  margin-top: 10px;


}





.tasks-overview {


  margin-top: 40px;


}


.text-danger {


  color: #F56C6C;


}


</style>