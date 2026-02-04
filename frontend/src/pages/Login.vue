<template>


  <div class="login-page">


    <div class="login-wrapper">


      <div class="brand-section">


        <h1 class="brand-title"><el-icon><Trophy /></el-icon> 竞赛助手</h1>


        <p class="brand-slogan">连接高校人才，孵化创新项目</p>


      </div>


      


      <el-card class="auth-card" shadow="always">


        <el-tabs v-model="activeTab" stretch>


          <el-tab-pane label="登录" name="login">


            <el-form ref="loginFormRef" :model="loginForm" :rules="rules" size="large" class="auth-form">


              <el-form-item prop="username">
                 <el-autocomplete
                  v-model="loginForm.username"
                  :fetch-suggestions="querySearch"
                  placeholder="用户名/快捷选择测试号"
                  :trigger-on-focus="true"
                  clearable
                  style="width: 100%"
                  @select="handleSelect"
                  @keyup.enter="handleLogin"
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


              <el-form-item prop="password">


                <el-input v-model="loginForm.password" type="password" placeholder="密码" prefix-icon="Lock" show-password @keyup.enter="handleLogin" />


              </el-form-item>


              <div class="form-options">


                <el-checkbox v-model="loginForm.remember">记住我</el-checkbox>


                <el-button link type="primary">忘记密码?</el-button>


              </div>


              <el-form-item>


                <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">登录</el-button>


              </el-form-item>


              <div class="other-login">


                <span>其他登录方式:</span>


                <el-icon class="icon"><ChatDotRound /></el-icon>


                <el-icon class="icon"><Link /></el-icon>


              </div>


            </el-form>


          </el-tab-pane>





          <el-tab-pane label="注册" name="register">


             <el-form ref="regFormRef" :model="regForm" :rules="rules" size="large" class="auth-form">


              <el-form-item prop="username">


                <el-input v-model="regForm.username" placeholder="设置用户名" prefix-icon="User" @keyup.enter="handleRegister" />


              </el-form-item>


              <el-form-item prop="email">


                <el-input v-model="regForm.email" placeholder="电子邮箱" prefix-icon="Message" @keyup.enter="handleRegister" />


              </el-form-item>


              <el-form-item prop="password">


                <el-input v-model="regForm.password" type="password" placeholder="设置密码" prefix-icon="Lock" show-password @keyup.enter="handleRegister" />


              </el-form-item>


               <el-form-item prop="role">


                <el-select v-model="regForm.role" placeholder="选择身份" style="width: 100%">


                  <el-option label="学生" value="student" />


                  <el-option label="教师" value="teacher" />


                </el-select>


              </el-form-item>


              <el-form-item>


                <el-button type="success" class="submit-btn" :loading="loading" @click="handleRegister">注册账号</el-button>


              </el-form-item>


            </el-form>


          </el-tab-pane>


        </el-tabs>


      </el-card>


    </div>


  </div>


</template>





<script setup lang="ts">


import { ref, reactive, watch, nextTick } from 'vue'


import { useRouter } from 'vue-router'


import { useUserStore } from '../store'


import api from '../utils/api'


import { Trophy, User, Lock, Message, ChatDotRound, Link } from '@element-plus/icons-vue'


import { ElMessage } from 'element-plus'





const router = useRouter()


const userStore = useUserStore()


const activeTab = ref('login')


const loading = ref(false)

const testAccounts = [
  { value: 'admin', desc: '管理员' },
  { value: 'student', desc: '学生' },
  { value: 'teacher', desc: '教师' }
]

const loginForm = reactive({
  username: '',
  password: '123456',
  remember: false
})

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
  loginForm.username = item.value
  nextTick(() => {
    loginForm.password = '123456'
  })
}

watch(() => loginForm.username, (val) => {
  if (testAccounts.some(acc => acc.value === val)) {
     loginForm.password = '123456'
  }
})





const regForm = reactive({


  username: '',


  email: '',


  password: '',


  role: 'student'


})





const rules = {


  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],


  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],


  email: [{ required: true, message: '请输入邮箱', trigger: 'blur' }]


}





const handleLogin = async () => {
  if (!loginForm.username || !loginForm.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  
  loading.value = true
  try {
     // Use Real Login
     await userStore.login(loginForm)
     ElMessage.success('登录成功')
     if (userStore.user?.role === 'admin') {
         router.push('/admin')
     } else {
         router.push('/')
     }
  } catch (e: any) {
     console.error("Login failed", e)
     ElMessage.error('登录失败: ' + (e.response?.data?.message || '账号或密码错误'))
  } finally {
     loading.value = false
  }
}

const handleRegister = async () => {
   if (!regForm.username || !regForm.password) {
      ElMessage.warning('请填写完整信息')
      return
   }
   
   loading.value = true
   try {
     await api.post('/auth/register', regForm)
     ElMessage.success('注册成功，请登录')
     activeTab.value = 'login'
     loginForm.username = regForm.username
     loginForm.password = regForm.password
     
   } catch (e: any) {
      ElMessage.error('注册失败: ' + (e.response?.data?.message || '未知错误'))
   } finally {
      loading.value = false
   }
}


</script>





<style scoped>


.login-page {


  min-height: 100vh;


  display: flex;


  justify-content: center;


  align-items: center;


  background: linear-gradient(135deg, #2b32b2 0%, #1488cc 100%);


  position: relative;


  overflow: hidden;


}





/* Background Decoration */


.login-page::before {


  content: '';


  position: absolute;


  width: 200%;


  height: 200%;


  background: url('data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSI1MCIgaGVpZ2h0PSI1MCIgb3BhY2l0eT0iMC4xIj48cGF0aCBkPSJNMjUgMjVMMCA1MEwyNSAwTDUwIDUwWiIgZmlsbD0iI2ZmZiIvPjwvc3ZnPg==');


  transform: rotate(45deg);


  opacity: 0.1;


  animation: moveBackground 60s linear infinite;


}





@keyframes moveBackground {


  0% { transform: translateY(0) rotate(45deg); }


  100% { transform: translateY(-50%) rotate(45deg); }


}





.login-wrapper {


  display: flex;


  align-items: center;


  gap: 80px;


  z-index: 1;


}





.brand-section {


  color: white;


  text-align: left;


}


.brand-title {


  font-size: 48px;


  margin: 0 0 10px 0;


  display: flex;


  align-items: center;


  gap: 15px;


  text-shadow: 0 4px 10px rgba(0,0,0,0.3);


}


.brand-slogan {


  font-size: 20px;


  opacity: 0.9;


  letter-spacing: 2px;


}





.auth-card {


  width: 400px;


  border-radius: 12px;


  border: none;


  background-color: rgba(255, 255, 255, 0.95);


  box-shadow: 0 20px 40px rgba(0,0,0,0.2);


}





.auth-form {


  padding: 10px;


}





.form-options {


  display: flex;


  justify-content: space-between;


  margin-bottom: 20px;


}





.submit-btn {


  width: 100%;


  padding: 20px 0;


  font-weight: bold;


}





.other-login {


  margin-top: 10px;


  text-align: center;


  color: #909399;


  font-size: 14px;


  display: flex;


  align-items: center;


  justify-content: center;


  gap: 10px;


}


.other-login .icon {


  font-size: 20px;


  cursor: pointer;


  transition: color 0.3s;


}


.other-login .icon:hover {


  color: #409EFF;


}





@media (max-width: 900px) {


  .login-wrapper {


    flex-direction: column;


    gap: 30px;


  }


  .brand-section {


    text-align: center;


  }


}


</style>