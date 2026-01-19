<template>
  <div>
    <h2>登录（示例）</h2>
    <el-input v-model="username" placeholder="用户名" />
    <el-input v-model="password" placeholder="密码" show-password />
    <el-button type="primary" @click="login">登录</el-button>
  </div>
</template>

<script lang="ts">
-import { defineComponent, ref } from 'vue'
-import api from '../utils/api'
-export default defineComponent({
-  setup() {
-    const username = ref('')
-    const password = ref('')
-    const login = () => { console.log('login', username.value) }
-    return { username, password, login }
-  }
-})
+import { defineComponent, ref } from 'vue'
+import api from '../utils/api'
+export default defineComponent({
+  setup() {
+    const username = ref('')
+    const password = ref('')
+    const login = async () => {
+      try {
+        const res = await api.get('/hello')
+        console.log('auth stub response', res.data)
+      } catch (e) { console.error(e) }
+    }
+    return { username, password, login }
+  }
+})
</script>
