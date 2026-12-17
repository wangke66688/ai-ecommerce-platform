<template>
  <view class="chat-container">
    <!-- 聊天记录区 -->
    <scroll-view scroll-y class="chat-list" :scroll-into-view="scrollToId">
      <view v-for="(msg, index) in messages" :key="index" :id="'msg-' + index" class="message-row" :class="msg.role">
        <view class="avatar">{{ msg.role === 'user' ? '我' : 'AI' }}</view>
        
        <!-- ⭐ 普通文本气泡 -->
        <view v-if="msg.type !== 'order_card'" class="bubble" v-html="formatText(msg.content)"></view>
        
        <!-- ⭐ 订单卡片气泡 (当后端返回 order_data 时渲染) -->
        <view v-else class="bubble order-bubble">
          <view v-for="(order, oIdx) in msg.data" :key="oIdx" class="order-card">
            
            <view class="order-header">
              <text class="order-id">订单号：{{ order.orderId }}</text>
              <text class="order-price">¥{{ order.totalAmount }}</text>
            </view>
            
            <view class="order-items">
              <view v-for="(item, iIdx) in order.items" :key="iIdx" class="order-item">
                <text class="item-name">{{ item.productName }}</text>
                <text class="item-spec">({{ item.specName }})</text>
                <text class="item-qty">x{{ item.quantity }}</text>
              </view>
            </view>
            
            <view class="order-footer">
              <text class="order-time">{{ order.createTime }}</text>
            </view>
            
          </view>
          <!-- 卡片底部的提示语 -->
          <view class="card-tip">请问您想了解哪一笔订单的详情呢？</view>
        </view>

      </view>
      
      <!-- 正在输入提示 -->
      <view v-if="isTyping" class="message-row ai">
        <view class="avatar">AI</view>
        <view class="bubble">正在思考中...</view>
      </view>
      <view style="height: 120rpx;"></view>
    </scroll-view>

    <!-- 底部输入框 -->
    <view class="input-area">
      <input 
        v-model="inputText" 
        class="chat-input" 
        placeholder="请输入您的问题..." 
        confirm-type="send"
        :adjust-position="true"
        @confirm="sendMessage"
      />
      <view class="send-btn" @click="sendMessage">发送</view>
    </view>
  </view>
</template>

<script>
import { store } from '../../common/store'

export default {
  data() {
    return {
      messages: [
        { role: 'ai', content: '您好！我是您的智能客服助手，有什么可以帮您的吗？您可以问我关于商品或订单的问题。' }
      ],
      inputText: '',
      isTyping: false,
      scrollToId: '',
      userId: ''
    }
  },
  onLoad() {
    let uid = uni.getStorageSync('ai_user_id')
    if (!uid) {
      uid = 'user_' + new Date().getTime()
      uni.setStorageSync('ai_user_id', uid)
    }
    this.userId = uid
  },
  methods: {
    async sendMessage() {
      const text = this.inputText.trim()
      if (!text || this.isTyping) return

      this.messages.push({ role: 'user', content: text })
      this.inputText = ''
      this.scrollToBottom()

      this.isTyping = true
      this.scrollToBottom()

      try {
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://127.0.0.1:8000/api/chat',
            method: 'POST',
            timeout: 60000,
            data: {
              user_id: this.userId,
              message: text,
              token: store.token || ''
            },
            success: (r) => resolve(r.data),
            fail: (err) => reject(err)
          })
        })

        this.isTyping = false
        this.handleResponse(res)

      } catch (e) {
        this.isTyping = false
        this.messages.push({ role: 'ai', content: '网络异常，请稍后再试。' })
        this.scrollToBottom()
      }
    },

    // ⭐ 新增：处理恢复中断的接口
    async resumeGraph(decision) {
      this.isTyping = true
      this.scrollToBottom()
      try {
        const res = await new Promise((resolve, reject) => {
          uni.request({
            url: 'http://127.0.0.1:8000/api/resume',
            method: 'POST',
            timeout: 60000,
            data: {
              user_id: this.userId,
              decision: decision // "yes" 或 "no"
            },
            success: (r) => resolve(r.data),
            fail: (err) => reject(err)
          })
        })
        this.isTyping = false
        this.handleResponse(res)
      } catch (e) {
        this.isTyping = false
        this.messages.push({ role: 'ai', content: '网络异常，请稍后再试。' })
        this.scrollToBottom()
      }
    },

    // ⭐ 新增：统一处理后端返回的数据（包含拦截弹窗逻辑）
    handleResponse(res) {
      if (res.code === 200) {
        // 判断是否是要求人工介入的信号
        if (res.type === 'interrupt') {
          const interruptData = res.interrupt_data;
          
          // 前端弹出系统原生弹窗
          uni.showModal({
            title: '操作确认',
            content: interruptData.tip,
            confirmText: '确认',
            cancelText: '取消',
            success: (modalRes) => {
              if (modalRes.confirm) {
                this.resumeGraph("yes");
              } else {
                this.resumeGraph("no");
              }
            }
          });
          
        } else {
          // 正常文本或卡片逻辑
          if (res.order_data && res.order_data.orders && res.order_data.orders.length > 0) {
            this.messages.push({ 
              role: 'ai', 
              type: 'order_card', 
              data: res.order_data.orders 
            })
          } else {
            this.messages.push({ role: 'ai', content: res.reply })
          }
        }
      } else {
        this.messages.push({ role: 'ai', content: '抱歉，系统出错了：' + (res.msg || '未知错误') })
      }
      this.scrollToBottom()
    },
    
    scrollToBottom() {
      this.$nextTick(() => {
        this.scrollToId = 'msg-' + (this.messages.length - 1)
      })
    },
    
    // 处理文本中的换行符
    formatText(text) {
      if (!text) return ''
      return text.replace(/\n/g, '<br/>')
    }
  }
}
</script>

<style scoped>
/* 样式保持你的原样，无需修改 */
.chat-container {
  height: calc(100vh - 44px - 50px); 
  display: flex;
  flex-direction: column;
  background: #f5f5f5;
}

.chat-list {
  flex: 1;
  height: 0; 
  padding: 20rpx;
  box-sizing: border-box;
  overflow-y: auto;
}

.message-row {
  display: flex;
  margin-bottom: 30rpx;
  align-items: flex-start;
}
.message-row.user {
  flex-direction: row-reverse;
}

.avatar {
  width: 70rpx;
  height: 70rpx;
  border-radius: 50%;
  text-align: center;
  line-height: 70rpx;
  font-size: 24rpx;
  color: #fff;
  flex-shrink: 0;
}
.message-row.ai .avatar { background: #ff5000; margin-right: 16rpx; }
.message-row.user .avatar { background: #333; margin-left: 16rpx; }

.bubble {
  max-width: 75%;
  padding: 20rpx 24rpx;
  border-radius: 16rpx;
  font-size: 28rpx;
  line-height: 1.5;
  word-break: break-all;
}
.message-row.ai .bubble {
  background: #fff;
  color: #333;
  border-top-left-radius: 4rpx;
  box-shadow: 0 2rpx 8rpx rgba(0,0,0,0.05);
}
.message-row.user .bubble {
  background: #ff8c42;
  color: #fff;
  border-top-right-radius: 4rpx;
}

/* ================= 订单卡片专属样式 ================= */
.order-bubble {
  background: transparent !important;
  box-shadow: none !important;
  padding: 0 !important;
  max-width: 85% !important;
}

.order-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 16rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1rpx solid #f0f0f0;
  padding-bottom: 16rpx;
  margin-bottom: 16rpx;
}
.order-id { font-size: 24rpx; color: #999; }
.order-price { font-size: 30rpx; color: #ff5000; font-weight: bold; }

.order-items {
  margin-bottom: 16rpx;
}
.order-item {
  display: flex;
  align-items: center;
  margin-bottom: 10rpx;
  font-size: 28rpx;
}
.item-name { color: #333; font-weight: 500; margin-right: 8rpx; }
.item-spec { color: #999; font-size: 24rpx; flex: 1; }
.item-qty { color: #333; font-weight: bold; }

.order-footer {
  text-align: right;
  border-top: 1rpx dashed #f0f0f0;
  padding-top: 12rpx;
}
.order-time { font-size: 22rpx; color: #999; }

.card-tip {
  font-size: 24rpx;
  color: #666;
  margin-top: 10rpx;
  margin-left: 10rpx;
}

/* ================= 底部输入区 ================= */
.input-area {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
  background: #fff;
  box-shadow: 0 -2rpx 10rpx rgba(0,0,0,0.05);
  z-index: 10;
  padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
}
.chat-input {
  flex: 1;
  height: 72rpx;
  background: #f5f5f5;
  border-radius: 36rpx;
  padding: 0 30rpx;
  font-size: 28rpx;
}
.send-btn {
  width: 120rpx;
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff;
  border-radius: 36rpx;
  margin-left: 20rpx;
  font-size: 28rpx;
}
</style>