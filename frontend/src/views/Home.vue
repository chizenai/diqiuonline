<template>
  <div class="home-container">
    <div class="particles-bg" ref="particlesBg"></div>
    
    <div class="nav-bar">
      <div class="logo">
        <el-icon class="logo-icon"><Globe /></el-icon>
        <span class="logo-text">地球Online</span>
      </div>
      <div class="nav-actions">
        <template v-if="!userStore.isLoggedIn">
          <el-button type="text" @click="goLogin" class="nav-btn">登录</el-button>
          <el-button type="primary" @click="goRegister" class="nav-btn register-btn">注册</el-button>
        </template>
        <template v-else>
          <el-avatar :size="40" class="user-avatar">
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="user-info">
            <span class="user-name">{{ userStore.user?.nickname || userStore.user?.username }}</span>
            <div class="user-favorability">
              <el-icon><Heart /></el-icon>
              <span>{{ userStore.user?.totalFavorability || 0 }}</span>
            </div>
          </div>
          <el-button type="danger" text @click="logout">退出</el-button>
        </template>
      </div>
    </div>

    <div class="main-content">
      <div class="hero-section">
        <h1 class="hero-title animate-fade-in">
          <span class="gradient-text">地球Online</span>
        </h1>
        <p class="hero-subtitle animate-fade-in" style="animation-delay: 0.2s;">
          开启你的虚拟人生，结识志同道合的朋友
        </p>
      </div>

      <div class="earth-container" @click="handleEarthClick">
        <div class="earth-wrapper" :class="{ spinning: isSpinning, clickable: userStore.isLoggedIn }">
          <canvas ref="earthCanvas" class="earth-canvas"></canvas>
          <div class="earth-glow"></div>
        </div>
        <div class="earth-hint" v-if="userStore.isLoggedIn">
          <el-icon class="hint-icon"><Mouse /></el-icon>
          <span>点击地球开始游戏</span>
        </div>
      </div>

      <div class="draw-section animate-fade-in" style="animation-delay: 0.4s;">
        <div class="current-task-card card" v-if="currentTask">
          <div class="current-task-header">
            <el-icon class="task-icon"><Star /></el-icon>
            <span class="task-title">当前任务</span>
          </div>
          <h4 class="current-task-name">{{ currentTask.title }}</h4>
          <p class="current-task-desc">{{ currentTask.description }}</p>
          <div class="current-task-meta">
            <el-tag :type="getDifficultyType(currentTask.difficulty)" size="small">
              {{ getDifficultyText(currentTask.difficulty) }}
            </el-tag>
            <el-tag type="warning" size="small">
              +{{ currentTask.rewardFavorability }} 好感度
            </el-tag>
          </div>
        </div>
        
        <el-button 
          type="primary" 
          size="default" 
          class="draw-btn-small"
          :loading="isDrawing"
          @click="drawTask"
        >
          <el-icon class="btn-icon"><Promotion /></el-icon>
          抽取任务
        </el-button>
      </div>
    </div>

    <el-dialog 
      v-model="showTaskModal" 
      title="任务抽取成功！" 
      width="500px"
      :show-close="false"
      custom-class="task-dialog"
    >
      <div class="modal-content">
        <div class="modal-icon animate-bounce">
          <el-icon><Star /></el-icon>
        </div>
        <h2 class="modal-task-title">{{ currentTask?.title }}</h2>
        <p class="modal-task-desc">{{ currentTask?.description }}</p>
        <div class="modal-rewards">
          <div class="reward-item">
            <el-icon><Trophy /></el-icon>
            <span>+{{ currentTask?.rewardFavorability }} 好感度</span>
          </div>
          <div class="reward-item">
            <el-icon><TrendCharts /></el-icon>
            <span>难度: {{ getDifficultyText(currentTask?.difficulty) }}</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button type="primary" size="large" @click="showTaskModal = false">
          开始挑战！
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'
import * as THREE from 'three'

const router = useRouter()
const userStore = useUserStore()

const earthCanvas = ref(null)
const isSpinning = ref(true)
const currentTask = ref(null)
const isDrawing = ref(false)
const showTaskModal = ref(false)

let scene, camera, renderer, earth, clouds
let animationId

onMounted(() => {
  initEarth()
  animate()
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  if (renderer) {
    renderer.dispose()
  }
})

function initEarth() {
  if (!earthCanvas.value) return

  scene = new THREE.Scene()
  
  camera = new THREE.PerspectiveCamera(45, 1, 0.1, 1000)
  camera.position.z = 3

  renderer = new THREE.WebGLRenderer({
    canvas: earthCanvas.value,
    antialias: true,
    alpha: true
  })
  renderer.setSize(300, 300)
  renderer.setPixelRatio(window.devicePixelRatio)

  const ambientLight = new THREE.AmbientLight(0x333333)
  scene.add(ambientLight)

  const directionalLight = new THREE.DirectionalLight(0xffffff, 1.5)
  directionalLight.position.set(5, 3, 5)
  scene.add(directionalLight)

  const earthGeometry = new THREE.SphereGeometry(1, 64, 64)
  
  const canvas = document.createElement('canvas')
  canvas.width = 1024
  canvas.height = 512
  const ctx = canvas.getContext('2d')
  
  const gradient = ctx.createLinearGradient(0, 0, canvas.width, canvas.height)
  gradient.addColorStop(0, '#1e3a5f')
  gradient.addColorStop(0.3, '#2d5a8c')
  gradient.addColorStop(0.5, '#3d7ab8')
  gradient.addColorStop(0.7, '#2d5a8c')
  gradient.addColorStop(1, '#1e3a5f')
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, canvas.width, canvas.height)
  
  ctx.fillStyle = '#2d8a4e'
  for (let i = 0; i < 20; i++) {
    const x = Math.random() * canvas.width
    const y = Math.random() * canvas.height
    const size = 20 + Math.random() * 60
    ctx.beginPath()
    ctx.ellipse(x, y, size, size * 0.6, Math.random() * Math.PI, 0, Math.PI * 2)
    ctx.fill()
  }
  
  ctx.fillStyle = '#4da66b'
  for (let i = 0; i < 15; i++) {
    const x = Math.random() * canvas.width
    const y = Math.random() * canvas.height
    const size = 10 + Math.random() * 40
    ctx.beginPath()
    ctx.ellipse(x, y, size, size * 0.5, Math.random() * Math.PI, 0, Math.PI * 2)
    ctx.fill()
  }

  const earthTexture = new THREE.CanvasTexture(canvas)
  
  const earthMaterial = new THREE.MeshPhongMaterial({
    map: earthTexture,
    bumpScale: 0.05,
    specular: new THREE.Color(0x333333),
    shininess: 5
  })

  earth = new THREE.Mesh(earthGeometry, earthMaterial)
  scene.add(earth)

  const cloudsGeometry = new THREE.SphereGeometry(1.02, 64, 64)
  const cloudsCanvas = document.createElement('canvas')
  cloudsCanvas.width = 1024
  cloudsCanvas.height = 512
  const cloudsCtx = cloudsCanvas.getContext('2d')
  
  cloudsCtx.fillStyle = 'rgba(255, 255, 255, 0)'
  cloudsCtx.fillRect(0, 0, cloudsCanvas.width, cloudsCanvas.height)
  
  cloudsCtx.fillStyle = 'rgba(255, 255, 255, 0.4)'
  for (let i = 0; i < 50; i++) {
    const x = Math.random() * cloudsCanvas.width
    const y = Math.random() * cloudsCanvas.height
    const size = 20 + Math.random() * 80
    cloudsCtx.beginPath()
    cloudsCtx.ellipse(x, y, size, size * 0.4, Math.random() * Math.PI, 0, Math.PI * 2)
    cloudsCtx.fill()
  }

  const cloudsTexture = new THREE.CanvasTexture(cloudsCanvas)
  const cloudsMaterial = new THREE.MeshPhongMaterial({
    map: cloudsTexture,
    transparent: true,
    opacity: 0.8
  })

  clouds = new THREE.Mesh(cloudsGeometry, cloudsMaterial)
  scene.add(clouds)

  const starGeometry = new THREE.BufferGeometry()
  const starCount = 2000
  const positions = new Float32Array(starCount * 3)
  
  for (let i = 0; i < starCount * 3; i += 3) {
    positions[i] = (Math.random() - 0.5) * 10
    positions[i + 1] = (Math.random() - 0.5) * 10
    positions[i + 2] = (Math.random() - 0.5) * 10
  }
  
  starGeometry.setAttribute('position', new THREE.BufferAttribute(positions, 3))
  
  const starMaterial = new THREE.PointsMaterial({
    color: 0xffffff,
    size: 0.02,
    transparent: true,
    opacity: 0.8
  })
  
  const stars = new THREE.Points(starGeometry, starMaterial)
  scene.add(stars)
}

function animate() {
  animationId = requestAnimationFrame(animate)
  
  if (earth && isSpinning.value) {
    earth.rotation.y += 0.002
  }
  if (clouds && isSpinning.value) {
    clouds.rotation.y += 0.003
  }
  
  if (renderer && scene && camera) {
    renderer.render(scene, camera)
  }
}

async function drawTask() {
  if (isDrawing.value) return
  isDrawing.value = true
  
  try {
    const response = await api.get('/task/draw')
    if (response.data.code === 200) {
      currentTask.value = response.data.data
      showTaskModal.value = true
      ElMessage.success('任务抽取成功！')
    } else {
      ElMessage.error(response.data.message || '抽取失败')
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试')
  } finally {
    isDrawing.value = false
  }
}

function handleEarthClick() {
  if (userStore.isLoggedIn) {
    if (userStore.user?.identityId) {
      router.push('/game')
    } else {
      router.push('/identity-select')
    }
  } else {
    ElMessage.info('请先登录以开始游戏')
    router.push('/login')
  }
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

function goLogin() {
  router.push('/login')
}

function goRegister() {
  router.push('/register')
}

function logout() {
  userStore.logout()
  ElMessage.success('已退出登录')
  router.push('/')
}
</script>

<style scoped lang="scss">
.home-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #0c1445 0%, #1a237e 50%, #0d47a1 100%);
  position: relative;
  overflow: hidden;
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
      radial-gradient(2px 2px at 20% 30%, white, transparent),
      radial-gradient(2px 2px at 60% 70%, white, transparent),
      radial-gradient(1px 1px at 50% 50%, white, transparent),
      radial-gradient(1px 1px at 80% 10%, white, transparent),
      radial-gradient(2px 2px at 90% 60%, white, transparent);
    background-size: 200px 200px;
    animation: twinkle 4s ease-in-out infinite;
  }
}

@keyframes twinkle {
  0%, 100% { opacity: 0.5; }
  50% { opacity: 1; }
}

.nav-bar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 70px;
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(20px);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 40px;
  z-index: 100;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
  
  .logo-icon {
    font-size: 32px;
    color: #64b5f6;
  }
  
  .logo-text {
    font-size: 24px;
    font-weight: 700;
    color: white;
    letter-spacing: 2px;
  }
}

.nav-actions {
  display: flex;
  align-items: center;
  gap: 20px;
  
  .nav-btn {
    color: white;
    font-size: 16px;
    padding: 8px 20px;
    
    &:hover {
      color: #64b5f6;
    }
  }
  
  .register-btn {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    color: white;
    border-radius: 20px;
    padding: 8px 24px;
    
    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 4px 20px rgba(102, 126, 234, 0.5);
    }
  }
  
  .user-avatar {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  }
  
  .user-info {
    display: flex;
    flex-direction: column;
    gap: 2px;
  }
  
  .user-name {
    color: white;
    font-weight: 500;
  }
  
  .user-favorability {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 13px;
    color: rgba(255, 255, 255, 0.9);
    
    .el-icon {
      color: #ff6b6b;
    }
  }
}

.main-content {
  padding-top: 80px;
  padding-bottom: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  height: 100vh;
  gap: 10px;
}

.hero-section {
  text-align: center;
  margin-bottom: 10px;
  
  .hero-title {
    font-size: 42px;
    font-weight: 800;
    margin-bottom: 4px;
    
    .gradient-text {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
      background-clip: text;
      filter: drop-shadow(0 4px 20px rgba(102, 126, 234, 0.5));
    }
  }
  
  .hero-subtitle {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.8);
    letter-spacing: 2px;
  }
}

.earth-container {
  position: relative;
  margin: 5px 0 10px 0;
  
  .earth-wrapper {
    position: relative;
    width: 300px;
    height: 300px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    
    &.clickable {
      cursor: pointer;
      
      &:hover {
        .earth-canvas {
          transform: scale(1.05);
        }
        
        .earth-glow {
          opacity: 1;
          transform: scale(1.1);
        }
      }
    }
    
    .earth-canvas {
      width: 100%;
      height: 100%;
      border-radius: 50%;
      transition: transform 0.3s ease;
    }
    
    .earth-glow {
      position: absolute;
      top: -20px;
      left: -20px;
      right: -20px;
      bottom: -20px;
      border-radius: 50%;
      background: radial-gradient(circle, rgba(102, 126, 234, 0.4) 0%, transparent 70%);
      opacity: 0.5;
      transition: all 0.3s ease;
      animation: pulse-glow 3s ease-in-out infinite;
    }
  }
  
  .earth-hint {
    position: absolute;
    bottom: -50px;
    left: 50%;
    transform: translateX(-50%);
    display: flex;
    align-items: center;
    gap: 8px;
    color: rgba(255, 255, 255, 0.7);
    font-size: 14px;
    animation: float 2s ease-in-out infinite;
    
    .hint-icon {
      font-size: 18px;
    }
  }
}

@keyframes pulse-glow {
  0%, 100% {
    opacity: 0.5;
    transform: scale(1);
  }
  50% {
    opacity: 0.8;
    transform: scale(1.05);
  }
}

.draw-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
  width: 100%;
  max-width: 380px;
}

.current-task-card {
  width: 100%;
  padding: 16px 20px;
  text-align: left;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  
  .current-task-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 10px;
    
    .task-icon {
      font-size: 18px;
      color: #667eea;
    }
    
    .task-title {
      font-size: 14px;
      font-weight: 600;
      color: #667eea;
    }
  }
  
  .current-task-name {
    font-size: 16px;
    font-weight: 700;
    color: #333;
    margin-bottom: 6px;
  }
  
  .current-task-desc {
    font-size: 13px;
    color: #666;
    margin-bottom: 10px;
    line-height: 1.5;
  }
  
  .current-task-meta {
    display: flex;
    gap: 8px;
  }
}

.draw-btn-small {
  height: 40px;
  min-width: 140px;
  font-size: 15px;
  font-weight: 600;
  border-radius: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
  
  .btn-icon {
    font-size: 16px;
  }
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
  }
  
  &:active {
    transform: translateY(0);
  }
}

:deep(.task-dialog) {
  .el-dialog__header {
    text-align: center;
    padding-bottom: 0;
  }
  
  .el-dialog__title {
    font-size: 24px;
    font-weight: 700;
    color: #667eea;
  }
  
  .el-dialog__footer {
    text-align: center;
    padding-top: 0;
  }
}

.modal-content {
  text-align: center;
  padding: 20px 0;
  
  .modal-icon {
    font-size: 80px;
    color: #ffd700;
    margin-bottom: 20px;
  }
  
  .modal-task-title {
    font-size: 28px;
    font-weight: 700;
    color: #333;
    margin-bottom: 12px;
  }
  
  .modal-task-desc {
    font-size: 16px;
    color: #666;
    margin-bottom: 24px;
    line-height: 1.6;
  }
  
  .modal-rewards {
    display: flex;
    justify-content: center;
    gap: 40px;
    
    .reward-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;
      color: #667eea;
      font-weight: 500;
      
      .el-icon {
        font-size: 24px;
      }
    }
  }
}
</style>
