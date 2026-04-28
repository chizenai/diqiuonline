<template>
  <div class="chat-container">
    <div class="chat-sidebar">
      <div class="sidebar-header">
        <el-icon class="back-icon" @click="goBack"><ArrowLeft /></el-icon>
        <h2 class="sidebar-title">消息</h2>
      </div>
      
      <div class="chat-tabs">
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'channel' }"
          @click="activeTab = 'channel'"
        >
          <el-icon><ChatLineSquare /></el-icon>
          <span>频道</span>
        </div>
        <div 
          class="tab-item" 
          :class="{ active: activeTab === 'private' }"
          @click="activeTab = 'private'"
        >
          <el-icon><User /></el-icon>
          <span>私聊</span>
        </div>
      </div>
      
      <div class="chat-list">
        <div v-if="activeTab === 'channel'">
          <div 
            class="chat-item" 
            :class="{ active: selectedChannel?.id === channel.id }"
            v-for="channel in channels" 
            :key="channel.id"
            @click="selectChannel(channel)"
          >
            <div class="chat-avatar channel-avatar" :style="{ backgroundColor: channel.color }">
              <span>{{ channel.icon }}</span>
            </div>
            <div class="chat-info">
              <span class="chat-name">{{ channel.name }}频道</span>
              <span class="chat-last-msg">{{ channel.lastMsg || '暂无消息' }}</span>
            </div>
            <div class="chat-meta">
              <span class="chat-time">{{ channel.lastTime || '' }}</span>
              <el-badge v-if="channel.unread > 0" :value="channel.unread" class="unread-badge" />
            </div>
          </div>
        </div>
        
        <div v-else>
          <div 
            class="chat-item" 
            :class="{ active: selectedUser?.id === user.id }"
            v-for="user in onlineUsers" 
            :key="user.id"
            @click="selectUser(user)"
          >
            <div class="chat-avatar">
              <el-avatar :size="50">
                <el-icon><User /></el-icon>
              </el-avatar>
              <div class="online-indicator" :class="{ online: user.online }"></div>
            </div>
            <div class="chat-info">
              <span class="chat-name">{{ user.nickname || user.username }}</span>
              <span class="chat-last-msg">{{ user.lastMsg || '暂无消息' }}</span>
            </div>
            <div class="chat-meta">
              <span class="chat-time">{{ user.lastTime || '' }}</span>
              <el-badge v-if="user.unread > 0" :value="user.unread" class="unread-badge" />
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="chat-main">
      <template v-if="selectedChannel || selectedUser">
        <div class="chat-header">
          <div class="chat-target">
            <div class="target-avatar" v-if="selectedChannel">
              <div class="channel-avatar" :style="{ backgroundColor: selectedChannel.color }">
                <span>{{ selectedChannel.icon }}</span>
              </div>
            </div>
            <div class="target-avatar" v-else>
              <el-avatar :size="44">
                <el-icon><User /></el-icon>
              </el-avatar>
            </div>
            <div class="target-info">
              <span class="target-name">
                {{ selectedChannel ? selectedChannel.name + '频道' : (selectedUser?.nickname || selectedUser?.username) }}
              </span>
              <span class="target-status" v-if="selectedUser">
                <span class="status-dot" :class="{ online: selectedUser.online }"></span>
                {{ selectedUser?.online ? '在线' : '离线' }}
              </span>
              <span class="target-status" v-else>
                <span class="status-dot online"></span>
                {{ channelMembers }} 人在线
              </span>
            </div>
          </div>
          <div class="header-actions">
            <el-button type="primary" text>
              <el-icon><MoreFilled /></el-icon>
            </el-button>
          </div>
        </div>
        
        <div class="chat-messages" ref="messagesContainer">
          <div class="message-list">
            <div 
              class="message-item" 
              :class="{ own: msg.isOwn }"
              v-for="msg in messages" 
              :key="msg.id"
            >
              <div class="message-avatar">
                <el-avatar :size="40">
                  <el-icon><User /></el-icon>
                </el-avatar>
              </div>
              <div class="message-content">
                <div class="message-header" v-if="!msg.isOwn">
                  <span class="message-sender">{{ msg.senderName }}</span>
                  <span class="message-time">{{ msg.time }}</span>
                </div>
                <div class="message-bubble">
                  {{ msg.content }}
                </div>
                <div class="message-footer" v-if="msg.isOwn">
                  <span class="message-time">{{ msg.time }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="chat-input-area">
          <div class="input-toolbar">
            <el-button type="primary" text>
              <el-icon><Picture /></el-icon>
            </el-button>
            <el-button type="primary" text>
              <el-icon><Emoji /></el-icon>
            </el-button>
          </div>
          <div class="input-box">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="2"
              placeholder="输入消息..."
              resize="none"
              @keyup.enter.exact="sendMessage"
            />
          </div>
          <div class="input-actions">
            <el-button 
              type="primary" 
              :disabled="!inputMessage.trim()"
              @click="sendMessage"
            >
              <el-icon><Promotion /></el-icon>
              发送
            </el-button>
          </div>
        </div>
      </template>
      
      <div v-else class="empty-chat">
        <div class="empty-icon">
          <el-icon><ChatDotRound /></el-icon>
        </div>
        <h3>选择一个聊天对象开始对话</h3>
        <p>在左侧选择频道或好友开始聊天</p>
        <div class="favorability-tip">
          <el-icon><Heart /></el-icon>
          <span>私聊会增加双方的好感度哦！</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'

const router = useRouter()
const userStore = useUserStore()

const identityIconMap = {
  0: '🌍',
  1: '💰',
  2: '🎭',
  3: '🔬',
  4: '📚',
  5: '🎨',
  6: '⚽',
  7: '⭐'
}

const activeTab = ref('channel')
const selectedChannel = ref(null)
const selectedUser = ref(null)
const inputMessage = ref('')
const messages = ref([])
const messagesContainer = ref(null)

const channelMembers = computed(() => {
  return Math.floor(Math.random() * 50) + 10
})

const allChannels = ref([
  { id: 0, name: '世界', icon: '🌍', color: '#667eea', lastMsg: '欢迎来到地球Online！', lastTime: '刚刚', unread: 0, isWorld: true },
  { id: 1, name: '富商', icon: '💰', color: '#FFD700', lastMsg: '大家好，有人一起投资吗？', lastTime: '刚刚', unread: 3 },
  { id: 2, name: '官商', icon: '🎭', color: '#4169E1', lastMsg: '今天天气不错', lastTime: '10分钟前', unread: 0 },
  { id: 3, name: '科学家', icon: '🔬', color: '#32CD32', lastMsg: '最新研究成果分享', lastTime: '1小时前', unread: 5 },
  { id: 4, name: '学生', icon: '📚', color: '#FF69B4', lastMsg: '有人组队学习吗？', lastTime: '30分钟前', unread: 0 },
  { id: 5, name: '艺术家', icon: '🎨', color: '#FF6347', lastMsg: '新作发布，求点评', lastTime: '2小时前', unread: 0 },
  { id: 6, name: '运动员', icon: '⚽', color: '#00CED1', lastMsg: '周末约球吗？', lastTime: '昨天', unread: 1 }
])

const channels = ref([])

const onlineUsers = ref([
  { id: 1, username: 'user1', nickname: '小明', online: true, lastMsg: '好的，明天见', lastTime: '5分钟前', unread: 2 },
  { id: 2, username: 'user2', nickname: '小红', online: true, lastMsg: '任务完成了吗？', lastTime: '15分钟前', unread: 0 },
  { id: 3, username: 'user3', nickname: '小刚', online: false, lastMsg: '谢谢分享', lastTime: '1小时前', unread: 0 },
  { id: 4, username: 'user4', nickname: '小美', online: true, lastMsg: '今天天气真好', lastTime: '30分钟前', unread: 1 }
])

onMounted(() => {
  fetchIdentities()
})

async function fetchIdentities() {
  try {
    const userIdentityId = userStore.user?.identityId
    const userFavorability = userStore.user?.totalFavorability || 0
    
    const response = await api.get('/identity/list')
    if (response.data.code === 200) {
      const identities = response.data.data
      
      const worldChannel = allChannels.value.find(ch => ch.isWorld)
      
      const identityChannels = identities.map((id, index) => {
        const existingChannel = allChannels.value.find(ch => ch.id === id.id)
        return {
          id: id.id,
          name: id.name,
          icon: identityIconMap[id.id] || existingChannel?.icon || '❓',
          color: id.color,
          lastMsg: existingChannel?.lastMsg || '暂无消息',
          lastTime: existingChannel?.lastTime || '',
          unread: Math.floor(Math.random() * 5),
          requiresFavorability: id.id === 7 ? 30 : 0
        }
      })
      
      let availableChannels = []
      
      if (worldChannel) {
        availableChannels.push(worldChannel)
      }
      
      if (userIdentityId) {
        const userChannel = identityChannels.find(ch => ch.id === userIdentityId)
        if (userChannel) {
          availableChannels.push(userChannel)
        }
      }
      
      if (userFavorability >= 30) {
        const advancedChannel = {
          id: 7,
          name: '精英',
          icon: '⭐',
          color: '#FFD700',
          lastMsg: '欢迎加入精英频道！',
          lastTime: '刚刚',
          unread: 0,
          isElite: true
        }
        availableChannels.push(advancedChannel)
      }
      
      channels.value = availableChannels
      
      if (channels.value.length > 0) {
        selectedChannel.value = channels.value[0]
        loadMessages()
      }
    }
  } catch (error) {
    console.error('获取身份列表失败')
    const userIdentityId = userStore.user?.identityId
    const userFavorability = userStore.user?.totalFavorability || 0
    
    let availableChannels = []
    
    const worldChannel = allChannels.value.find(ch => ch.isWorld)
    if (worldChannel) {
      availableChannels.push(worldChannel)
    }
    
    if (userIdentityId) {
      const userChannel = allChannels.value.find(ch => ch.id === userIdentityId)
      if (userChannel) {
        availableChannels.push(userChannel)
      }
    }
    
    if (userFavorability >= 30) {
      const advancedChannel = {
        id: 7,
        name: '精英',
        icon: '⭐',
        color: '#FFD700',
        lastMsg: '欢迎加入精英频道！',
        lastTime: '刚刚',
        unread: 0,
        isElite: true
      }
      availableChannels.push(advancedChannel)
    }
    
    channels.value = availableChannels
    
    if (channels.value.length > 0) {
      selectedChannel.value = channels.value[0]
      loadMessages()
    }
  }
}

function selectChannel(channel) {
  selectedChannel.value = channel
  selectedUser.value = null
  channel.unread = 0
  loadMessages()
}

function selectUser(user) {
  selectedUser.value = user
  selectedChannel.value = null
  user.unread = 0
  loadMessages()
}

function loadMessages() {
  messages.value = [
    { id: 1, content: '大家好！', senderName: '小明', time: '10:00', isOwn: false },
    { id: 2, content: '你好！今天有什么任务吗？', senderName: '小红', time: '10:05', isOwn: false },
    { id: 3, content: '我抽了一个简单的任务，正准备完成呢', time: '10:08', isOwn: true },
    { id: 4, content: '加油！完成后可以获得好感度奖励', senderName: '小刚', time: '10:10', isOwn: false },
    { id: 5, content: '谢谢大家鼓励！一起加油吧 💪', time: '10:12', isOwn: true }
  ]
  
  nextTick(() => {
    scrollToBottom()
  })
}

async function sendMessage() {
  if (!inputMessage.value.trim()) return
  
  const newMessage = {
    id: Date.now(),
    content: inputMessage.value.trim(),
    time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
    isOwn: true
  }
  
  messages.value.push(newMessage)
  
  try {
    if (selectedUser.value) {
      await api.post('/chat/private', {
        fromUserId: userStore.user.id,
        toUserId: selectedUser.value.id,
        content: inputMessage.value.trim()
      })
    } else if (selectedChannel.value) {
      await api.post('/chat/channel', {
        fromUserId: userStore.user.id,
        channelId: selectedChannel.value.id,
        content: inputMessage.value.trim()
      })
    }
  } catch (error) {
    console.error('发送消息失败')
  }
  
  inputMessage.value = ''
  
  nextTick(() => {
    scrollToBottom()
  })
  
  setTimeout(() => {
    const replyMessages = [
      '收到！',
      '好的，我知道了',
      '一起加油！',
      '太棒了！',
      '同意你的看法'
    ]
    const randomReply = replyMessages[Math.floor(Math.random() * replyMessages.length)]
    
    messages.value.push({
      id: Date.now(),
      content: randomReply,
      senderName: selectedUser.value?.nickname || '群友',
      time: new Date().toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' }),
      isOwn: false
    })
    
    nextTick(() => {
      scrollToBottom()
    })
  }, 1000)
}

function scrollToBottom() {
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
  }
}

function goBack() {
  router.push('/game')
}
</script>

<style scoped lang="scss">
.chat-container {
  display: flex;
  width: 100%;
  height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.chat-sidebar {
  width: 320px;
  background: white;
  border-right: 1px solid #e0e0e0;
  display: flex;
  flex-direction: column;
  
  .sidebar-header {
    padding: 20px;
    border-bottom: 1px solid #e0e0e0;
    display: flex;
    align-items: center;
    gap: 16px;
    
    .back-icon {
      font-size: 24px;
      color: #666;
      cursor: pointer;
      transition: color 0.3s ease;
      
      &:hover {
        color: #667eea;
      }
    }
    
    .sidebar-title {
      font-size: 20px;
      font-weight: 700;
      color: #333;
    }
  }
  
  .chat-tabs {
    display: flex;
    padding: 10px 20px;
    border-bottom: 1px solid #e0e0e0;
    
    .tab-item {
      flex: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 8px;
      padding: 10px;
      border-radius: 10px;
      cursor: pointer;
      color: #666;
      transition: all 0.3s ease;
      
      &:hover {
        background: #f5f7fa;
      }
      
      &.active {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        color: white;
      }
    }
  }
  
  .chat-list {
    flex: 1;
    overflow-y: auto;
    padding: 10px;
    
    .chat-item {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 14px;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s ease;
      margin-bottom: 8px;
      
      &:hover {
        background: #f5f7fa;
      }
      
      &.active {
        background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
        border: 1px solid rgba(102, 126, 234, 0.3);
      }
      
      .chat-avatar {
        position: relative;
        
        .channel-avatar {
          width: 50px;
          height: 50px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 24px;
        }
        
        .online-indicator {
          position: absolute;
          bottom: 2px;
          right: 2px;
          width: 12px;
          height: 12px;
          border-radius: 50%;
          background: #ccc;
          border: 2px solid white;
          
          &.online {
            background: #67c23a;
          }
        }
      }
      
      .chat-info {
        flex: 1;
        min-width: 0;
        
        .chat-name {
          display: block;
          font-size: 15px;
          font-weight: 600;
          color: #333;
          margin-bottom: 4px;
        }
        
        .chat-last-msg {
          display: block;
          font-size: 13px;
          color: #999;
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }
      }
      
      .chat-meta {
        display: flex;
        flex-direction: column;
        align-items: flex-end;
        gap: 8px;
        
        .chat-time {
          font-size: 12px;
          color: #bbb;
        }
      }
    }
  }
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fafbfc;
}

.chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 30px;
  background: white;
  border-bottom: 1px solid #e0e0e0;
  
  .chat-target {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .target-avatar {
      .channel-avatar {
        width: 44px;
        height: 44px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
      }
    }
    
    .target-info {
      display: flex;
      flex-direction: column;
      
      .target-name {
        font-size: 18px;
        font-weight: 700;
        color: #333;
        margin-bottom: 2px;
      }
      
      .target-status {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 13px;
        color: #999;
        
        .status-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background: #ccc;
          
          &.online {
            background: #67c23a;
          }
        }
      }
    }
  }
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 30px;
  
  .message-list {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .message-item {
    display: flex;
    gap: 12px;
    
    &.own {
      flex-direction: row-reverse;
    }
    
    .message-content {
      max-width: 60%;
      
      .message-header {
        display: flex;
        align-items: baseline;
        gap: 12px;
        margin-bottom: 6px;
        
        .message-sender {
          font-size: 13px;
          font-weight: 600;
          color: #667eea;
        }
        
        .message-time {
          font-size: 12px;
          color: #bbb;
        }
      }
      
      .message-bubble {
        padding: 14px 18px;
        background: white;
        border-radius: 18px;
        border-top-left-radius: 4px;
        box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
        font-size: 15px;
        line-height: 1.6;
        color: #333;
      }
      
      .message-footer {
        display: flex;
        justify-content: flex-end;
        margin-top: 6px;
        
        .message-time {
          font-size: 12px;
          color: #bbb;
        }
      }
    }
    
    &.own {
      .message-content {
        .message-bubble {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          color: white;
          border-top-left-radius: 18px;
          border-top-right-radius: 4px;
        }
      }
    }
  }
}

.chat-input-area {
  background: white;
  border-top: 1px solid #e0e0e0;
  padding: 16px 30px;
  
  .input-toolbar {
    display: flex;
    gap: 8px;
    margin-bottom: 12px;
  }
  
  .input-box {
    margin-bottom: 12px;
    
    :deep(.el-textarea__inner) {
      border-radius: 12px;
      padding: 12px 16px;
      font-size: 15px;
      resize: none;
      border-color: #e0e0e0;
      
      &:focus {
        border-color: #667eea;
      }
    }
  }
  
  .input-actions {
    display: flex;
    justify-content: flex-end;
  }
}

.empty-chat {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
  
  .empty-icon {
    width: 120px;
    height: 120px;
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 24px;
    
    .el-icon {
      font-size: 56px;
      color: #667eea;
    }
  }
  
  h3 {
    font-size: 22px;
    color: #333;
    margin-bottom: 12px;
  }
  
  p {
    font-size: 15px;
    margin-bottom: 30px;
  }
  
  .favorability-tip {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 12px 24px;
    background: linear-gradient(135deg, rgba(255, 107, 107, 0.1) 0%, rgba(255, 193, 7, 0.1) 100%);
    border-radius: 25px;
    
    .el-icon {
      font-size: 20px;
      color: #ff6b6b;
    }
    
    span {
      color: #ff6b6b;
      font-weight: 500;
    }
  }
}
</style>
