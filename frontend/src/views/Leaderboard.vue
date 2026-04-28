<template>
  <div class="leaderboard-container">
    <div class="particles-bg"></div>
    
    <div class="header">
      <div class="header-content">
        <el-icon class="back-icon" @click="goBack"><ArrowLeft /></el-icon>
        <div class="header-text">
          <h1 class="title">好感度排行榜</h1>
          <p class="subtitle">看看谁是最受欢迎的冒险家！</p>
        </div>
      </div>
    </div>

    <div class="podium-section">
      <div class="podium-row">
        <div class="podium-item second" v-if="podiumUsers[1]">
          <div class="podium-avatar">
            <el-avatar :size="70">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="rank-badge">2</div>
          </div>
          <div class="podium-info">
            <span class="podium-name">{{ podiumUsers[1].nickname || podiumUsers[1].username }}</span>
            <div class="podium-favorability">
              <el-icon><Heart /></el-icon>
              <span>{{ podiumUsers[1].totalFavorability }}</span>
            </div>
          </div>
          <div class="podium-stand stand-silver"></div>
        </div>
        
        <div class="podium-item first" v-if="podiumUsers[0]">
          <div class="crown">
            <el-icon><Trophy /></el-icon>
          </div>
          <div class="podium-avatar">
            <el-avatar :size="90">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="rank-badge">1</div>
          </div>
          <div class="podium-info">
            <span class="podium-name">{{ podiumUsers[0].nickname || podiumUsers[0].username }}</span>
            <div class="podium-favorability">
              <el-icon><Heart /></el-icon>
              <span>{{ podiumUsers[0].totalFavorability }}</span>
            </div>
          </div>
          <div class="podium-stand stand-gold"></div>
        </div>
        
        <div class="podium-item third" v-if="podiumUsers[2]">
          <div class="podium-avatar">
            <el-avatar :size="60">
              <el-icon><User /></el-icon>
            </el-avatar>
            <div class="rank-badge">3</div>
          </div>
          <div class="podium-info">
            <span class="podium-name">{{ podiumUsers[2].nickname || podiumUsers[2].username }}</span>
            <div class="podium-favorability">
              <el-icon><Heart /></el-icon>
              <span>{{ podiumUsers[2].totalFavorability }}</span>
            </div>
          </div>
          <div class="podium-stand stand-bronze"></div>
        </div>
      </div>
    </div>

    <div class="list-section">
      <div class="list-header">
        <h3>完整榜单</h3>
        <div class="my-rank" v-if="myRank">
          <span>我的排名：</span>
          <span class="rank-number" :class="{ highlight: myRank.rank <= 10 }">
            <template v-if="myRank.rank <= 3">
              <el-icon><Trophy /></el-icon>
            </template>
            第 {{ myRank.rank }} 名
          </span>
          <span class="rank-favorability">
            <el-icon><Heart /></el-icon>
            {{ myRank.favorability }}
          </span>
        </div>
      </div>
      
      <div class="rank-list">
        <div 
          class="rank-item card" 
          v-for="(user, index) in otherUsers" 
          :key="user.id"
          :class="{ 'my-rank-item': userStore.user?.id === user.id }"
        >
          <div class="rank-number">
            <span v-if="index + 4 <= 3" class="medal" :class="'medal-' + (index + 4)">
              {{ index + 4 }}
            </span>
            <span v-else class="number">{{ index + 4 }}</span>
          </div>
          <div class="rank-avatar">
            <el-avatar :size="50">
              <el-icon><User /></el-icon>
            </el-avatar>
          </div>
          <div class="rank-info">
            <span class="rank-name">
              {{ user.nickname || user.username }}
              <el-tag v-if="userStore.user?.id === user.id" type="primary" size="small" effect="plain">我</el-tag>
            </span>
            <span class="rank-identity" v-if="user.identityName">
              {{ user.identityIcon }} {{ user.identityName }}
            </span>
          </div>
          <div class="rank-favorability">
            <div class="favorability-bar">
              <div 
                class="favorability-fill" 
                :style="{ width: getBarWidth(user.totalFavorability) + '%' }"
              ></div>
            </div>
            <span class="favorability-value">
              <el-icon><Heart /></el-icon>
              {{ user.totalFavorability }}
            </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import api from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()

const leaderboard = ref([])
const maxFavorability = ref(1)

const podiumUsers = computed(() => {
  return leaderboard.value.slice(0, 3)
})

const otherUsers = computed(() => {
  return leaderboard.value.slice(3)
})

const myRank = computed(() => {
  if (!userStore.user) return null
  const rank = leaderboard.value.findIndex(u => u.id === userStore.user.id)
  if (rank === -1) return null
  return {
    rank: rank + 1,
    favorability: leaderboard.value[rank].totalFavorability
  }
})

onMounted(() => {
  fetchLeaderboard()
})

async function fetchLeaderboard() {
  try {
    const response = await api.get('/favorability/leaderboard')
    if (response.data.code === 200) {
      leaderboard.value = response.data.data
      if (leaderboard.value.length === 0) {
        generateMockData()
      } else {
        maxFavorability.value = Math.max(...leaderboard.value.map(u => u.totalFavorability), 1)
      }
    } else {
      generateMockData()
    }
  } catch (error) {
    generateMockData()
  }
}

function generateMockData() {
  const identities = [
    { name: '富商', icon: '💰' },
    { name: '官商', icon: '🎭' },
    { name: '科学家', icon: '🔬' },
    { name: '学生', icon: '📚' },
    { name: '艺术家', icon: '🎨' },
    { name: '运动员', icon: '⚽' }
  ]
  
  const names = ['小明', '小红', '小刚', '小美', '小华', '小丽', '小强', '小芳', '小军', '小燕', '小龙', '小凤', '小虎', '小娟', '小牛', '小敏']
  
  leaderboard.value = Array.from({ length: 20 }, (_, i) => {
    const identity = identities[Math.floor(Math.random() * identities.length)]
    return {
      id: i + 1,
      username: `user${i + 1}`,
      nickname: names[i % names.length],
      totalFavorability: Math.floor(5000 / (i + 1)) + Math.floor(Math.random() * 500),
      identityName: identity.name,
      identityIcon: identity.icon
    }
  })
  
  if (userStore.user) {
    const userIndex = leaderboard.value.findIndex(u => u.id === userStore.user.id)
    if (userIndex === -1) {
      const randomPosition = Math.floor(Math.random() * 10)
      leaderboard.value.splice(randomPosition, 0, {
        ...userStore.user,
        totalFavorability: userStore.user.totalFavorability || 500,
        identityName: identities[Math.floor(Math.random() * identities.length)].name,
        identityIcon: identities[Math.floor(Math.random() * identities.length)].icon
      })
    }
  }
  
  maxFavorability.value = Math.max(...leaderboard.value.map(u => u.totalFavorability), 1)
}

function getBarWidth(favorability) {
  return (favorability / maxFavorability.value) * 100
}

function goBack() {
  router.push('/game')
}
</script>

<style scoped lang="scss">
.leaderboard-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(180deg, #0c1445 0%, #1a237e 50%, #283593 100%);
  position: relative;
  padding-bottom: 60px;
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
      radial-gradient(2px 2px at 10% 20%, rgba(255,215,0,0.6), transparent),
      radial-gradient(2px 2px at 30% 50%, rgba(255,215,0,0.4), transparent),
      radial-gradient(1px 1px at 50% 30%, rgba(255,215,0,0.7), transparent),
      radial-gradient(2px 2px at 70% 70%, rgba(255,215,0,0.5), transparent);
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
  padding: 50px 20px 30px;
  position: relative;
  
  .header-content {
    position: relative;
    display: inline-block;
    
    .back-icon {
      position: absolute;
      left: -60px;
      top: 10px;
      font-size: 28px;
      color: rgba(255, 255, 255, 0.7);
      cursor: pointer;
      transition: all 0.3s ease;
      
      &:hover {
        color: white;
        transform: translateX(-5px);
      }
    }
  }
  
  .title {
    font-size: 42px;
    font-weight: 800;
    background: linear-gradient(135deg, #ffd700 0%, #ffed4e 50%, #ffd700 100%);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
    margin-bottom: 10px;
    text-shadow: 0 4px 20px rgba(255, 215, 0, 0.3);
  }
  
  .subtitle {
    font-size: 16px;
    color: rgba(255, 255, 255, 0.7);
  }
}

.podium-section {
  padding: 30px 20px;
  max-width: 800px;
  margin: 0 auto;
}

.podium-row {
  display: flex;
  align-items: flex-end;
  justify-content: center;
  gap: 20px;
}

.podium-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  
  &.second {
    .podium-avatar {
      .rank-badge {
        background: linear-gradient(135deg, #c0c0c0 0%, #e8e8e8 100%);
      }
    }
  }
  
  &.first {
    .crown {
      font-size: 40px;
      color: #ffd700;
      margin-bottom: 10px;
      animation: bounce 1s ease-in-out infinite;
    }
    
    .podium-avatar {
      width: 110px;
      height: 110px;
      
      .el-avatar {
        background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
        box-shadow: 0 0 30px rgba(255, 215, 0, 0.5);
      }
      
      .rank-badge {
        background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
        color: #333;
        font-size: 18px;
        width: 36px;
        height: 36px;
      }
    }
  }
  
  &.third {
    .podium-avatar {
      .rank-badge {
        background: linear-gradient(135deg, #cd7f32 0%, #daa520 100%);
      }
    }
  }
  
  .podium-avatar {
    position: relative;
    margin-bottom: 12px;
    
    .el-avatar {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
    
    .rank-badge {
      position: absolute;
      bottom: -5px;
      right: -5px;
      width: 32px;
      height: 32px;
      border-radius: 50%;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: white;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 700;
      font-size: 16px;
      box-shadow: 0 2px 10px rgba(0, 0, 0, 0.2);
    }
  }
  
  .podium-info {
    text-align: center;
    margin-bottom: 16px;
    
    .podium-name {
      display: block;
      font-size: 18px;
      font-weight: 700;
      color: white;
      margin-bottom: 6px;
    }
    
    .podium-favorability {
      display: flex;
      align-items: center;
      justify-content: center;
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
  
  .podium-stand {
    width: 120px;
    border-radius: 8px 8px 0 0;
    
    &.stand-gold {
      height: 120px;
      background: linear-gradient(180deg, #ffd700 0%, #b8860b 100%);
      box-shadow: 0 -4px 20px rgba(255, 215, 0, 0.5);
    }
    
    &.stand-silver {
      height: 90px;
      background: linear-gradient(180deg, #c0c0c0 0%, #808080 100%);
      box-shadow: 0 -4px 20px rgba(192, 192, 192, 0.5);
    }
    
    &.stand-bronze {
      height: 70px;
      background: linear-gradient(180deg, #cd7f32 0%, #8b4513 100%);
      box-shadow: 0 -4px 20px rgba(205, 127, 50, 0.5);
    }
  }
}

.list-section {
  max-width: 800px;
  margin: 40px auto 0;
  padding: 0 20px;
  
  .list-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 20px;
    
    h3 {
      font-size: 20px;
      font-weight: 700;
      color: white;
    }
    
    .my-rank {
      display: flex;
      align-items: center;
      gap: 12px;
      background: rgba(255, 255, 255, 0.1);
      padding: 10px 20px;
      border-radius: 25px;
      
      span {
        color: rgba(255, 255, 255, 0.8);
        font-size: 14px;
      }
      
      .rank-number {
        font-weight: 700;
        display: flex;
        align-items: center;
        gap: 4px;
        
        &.highlight {
          color: #ffd700;
        }
        
        .el-icon {
          color: #ffd700;
        }
      }
      
      .rank-favorability {
        display: flex;
        align-items: center;
        gap: 4px;
        
        .el-icon {
          color: #ff6b6b;
        }
      }
    }
  }
}

.rank-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.rank-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateX(5px);
  }
  
  &.my-rank-item {
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.2) 0%, rgba(118, 75, 162, 0.2) 100%);
    border: 1px solid rgba(102, 126, 234, 0.3);
  }
  
  .rank-number {
    width: 40px;
    text-align: center;
    
    .medal {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      color: white;
      font-weight: 700;
      font-size: 14px;
      
      &.medal-1 {
        background: linear-gradient(135deg, #ffd700 0%, #ffed4e 100%);
        color: #333;
      }
      
      &.medal-2 {
        background: linear-gradient(135deg, #c0c0c0 0%, #e8e8e8 100%);
        color: #333;
      }
      
      &.medal-3 {
        background: linear-gradient(135deg, #cd7f32 0%, #daa520 100%);
      }
    }
    
    .number {
      font-size: 18px;
      font-weight: 600;
      color: rgba(255, 255, 255, 0.6);
    }
  }
  
  .rank-avatar {
    .el-avatar {
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    }
  }
  
  .rank-info {
    flex: 1;
    min-width: 0;
    display: flex;
    flex-direction: column;
    gap: 4px;
    
    .rank-name {
      font-size: 16px;
      font-weight: 600;
      color: #333;
      display: flex;
      align-items: center;
      gap: 8px;
    }
    
    .rank-identity {
      font-size: 13px;
      color: #999;
    }
  }
  
  .rank-favorability {
    display: flex;
    flex-direction: column;
    align-items: flex-end;
    gap: 8px;
    min-width: 120px;
    
    .favorability-bar {
      width: 100px;
      height: 6px;
      background: #e0e0e0;
      border-radius: 3px;
      overflow: hidden;
      
      .favorability-fill {
        height: 100%;
        background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
        border-radius: 3px;
        transition: width 0.5s ease;
      }
    }
    
    .favorability-value {
      display: flex;
      align-items: center;
      gap: 4px;
      font-size: 14px;
      font-weight: 600;
      color: #667eea;
      
      .el-icon {
        color: #ff6b6b;
      }
    }
  }
}
</style>
