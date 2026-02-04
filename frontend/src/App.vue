<template>


  <el-config-provider>


    <el-container class="app-layout">


      <!-- 顶部导航栏 -->


      <el-header v-if="!isLoginPage" class="app-header">


        <div class="header-inner">


          <div class="logo">


            <el-icon class="logo-icon"><Trophy /></el-icon>


            <span class="logo-text">竞赛助手</span>


          </div>


          


          <el-menu


            mode="horizontal"


            :router="true"


            :default-active="activePath"


            class="nav-menu"


            :ellipsis="false"


          >


            <el-menu-item index="/">首页</el-menu-item>
            <el-menu-item index="/competitions">竞赛大厅</el-menu-item>
            <el-menu-item index="/team-building">组队大厅</el-menu-item>
            <el-menu-item index="/project-collaboration" v-if="userStore.user?.role !== 'admin'">项目协作</el-menu-item>
            <el-menu-item index="/knowledge-base">知识库</el-menu-item>
             <el-menu-item index="/admin" v-if="userStore.user?.role === 'admin'">管理后台</el-menu-item>
          </el-menu>





          <div class="user-actions">


            <template v-if="userStore.token">


              <el-dropdown trigger="click" @command="handleCommand">
                <div class="avatar-wrapper">
                  <el-avatar :size="32" :src="userStore.user?.avatar || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'" />
                  <span class="username">{{ userStore.user?.username || '用户' }}</span>
                  <el-tag size="small" type="info" style="margin-left: 5px;">{{ 
                    userStore.user?.role === 'admin' ? '管理员' : 
                    (userStore.user?.role === 'teacher' ? '导师' : '学生') 
                  }}</el-tag>
                  <el-icon><CaretBottom /></el-icon>
                </div>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                    <el-dropdown-item command="switch_account" divided>切换账号</el-dropdown-item>
                    <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>




            </template>


            <template v-else>


              <el-button type="primary" link @click="$router.push('/login')">登录</el-button>


              <el-divider direction="vertical" />


              <el-button type="primary" link>注册</el-button>


            </template>


          </div>


        </div>


      </el-header>





      <!-- 主要内容区 -->


      <el-main class="app-main">


        <router-view v-slot="{ Component }">


          <transition name="fade" mode="out-in">


            <component :is="Component" />


          </transition>


        </router-view>


      </el-main>





      <!-- 页脚 -->


      <el-footer v-if="!isLoginPage" class="app-footer">


        <div class="footer-content">


          <div class="footer-links">


            <a href="#">关于我们</a>


            <a href="#">联系合作</a>


            <a href="#">帮助中心</a>


            <a href="#">隐私政策</a>


          </div>


          <div class="copyright">


            &copy; 2025 ZST 竞赛助手 Platform. All Rights Reserved.


          </div>


        </div>


      </el-footer>

      <!-- Switch Account Dialog -->
      <el-dialog v-model="switchLoginDialogVisible" title="切换账号" width="400px" append-to-body>
        <el-form size="large">
          <el-form-item label="选择账号">
             <el-autocomplete
                  v-model="switchLoginForm.username"
                  :fetch-suggestions="querySearch"
                  placeholder="用户名/快捷选择测试号"
                  :trigger-on-focus="true"
                  clearable
                  style="width: 100%"
                  @select="handleSelect"
                >
                  <template #prefix>
                    <el-icon><User /></el-icon>
                  </template>
                  <template #default="{ item }">
                    <div class="account-item">
                      <span class="name" style="font-weight: bold">{{ item.value }}</span>
                      <span class="role" style="color: #999; font-size: 12px; margin-left: 10px">{{ item.desc }}</span>
                    </div>
                  </template>
                </el-autocomplete>
          </el-form-item>
          <el-form-item label="输入密码" required>
            <el-input 
              v-model="switchLoginForm.password" 
              type="password" 
              placeholder="请输入密码" 
              prefix-icon="Lock" 
              show-password 
              @keyup.enter="handleSwitchLogin"
            />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="switchLoginDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="switchLoading" @click="handleSwitchLogin">确认切换</el-button>
        </template>
      </el-dialog>


    </el-container>


  </el-config-provider>


</template>





<script setup lang="ts">


import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from './store'
import { Trophy, CaretBottom, User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const route = useRoute()


const router = useRouter()


const userStore = useUserStore()





const isLoginPage = computed(() => route.path === '/login')
const activePath = computed(() => route.path)

const switchLoginDialogVisible = ref(false)
const switchLoginForm = ref({ username: '', password: '123456' })
const switchLoading = ref(false)

const testAccounts = [
  { value: 'admin', desc: '管理员' },
  { value: 'student', desc: '学生' },
  { value: 'teacher', desc: '教师' }
]

const querySearch = (queryString: string, cb: any) => {
  const results = queryString
    ? testAccounts.filter(createFilter(queryString))
    : testAccounts
  cb(results)
}

const createFilter = (queryString: string) => {
  return (account: any) => {
    return (
      account.value.toLowerCase().indexOf(queryString.toLowerCase()) === 0
    )
  }
}

const handleSelect = (item: any) => {
  switchLoginForm.value.username = item.value
  switchLoginForm.value.password = '123456'
}

watch(() => switchLoginForm.value.username, (val) => {
  if (testAccounts.some(acc => acc.value === val)) {
     switchLoginForm.value.password = '123456'
  }
})

const handleSwitchLogin = async () => {
  if (!switchLoginForm.value.username || !switchLoginForm.value.password) {
    ElMessage.warning('请输入完整账号和密码')
    return
  }

  switchLoading.value = true
  try {
    await userStore.login({
      username: switchLoginForm.value.username,
      password: switchLoginForm.value.password
    })
    
    ElMessage.success('切换成功')
    switchLoginDialogVisible.value = false
    
    // Refresh to ensure all states are reloaded
    // router.go(0) or just push
    if (userStore.user.role === 'admin') {
         router.push('/admin')
    } else {
         router.push('/')
    }
  } catch (error) {
    ElMessage.error('切换失败: 账号或密码错误')
  } finally {
    switchLoading.value = false
  }
}

const handleCommand = (command: string) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'switch_account') {
     switchLoginForm.value.username = ''
     switchLoginForm.value.password = '123456'
     switchLoginDialogVisible.value = true
  }
}
</script>





<style>


/* Global Reset Styles could go here or in a base css file */


body {


  margin: 0;


  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;


  background-color: #f5f7fa;


}





.app-layout {


  min-height: 100vh;


  display: flex;


  flex-direction: column;


}





.app-header {


  background-color: #fff;


  border-bottom: 1px solid #dcdfe6;


  padding: 0;


  position: sticky;


  top: 0;


  z-index: 1000;


  box-shadow: 0 2px 8px rgba(0,0,0,0.05);


}





.header-inner {


  max-width: 1200px;


  margin: 0 auto;


  height: 60px;


  display: flex;


  align-items: center;


  justify-content: space-between;


  padding: 0 20px;


}





.logo {


  display: flex;


  align-items: center;


  font-size: 20px;


  font-weight: bold;


  color: #409EFF;


  min-width: 150px;


}


.logo-icon {


  margin-right: 8px;


  font-size: 24px;


}





.nav-menu {


  border-bottom: none !important;


  flex: 1;


  justify-content: center;


}





.user-actions {


  display: flex;


  align-items: center;


  min-width: 150px;


  justify-content: flex-end;


}





.avatar-wrapper {


  display: flex;


  align-items: center;


  cursor: pointer;


  padding: 5px;


  border-radius: 4px;


  transition: background-color 0.3s;


}


.avatar-wrapper:hover {


  background-color: #f5f7fa;


}


.username {


  margin: 0 8px;


  font-size: 14px;


}





.app-main {


  padding: 0; /* Remove default padding to allow hero banners to stretch */


  flex: 1;


}





/* Page Transition */


.fade-enter-active,


.fade-leave-active {


  transition: opacity 0.2s ease;


}





.fade-enter-from,


.fade-leave-to {


  opacity: 0;


}





.app-footer {


  background-color: #303133;


  color: #c0c4cc;


  padding: 40px 20px;


  height: auto;


}





.footer-content {


  max-width: 1200px;


  margin: 0 auto;


  text-align: center;


}





.footer-links {


  margin-bottom: 20px;


}


.footer-links a {


  color: #c0c4cc;


  text-decoration: none;


  margin: 0 15px;


  font-size: 14px;


  transition: color 0.3s;


}


.footer-links a:hover {


  color: #fff;


}





.copyright {


  font-size: 12px;


  opacity: 0.8;


}


</style>