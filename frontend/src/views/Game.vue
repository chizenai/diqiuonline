<template>
  <div class="game-container">
    <div class="game-sidebar">
      <div class="sidebar-header">
        <div class="logo">
          <el-icon class="logo-icon"><Globe /></el-icon>
          <span class="logo-text">地球Online</span>
        </div>
      </div>
      
      <div class="user-profile">
        <el-avatar :size="60" class="profile-avatar">
          <el-icon><User /></el-icon>
        </el-avatar>
        <div class="profile-info">
          <span class="profile-name">{{ userStore.user?.nickname || userStore.user?.username }}</span>
          <div class="profile-identity" :style="{ color: currentIdentity?.color }">
            {{ getIdentityIcon(currentIdentity?.id) }} {{ currentIdentity?.name || '未选择身份' }}
          </div>
        </div>
        <div class="profile-favorability">
          <el-icon><Heart /></el-icon>
          <span>{{ userStore.user?.totalFavorability || 0 }}</span>
        </div>
      </div>
      
      <div class="sidebar-menu">
        <div 
          class="menu-item" 
          :class="{ active: activeMenu === 'home' }"
          @click="activeMenu = 'home'"
        >
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </div>
        <div 
          class="menu-item" 
          :class="{ active: activeMenu === 'task' }"
          @click="activeMenu = 'task'"
        >
          <el-icon><Promotion /></el-icon>
          <span>任务</span>
        </div>
        <div 
          class="menu-item" 
          :class="{ active: activeMenu === 'chat' }"
          @click="goChat"
        >
          <el-icon><ChatDotRound /></el-icon>
          <span>聊天</span>
        </div>
        <div 
          class="menu-item" 
          :class="{ active: activeMenu === 'leaderboard' }"
          @click="goLeaderboard"
        >
          <el-icon><Trophy /></el-icon>
          <span>排行榜</span>
        </div>
      </div>
      
      <div class="sidebar-footer">
        <div class="menu-item" @click="logout">
          <el-icon><SwitchButton /></el-icon>
          <span>退出登录</span>
        </div>
      </div>
    </div>
    
    <div class="game-content">
      <div class="content-header">
        <h2 class="page-title">{{ pageTitle }}</h2>
        <div class="header-actions">
          <el-badge :value="unreadMessages" class="action-badge">
            <el-button type="primary" text @click="goChat">
              <el-icon><ChatDotRound /></el-icon>
            </el-button>
          </el-badge>
          <el-button type="primary" text @click="showTaskDrawer = true">
            <el-icon><Promotion /></el-icon>
            抽取任务
          </el-button>
        </div>
      </div>
      
      <div class="content-body">
        <div v-if="activeMenu === 'home'" class="home-section">
          <div class="welcome-card card">
            <div class="welcome-content">
              <div class="welcome-icon">
                <el-icon><Sunny /></el-icon>
              </div>
              <div class="welcome-text">
                <h3>欢迎回来，{{ userStore.user?.nickname || userStore.user?.username }}！</h3>
                <p>今天也是充满机遇的一天，去认识更多朋友吧！</p>
              </div>
            </div>
          </div>
          
          <div class="stats-grid">
            <div class="stat-card card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #667eea, #764ba2)">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ userStore.user?.totalFavorability || 0 }}</span>
                <span class="stat-label">总好感度</span>
              </div>
            </div>
            <div class="stat-card card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb, #f5576c)">
                <el-icon><ChatDotRound /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ chatCount }}</span>
                <span class="stat-label">今日消息</span>
              </div>
            </div>
            <div class="stat-card card">
              <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe, #00f2fe)">
                <el-icon><Promotion /></el-icon>
              </div>
              <div class="stat-info">
                <span class="stat-value">{{ completedTasks }}</span>
                <span class="stat-label">已完成任务</span>
              </div>
            </div>
          </div>
          
          <div class="tips-card card">
            <h4 class="tips-title">每日小贴士</h4>
            <div class="tips-list">
              <div class="tip-item">
                <el-icon class="tip-icon"><Lightning /></el-icon>
                <span>与其他玩家私聊可以增加好感度</span>
              </div>
              <div class="tip-item">
                <el-icon class="tip-icon"><Trophy /></el-icon>
                <span>完成任务可以获得好感度奖励</span>
              </div>
              <div class="tip-item">
                <el-icon class="tip-icon"><Star /></el-icon>
                <span>好感度越高，在排行榜上的排名越靠前</span>
              </div>
            </div>
          </div>
        </div>
        
        <div v-if="activeMenu === 'task'" class="task-section">
          <div class="task-header-section">
            <h3>我的任务</h3>
            <el-button type="primary" @click="showTaskDrawer = true">
              <el-icon><Plus /></el-icon>
              抽取新任务
            </el-button>
          </div>
          
          <div class="task-list">
            <div v-if="myTasks.length === 0" class="empty-tasks">
              <el-icon class="empty-icon"><DocumentRemove /></el-icon>
              <p>还没有任务，点击上方按钮抽取一个任务吧！</p>
            </div>
            <div v-else class="task-card card" v-for="task in myTasks" :key="task.id">
              <div class="task-info">
                <h4 class="task-name">{{ task.title }}</h4>
                <p class="task-desc">{{ task.description }}</p>
                <div class="task-meta">
                  <el-tag :type="getDifficultyType(task.difficulty)" size="small">
                    {{ getDifficultyText(task.difficulty) }}
                  </el-tag>
                  <el-tag type="warning" size="small">
                    +{{ task.rewardFavorability }} 好感度
                  </el-tag>
                  <el-tag>{{ task.category }}</el-tag>
                </div>
              </div>
              <div class="task-action">
                <el-button type="success" size="small" @click="completeTask(task, index)">
                  完成任务
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <el-drawer
      v-model="showTaskDrawer"
      title="抽取任务"
      size="500px"
      :before-close="handleTaskDrawerClose"
    >
      <div class="task-drawer-content">
        <div v-if="!drawnTask" class="draw-zone">
          <div class="draw-animation" :class="{ spinning: isDrawing }">
            <el-icon class="draw-icon"><MagicStick /></el-icon>
          </div>
          <p class="draw-hint">点击下方按钮抽取今日任务</p>
          <el-button 
            type="primary" 
            size="large" 
            :loading="isDrawing"
            @click="drawTask"
          >
            <el-icon><Promotion /></el-icon>
            抽取任务
          </el-button>
        </div>
        
        <div v-else class="result-zone">
          <div class="result-icon animate-bounce">
            <el-icon><Star /></el-icon>
          </div>
          <h3 class="result-title">任务抽取成功！</h3>
          <div class="result-card card">
            <h4 class="result-task-name">{{ drawnTask.title }}</h4>
            <p class="result-task-desc">{{ drawnTask.description }}</p>
            <div class="result-rewards">
              <div class="reward-item">
                <el-icon><Heart /></el-icon>
                <span>+{{ drawnTask.rewardFavorability }} 好感度</span>
              </div>
              <div class="reward-item">
                <el-icon><TrendCharts /></el-icon>
                <span>{{ getDifficultyText(drawnTask.difficulty) }}</span>
              </div>
            </div>
          </div>
          <div class="result-actions">
            <el-button size="large" @click="drawnTask = null">
              再抽一个
            </el-button>
            <el-button type="primary" size="large" @click="acceptTask">
              接受任务
            </el-button>
          </div>
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()

const identityIconMap = {
  1: '💰',
  2: '🎭',
  3: '🔬',
  4: '📚',
  5: '🎨',
  6: '⚽',
  '1': '💰',
  '2': '🎭',
  '3': '🔬',
  '4': '📚',
  '5': '🎨',
  '6': '⚽'
}

function getIdentityIcon(id) {
  if (!id) return '❓'
  return identityIconMap[id] || '❓'
}

const activeMenu = ref('home')
const showTaskDrawer = ref(false)
const isDrawing = ref(false)
const drawnTask = ref(null)
const myTasks = ref([])
const unreadMessages = ref(3)
const chatCount = ref(12)
const completedTasks = ref(5)
const currentIdentity = ref(null)

const pageTitle = computed(() => {
  const titles = {
    home: '首页',
    task: '任务中心',
    chat: '聊天',
    leaderboard: '排行榜'
  }
  return titles[activeMenu.value] || '首页'
})

onMounted(() => {
  fetchIdentity()
  loadMyTasks()
})

async function fetchIdentity() {
  if (!userStore.user?.identityId) return
  try {
    const response = await api.get(`/identity/${userStore.user.identityId}`)
    if (response.data.code === 200) {
      currentIdentity.value = response.data.data
    }
  } catch (error) {
    console.error('获取身份信息失败')
  }
}

async function loadMyTasks() {
  if (!userStore.user?.id) return
  try {
    const response = await api.get(`/task/myTasks/${userStore.user.id}`)
    if (response.data.code === 200) {
      myTasks.value = response.data.data
    }
  } catch (error) {
    console.error('加载任务列表失败')
  }
}

async function drawTask() {
  isDrawing.value = true
  await new Promise(resolve => setTimeout(resolve, 1500))
  
  try {
    const response = await api.get('/task/draw')
    if (response.data.code === 200) {
      drawnTask.value = response.data.data
    } else {
      ElMessage.error('抽取失败')
    }
  } catch (error) {
    ElMessage.error('网络错误')
  } finally {
    isDrawing.value = false
  }
}

async function acceptTask() {
  if (!drawnTask.value || !userStore.user?.id) return
  
  try {
    const response = await api.post('/task/accept', {
      userId: userStore.user.id,
      taskId: drawnTask.value.id
    })
    
    if (response.data.code === 200) {
      const taskData = {
        ...drawnTask.value,
        userTaskId: response.data.data.userTask.id
      }
      myTasks.value.push(taskData)
      ElMessage.success('任务已接受！')
      showTaskDrawer.value = false
      drawnTask.value = null
    } else {
      ElMessage.error(response.data.message || '接受任务失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}

function handleTaskDrawerClose(done) {
  drawnTask.value = null
  done()
}

function goChat() {
  router.push('/chat')
}

function goLeaderboard() {
  router.push('/leaderboard')
}

function getDifficultyType(difficulty) {
  const types = {
    1: 'success',
    2: 'info',
    3: 'warning',
    4: 'danger',
    5: 'danger'
  }
  return types[difficulty] || 'info'
}

function getDifficultyText(difficulty) {
  const texts = {
    1: '简单',
    2: '普通',
    3: '困难',
    4: '专家',
    5: '大师'
  }
  return texts[difficulty] || '普通'
}

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}

async function completeTask(task, index) {
  if (!task.userTaskId || !userStore.user?.id) {
    ElMessage.error('任务信息不完整')
    return
  }
  
  try {
    const response = await api.post('/task/complete', {
      userTaskId: task.userTaskId,
      userId: userStore.user.id
    })
    
    if (response.data.code === 200) {
      const rewardFavorability = response.data.data.rewardFavorability
      
      try {
        await api.post('/favorability/add', {
          fromUserId: userStore.user.id,
          toUserId: userStore.user.id,
          amount: rewardFavorability
        })
        
        if (userStore.user.totalFavorability !== undefined) {
          userStore.user.totalFavorability += rewardFavorability
        } else {
          userStore.user.totalFavorability = rewardFavorability
        }
        localStorage.setItem('user', JSON.stringify(userStore.user))
        
        const newFavorability = userStore.user.totalFavorability || 0
        if (newFavorability >= 30 && (newFavorability - rewardFavorability) < 30) {
          ElMessage.success('恭喜！你的好感度达到30，解锁了精英频道！')
        }
      } catch (favError) {
        console.error('更新好感度失败')
      }
      
      myTasks.value.splice(index, 1)
      completedTasks.value++
      ElMessage.success(`任务完成！获得 ${rewardFavorability} 好感度！`)
    } else {
      ElMessage.error(response.data.message || '完成任务失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  }
}
</script>

<style scoped lang="scss">
.game-container {
  display: flex;
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.game-sidebar {
  width: 280px;
  background: linear-gradient(180deg, #1a237e 0%, #0d47a1 100%);
  display: flex;
  flex-direction: column;
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.1);
}

.sidebar-header {
  padding: 30px;
  
  .logo {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .logo-icon {
      font-size: 32px;
      color: #64b5f6;
    }
    
    .logo-text {
      font-size: 20px;
      font-weight: 700;
      color: white;
    }
  }
}

.user-profile {
  padding: 20px 30px;
  background: rgba(255, 255, 255, 0.05);
  margin: 0 15px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  
  .profile-avatar {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
  
  .profile-info {
    text-align: center;
    
    .profile-name {
      display: block;
      font-size: 16px;
      font-weight: 600;
      color: white;
      margin-bottom: 4px;
    }
    
    .profile-identity {
      font-size: 13px;
      opacity: 0.9;
    }
  }
  
  .profile-favorability {
    display: flex;
    align-items: center;
    gap: 6px;
    background: rgba(255, 255, 255, 0.1);
    padding: 6px 16px;
    border-radius: 20px;
    
    .el-icon {
      color: #ff6b6b;
    }
    
    span {
      color: white;
      font-weight: 600;
    }
  }
}

.sidebar-menu {
  flex: 1;
  padding: 30px 15px;
  
  .menu-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 14px 20px;
    border-radius: 12px;
    color: rgba(255, 255, 255, 0.7);
    cursor: pointer;
    transition: all 0.3s ease;
    margin-bottom: 8px;
    
    .el-icon {
      font-size: 22px;
    }
    
    span {
      font-size: 15px;
      font-weight: 500;
    }
    
    &:hover {
      background: rgba(255, 255, 255, 0.1);
      color: white;
    }
    
    &.active {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
    }
  }
}

.sidebar-footer {
  padding: 20px 15px 30px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  
  .menu-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 14px 20px;
    border-radius: 12px;
    color: rgba(255, 255, 255, 0.7);
    cursor: pointer;
    transition: all 0.3s ease;
    
    &:hover {
      background: rgba(255, 107, 107, 0.2);
      color: #ff6b6b;
    }
  }
}

.game-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.content-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 40px;
  background: white;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  
  .page-title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
  }
  
  .header-actions {
    display: flex;
    gap: 16px;
    align-items: center;
    
    .action-badge {
      :deep(.el-badge__content) {
        background: #ff6b6b;
      }
    }
  }
}

.content-body {
  flex: 1;
  padding: 30px 40px;
  overflow-y: auto;
}

.home-section {
  .welcome-card {
    padding: 30px;
    margin-bottom: 30px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    border: none;
    
    .welcome-content {
      display: flex;
      align-items: center;
      gap: 24px;
      
      .welcome-icon {
        width: 80px;
        height: 80px;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        
        .el-icon {
          font-size: 40px;
        }
      }
      
      .welcome-text {
        h3 {
          font-size: 24px;
          margin-bottom: 8px;
        }
        
        p {
          font-size: 15px;
          opacity: 0.9;
        }
      }
    }
  }
  
  .stats-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 24px;
    margin-bottom: 30px;
    
    .stat-card {
      padding: 24px;
      display: flex;
      align-items: center;
      gap: 20px;
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 16px;
        display: flex;
        align-items: center;
        justify-content: center;
        
        .el-icon {
          font-size: 28px;
          color: white;
        }
      }
      
      .stat-info {
        display: flex;
        flex-direction: column;
        
        .stat-value {
          font-size: 32px;
          font-weight: 700;
          color: #333;
        }
        
        .stat-label {
          font-size: 14px;
          color: #999;
          margin-top: 4px;
        }
      }
    }
  }
  
  .tips-card {
    padding: 24px;
    
    .tips-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
      margin-bottom: 20px;
    }
    
    .tips-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
      
      .tip-item {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 12px 16px;
        background: #f5f7fa;
        border-radius: 10px;
        
        .tip-icon {
          font-size: 20px;
          color: #667eea;
        }
        
        span {
          color: #666;
          font-size: 14px;
        }
      }
    }
  }
}

.task-section {
  .task-header-section {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 24px;
    
    h3 {
      font-size: 22px;
      font-weight: 600;
      color: #333;
    }
  }
  
  .task-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
    
    .empty-tasks {
      text-align: center;
      padding: 60px 0;
      
      .empty-icon {
        font-size: 64px;
        color: #ccc;
        margin-bottom: 16px;
      }
      
      p {
        color: #999;
        font-size: 16px;
      }
    }
    
    .task-card {
      padding: 24px;
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .task-info {
        flex: 1;
        
        .task-name {
          font-size: 18px;
          font-weight: 600;
          color: #333;
          margin-bottom: 8px;
        }
        
        .task-desc {
          font-size: 14px;
          color: #666;
          margin-bottom: 12px;
        }
        
        .task-meta {
          display: flex;
          gap: 10px;
        }
      }
    }
  }
}

.task-drawer-content {
  padding: 20px 0;
  
  .draw-zone {
    text-align: center;
    padding: 40px 0;
    
    .draw-animation {
      width: 120px;
      height: 120px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 30px;
      box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
      
      &.spinning {
        animation: spin 0.5s linear infinite;
      }
      
      .draw-icon {
        font-size: 50px;
        color: white;
      }
    }
    
    .draw-hint {
      color: #666;
      margin-bottom: 30px;
    }
  }
  
  .result-zone {
    text-align: center;
    
    .result-icon {
      font-size: 80px;
      color: #ffd700;
      margin-bottom: 20px;
    }
    
    .result-title {
      font-size: 24px;
      font-weight: 700;
      color: #333;
      margin-bottom: 24px;
    }
    
    .result-card {
      padding: 30px;
      margin-bottom: 30px;
      
      .result-task-name {
        font-size: 22px;
        font-weight: 700;
        color: #333;
        margin-bottom: 12px;
      }
      
      .result-task-desc {
        font-size: 15px;
        color: #666;
        margin-bottom: 20px;
        line-height: 1.6;
      }
      
      .result-rewards {
        display: flex;
        justify-content: center;
        gap: 40px;
        
        .reward-item {
          display: flex;
          align-items: center;
          gap: 8px;
          color: #667eea;
          font-weight: 600;
          
          .el-icon {
            font-size: 20px;
          }
        }
      }
    }
    
    .result-actions {
      display: flex;
      gap: 16px;
      justify-content: center;
    }
  }
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}
</style>
