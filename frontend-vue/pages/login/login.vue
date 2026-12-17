<template>
  <view class="page">
    <view class="tabs">
      <view :class="['tab', { active: tab === 'code' }]" @click="tab = 'code'">验证码登录</view>
      <view :class="['tab', { active: tab === 'pwd' }]" @click="tab = 'pwd'">密码登录</view>
      <view :class="['tab', { active: tab === 'reg' }]" @click="tab = 'reg'">注册</view>
    </view>

    <!-- 验证码登录 -->
    <view v-if="tab === 'code'" class="form">
      <input v-model="phone" class="input" placeholder="请输入手机号" />
      <view class="code-row">
        <input v-model="code" class="input" placeholder="请输入验证码" />
        <button class="btn-code" :disabled="countdown > 0" @click="handleSendCode">
          {{ countdown > 0 ? countdown + 's' : '发送验证码' }}
        </button>
      </view>
      <button class="btn-primary" @click="handleCodeLogin">登录</button>
    </view>

    <!-- 密码登录 -->
    <view v-if="tab === 'pwd'" class="form">
      <input v-model="nickName" class="input" placeholder="请输入用户名" />
      <input v-model="password" class="input" password placeholder="请输入密码" />
      <button class="btn-primary" @click="handlePwdLogin">登录</button>
    </view>

    <!-- 注册 -->
    <view v-if="tab === 'reg'" class="form">
      <input v-model="regNickName" class="input" placeholder="请输入用户名" />
      <input v-model="regPassword" class="input" password placeholder="4-32位字母数字下划线" />
      <button class="btn-primary" @click="handleRegister">注册</button>
    </view>
  </view>
</template>

<script>
import { sendCode, loginByCode, loginByNickName, createUser } from '../../common/api'
import { store } from '../../common/store'

export default {
  data() {
    return {
      tab: 'code',
      phone: '', code: '', countdown: 0,
      nickName: '', password: '',
      regNickName: '', regPassword: ''
    }
  },
  methods: {
    async handleSendCode() {
      if (!this.phone) return uni.showToast({ title: '请输入手机号', icon: 'none' })
      try {
        await sendCode(this.phone)
        uni.showToast({ title: '验证码已发送', icon: 'success' })
        this.countdown = 60
        const timer = setInterval(() => {
          this.countdown--
          if (this.countdown <= 0) clearInterval(timer)
        }, 1000)
      } catch (e) {
        console.log('=== 发送验证码失败 ===', JSON.stringify(e))
      }
    },

    async handleCodeLogin() {
      if (!this.phone || !this.code) return uni.showToast({ title: '请填写完整', icon: 'none' })
      try {
        const res = await loginByCode(this.phone, this.code)
        // ⭐⭐⭐ 加日志
        console.log('========== 登录响应 ==========')
        console.log('完整 res =', JSON.stringify(res))
        console.log('res.data =', res.data, '| 类型 =', typeof res.data)
        // ⭐⭐⭐
        
        store.setToken(res.data)
        uni.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 800)
      } catch (e) {
        // ⭐⭐⭐ 加日志
        console.log('========== 登录失败 ==========')
        console.log('错误 =', JSON.stringify(e))
        // ⭐⭐⭐
      }
    },

    async handlePwdLogin() {
      if (!this.nickName || !this.password) return uni.showToast({ title: '请填写完整', icon: 'none' })
      try {
        const res = await loginByNickName(this.nickName, this.password)
        // ⭐⭐⭐ 加日志
        console.log('========== 登录响应 ==========')
        console.log('完整 res =', JSON.stringify(res))
        console.log('res.data =', res.data, '| 类型 =', typeof res.data)
        // ⭐⭐⭐
        
        store.setToken(res.data)
        uni.showToast({ title: '登录成功', icon: 'success' })
        setTimeout(() => uni.navigateBack(), 800)
      } catch (e) {
        // ⭐⭐⭐ 加日志
        console.log('========== 登录失败 ==========')
        console.log('错误 =', JSON.stringify(e))
        // ⭐⭐⭐
      }
    },

    async handleRegister() {
      if (!this.regNickName || !this.regPassword) return uni.showToast({ title: '请填写完整', icon: 'none' })
      try {
        await createUser(this.regNickName, this.regPassword)
        uni.showToast({ title: '注册成功', icon: 'success' })
        this.tab = 'pwd'
        this.nickName = this.regNickName
      } catch (e) {
        console.log('=== 注册失败 ===', JSON.stringify(e))
      }
    }
  }
}
</script>

<style scoped>
.page { padding: 40rpx; }
.tabs { display: flex; margin-bottom: 40rpx; }
.tab { flex: 1; text-align: center; padding: 20rpx 0; font-size: 28rpx; color: #666; border-bottom: 4rpx solid transparent; }
.tab.active { color: #ff5000; border-bottom-color: #ff5000; }
.form { display: flex; flex-direction: column; }
.input {
  height: 88rpx;
  border: 1rpx solid #ddd;
  border-radius: 8rpx;
  padding: 0 24rpx;
  margin-bottom: 24rpx;
  font-size: 28rpx;
}
.code-row { display: flex; align-items: center; }
.code-row .input { flex: 1; margin-right: 16rpx; }
.btn-code {
  width: 220rpx;
  height: 88rpx;
  line-height: 88rpx;
  font-size: 26rpx;
  background: #fff;
  color: #ff5000;
  border: 1rpx solid #ff5000;
  border-radius: 8rpx;
  padding: 0;
}
.btn-primary {
  height: 88rpx;
  line-height: 88rpx;
  background: #ff5000;
  color: #fff;
  border-radius: 8rpx;
  font-size: 30rpx;
  margin-top: 20rpx;
}
</style>