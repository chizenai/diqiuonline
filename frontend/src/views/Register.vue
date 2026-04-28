<template>
  <div class="register-container">
    <div class="bg-shape shape-1"></div>
    <div class="bg-shape shape-2"></div>
    <div class="bg-shape shape-3"></div>
    
    <div class="register-wrapper">
      <div class="register-card card animate-fade-in">
        <div class="register-header">
          <div class="logo-circle">
            <el-icon class="logo-icon"><UserPlus /></el-icon>
          </div>
          <h1 class="register-title">加入地球Online</h1>
          <p class="register-subtitle">创建账号，开启你的虚拟人生冒险</p>
        </div>
        
        <el-form 
          ref="registerFormRef"
          :model="registerForm"
          :rules="registerRules"
          class="register-form"
        >
          <el-form-item prop="username">
            <el-input 
              v-model="registerForm.username" 
              placeholder="请输入用户名（2-20个字符）"
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="nickname">
            <el-input 
              v-model="registerForm.nickname" 
              placeholder="请输入昵称（可选）"
              size="large"
              class="custom-input"
            >
              <template #prefix>
                <el-icon class="input-icon"><Edit /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input 
              v-model="registerForm.password" 
              type="password"
              placeholder="请输入密码（6-20个字符）"
              size="large"
              class="custom-input"
              show-password
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input 
              v-model="registerForm.confirmPassword" 
              type="password"
              placeholder="请再次输入密码"
              size="large"
              class="custom-input"
              show-password
              @keyup.enter="handleRegister"
            >
              <template #prefix>
                <el-icon class="input-icon"><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          
          <el-form-item>
            <el-button 
              type="primary" 
              size="large" 
              class="register-btn"
              :loading="isLoading"
              @click="handleRegister"
            >
              <span v-if="!isLoading">立即注册</span>
              <span v-else>注册中...</span>
            </el-button>
          </el-form-item>
        </el-form>
        
        <div class="register-footer">
          <p>已有账号？ 
            <router-link to="/login" class="login-link">立即登录</router-link>
          </p>
          <div class="divider">
            <span>或者</span>
          </div>
          <router-link to="/" class="back-home">
            <el-icon><ArrowLeft /></el-icon>
            返回首页
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const registerFormRef = ref(null)
const isLoading = ref(false)

const registerForm = reactive({
  username: '',
  nickname: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  isLoading.value = true
  const result = await userStore.register(
    registerForm.username, 
    registerForm.password, 
    registerForm.nickname || registerForm.username
  )
  
  isLoading.value = false
  
  if (result.success) {
    ElMessage.success('注册成功！请登录')
    router.push('/login')
  } else {
    ElMessage.error(result.message || '注册失败')
  }
}
</script>

<style scoped lang="scss">
.register-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 50%, #4facfe 100%);
  position: relative;
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.shape-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.shape-2 {
  width: 400px;
  height: 400px;
  bottom: -150px;
  left: -150px;
  animation-delay: 2s;
}

.shape-3 {
  width: 200px;
  height: 200px;
  top: 50%;
  left: 10%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
  }
}

.register-wrapper {
  position: relative;
  z-index: 10;
}

.register-card {
  width: 450px;
  padding: 40px;
  position: relative;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 5px;
    background: linear-gradient(90deg, #f093fb, #f5576c, #4facfe);
    border-radius: 20px 20px 0 0;
  }
}

.register-header {
  text-align: center;
  margin-bottom: 30px;
  
  .logo-circle {
    width: 70px;
    height: 70px;
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 15px;
    box-shadow: 0 10px 30px rgba(245, 87, 108, 0.4);
    animation: pulse 2s ease-in-out infinite;
    
    .logo-icon {
      font-size: 35px;
      color: white;
    }
  }
  
  .register-title {
    font-size: 28px;
    font-weight: 800;
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    margin-bottom: 8px;
  }
  
  .register-subtitle {
    font-size: 14px;
    color: #999;
  }
}

.register-form {
  .custom-input {
    :deep(.el-input__wrapper) {
      padding: 12px 16px;
      border-radius: 12px;
      border: 2px solid #e0e0e0;
      box-shadow: none;
      transition: all 0.3s ease;
      
      &:hover {
        border-color: #f093fb;
      }
      
      &.is-focus {
        border-color: #f093fb;
        box-shadow: 0 0 0 3px rgba(240, 147, 251, 0.1);
      }
    }
    
    .input-icon {
      font-size: 20px;
      color: #999;
    }
  }
  
  .register-btn {
    width: 100%;
    height: 50px;
    font-size: 18px;
    font-weight: 600;
    border-radius: 25px;
    background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
    border: none;
    margin-top: 10px;
    transition: all 0.3s ease;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(245, 87, 108, 0.5);
    }
    
    &:active {
      transform: translateY(0);
    }
  }
}

.register-footer {
  text-align: center;
  margin-top: 25px;
  
  p {
    color: #666;
    font-size: 14px;
  }
  
  .login-link {
    color: #f093fb;
    font-weight: 600;
    text-decoration: none;
    transition: color 0.3s ease;
    
    &:hover {
      color: #f5576c;
    }
  }
  
  .divider {
    display: flex;
    align-items: center;
    margin: 15px 0;
    
    &::before,
    &::after {
      content: '';
      flex: 1;
      height: 1px;
      background: #e0e0e0;
    }
    
    span {
      padding: 0 20px;
      color: #999;
      font-size: 14px;
    }
  }
  
  .back-home {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    color: #f093fb;
    text-decoration: none;
    font-size: 14px;
    transition: color 0.3s ease;
    
    &:hover {
      color: #f5576c;
    }
  }
}
</style>
