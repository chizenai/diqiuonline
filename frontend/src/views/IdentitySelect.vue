<template>
  <div class="identity-container">
    <div class="particles-bg"></div>
    
    <div class="header">
      <div class="header-content">
        <el-icon class="back-icon" @click="goBack"><ArrowLeft /></el-icon>
        <h1 class="title">选择你的身份</h1>
        <p class="subtitle">每种身份都有独特的故事和能力，选择你想成为的人</p>
      </div>
    </div>

    <div class="identity-grid">
      <div 
        v-for="identity in identities" 
        :key="identity.id"
        class="identity-card card"
        :class="{ selected: selectedIdentity?.id === identity.id }"
        @click="selectIdentity(identity)"
        :style="getCardStyle(identity)"
      >
        <div class="card-inner">
          <div class="card-front">
            <div class="identity-icon" :style="{ color: identity.color }">
              <span class="icon-text">{{ identity.icon }}</span>
            </div>
            <h3 class="identity-name">{{ identity.name }}</h3>
            <p class="identity-desc">{{ identity.description }}</p>
            <div class="select-indicator">
              <el-icon v-if="selectedIdentity?.id === identity.id"><CircleCheck /></el-icon>
              <span v-else>点击选择</span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="action-bar">
      <div class="selected-info" v-if="selectedIdentity">
        <span class="selected-label">已选择：</span>
        <span class="selected-name" :style="{ color: selectedIdentity.color }">
          {{ selectedIdentity.icon }} {{ selectedIdentity.name }}
        </span>
      </div>
      <el-button 
        type="primary" 
        size="large" 
        class="confirm-btn"
        :disabled="!selectedIdentity"
        :loading="isConfirming"
        @click="confirmIdentity"
      >
        <span v-if="!isConfirming">确认选择</span>
        <span v-else>加载中...</span>
      </el-button>
    </div>

    <el-dialog
      v-model="showConfirmDialog"
      title="确认身份选择"
      width="450px"
      :show-close="false"
    >
      <div class="confirm-content">
        <div class="confirm-icon" :style="{ backgroundColor: selectedIdentity?.color }">
          <span class="icon-text">{{ selectedIdentity?.icon }}</span>
        </div>
        <h2 class="confirm-title">{{ selectedIdentity?.name }}</h2>
        <p class="confirm-desc">{{ selectedIdentity?.description }}</p>
        <el-alert
          title="注意"
          type="warning"
          :closable="false"
          show-icon
        >
          <template #default>
            身份一旦选择将无法更改，请慎重考虑！
          </template>
        </el-alert>
      </div>
      <template #footer>
        <el-button @click="showConfirmDialog = false">取消</el-button>
        <el-button type="primary" :loading="isConfirming" @click="doConfirm">确认选择</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()

const identities = ref([])
const selectedIdentity = ref(null)
const isConfirming = ref(false)
const showConfirmDialog = ref(false)

onMounted(() => {
  fetchIdentities()
})

async function fetchIdentities() {
  try {
    const response = await api.get('/identity/list')
    if (response.data.code === 200) {
      identities.value = response.data.data
    }
  } catch (error) {
    ElMessage.error('获取身份列表失败')
  }
}

function selectIdentity(identity) {
  selectedIdentity.value = identity
}

function getCardStyle(identity) {
  return {
    borderColor: selectedIdentity.value?.id === identity.id ? identity.color : 'transparent'
  }
}

function confirmIdentity() {
  if (!selectedIdentity.value) {
    ElMessage.warning('请先选择一个身份')
    return
  }
  showConfirmDialog.value = true
}

async function doConfirm() {
  isConfirming.value = true
  try {
    const response = await api.post('/user/selectIdentity', {
      userId: userStore.user.id,
      identityId: selectedIdentity.value.id
    })
    
    if (response.data.code === 200) {
      userStore.user = response.data.data
      localStorage.setItem('user', JSON.stringify(response.data.data))
      ElMessage.success(`恭喜你成为${selectedIdentity.value.name}！`)
      showConfirmDialog.value = false
      router.push('/game')
    } else {
      ElMessage.error(response.data.message || '选择失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    isConfirming.value = false
  }
}

function goBack() {
  router.push('/')
}
</script>

<style scoped lang="scss">
.identity-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(180deg, #0c1445 0%, #1a237e 50%, #283593 100%);
  position: relative;
  overflow-x: hidden;
  padding-bottom: 150px;
  overflow-y: auto;
  height: 100vh;
}

.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  
  &::before {
    content: '';
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-image: 
      radial-gradient(2px 2px at 10% 20%, rgba(255,255,255,0.8), transparent),
      radial-gradient(2px 2px at 30% 50%, rgba(255,255,255,0.6), transparent),
      radial-gradient(1px 1px at 50% 30%, rgba(255,255,255,0.9), transparent),
      radial-gradient(2px 2px at 70% 70%, rgba(255,255,255,0.5), transparent),
      radial-gradient(1px 1px at 90% 40%, rgba(255,255,255,0.7), transparent);
    background-size: 300px 300px;
    animation: twinkle 4s ease-in-out infinite;
  }
}

@keyframes twinkle {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

.header {
  text-align: center;
  padding: 60px 20px 40px;
  position: relative;
  
  .header-content {
    position: relative;
    display: inline-block;
    
    .back-icon {
      position: absolute;
      left: -60px;
      top: 50%;
      transform: translateY(-50%);
      font-size: 28px;
      color: rgba(255, 255, 255, 0.7);
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        color: white;
        transform: translateY(-50%) translateX(-5px);
      }
    }
  }
  
  .title {
    font-size: 48px;
    font-weight: 800;
    color: white;
    margin-bottom: 16px;
    text-shadow: 0 4px 20px rgba(102, 126, 234, 0.5);
  }
  
  .subtitle {
    font-size: 18px;
    color: rgba(255, 255, 255, 0.7);
  }
}

.identity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 30px;
  padding: 20px 60px;
  max-width: 1400px;
  margin: 0 auto;
}

.identity-card {
  position: relative;
  padding: 0;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  border: 3px solid transparent;
  
  &:hover {
    transform: translateY(-10px);
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
  }
  
  &.selected {
    transform: translateY(-10px);
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4), 0 0 30px rgba(102, 126, 234, 0.5);
  }
}

.card-inner {
  padding: 40px 30px;
  
  .card-front {
    text-align: center;
  }
}

.identity-icon {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, rgba(255,255,255,0.1) 0%, rgba(255,255,255,0.05) 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  transition: all 0.3s ease;
  
  .icon-text {
    font-size: 48px;
  }
  
  .identity-card:hover & {
    transform: scale(1.1);
  }
}

.identity-name {
  font-size: 26px;
  font-weight: 700;
  color: #333;
  margin-bottom: 12px;
}

.identity-desc {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 20px;
}

.select-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 20px;
  border-radius: 20px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8ec 100%);
  font-size: 14px;
  color: #666;
  transition: all 0.3s ease;
  
  .el-icon {
    font-size: 24px;
    color: #67c23a;
  }
  
  .identity-card:hover & {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
  }
  
  .selected & {
    background: linear-gradient(135deg, #67c23a 0%, #85ce61 100%);
    color: white;
  }
}

.action-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 60px;
  box-shadow: 0 -10px 40px rgba(0, 0, 0, 0.1);
  z-index: 100;
  
  .selected-info {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .selected-label {
      font-size: 16px;
      color: #666;
    }
    
    .selected-name {
      font-size: 20px;
      font-weight: 700;
    }
  }
  
  .confirm-btn {
    width: 200px;
    height: 50px;
    font-size: 18px;
    font-weight: 600;
    border-radius: 25px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border: none;
    transition: all 0.3s ease;
    
    &:hover:not(:disabled) {
      transform: translateY(-2px);
      box-shadow: 0 8px 25px rgba(102, 126, 234, 0.5);
    }
    
    &:disabled {
      background: #ccc;
      cursor: not-allowed;
    }
  }
}

.confirm-content {
  text-align: center;
  
  .confirm-icon {
    width: 100px;
    height: 100px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 24px;
    
    .icon-text {
      font-size: 48px;
    }
  }
  
  .confirm-title {
    font-size: 32px;
    font-weight: 700;
    color: #333;
    margin-bottom: 12px;
  }
  
  .confirm-desc {
    font-size: 16px;
    color: #666;
    margin-bottom: 24px;
    line-height: 1.6;
  }
}
</style>
