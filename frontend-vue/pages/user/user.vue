<template>
  <view class="page">
    <!-- 未登录：显示提示 -->
    <view v-if="!isLogin" class="login-tip">
      <view class="login-icon">🔒</view>
      <view class="login-text">登录后查看个人信息</view>
      <view class="login-btn" @click="goLogin">立即登录</view>
    </view>

    <!-- 已登录：显示用户信息 -->
    <view v-else class="form">
      <view class="row">
        <text class="label">用户ID</text>
        <input v-model="form.id" class="input" disabled />
      </view>
      <view class="row">
        <text class="label">用户名</text>
        <input v-model="form.nickName" class="input" placeholder="请输入用户名" />
      </view>
      <view class="row">
        <text class="label">手机号</text>
        <input v-model="form.phone" class="input" placeholder="请输入手机号" />
      </view>
      <view class="row">
        <text class="label">密码</text>
        <input v-model="form.password" class="input" password placeholder="不修改请留空" />
      </view>
      <view class="row">
        <text class="label">头像URL</text>
        <input v-model="form.icon" class="input" placeholder="请输入头像URL" />
      </view>

      <button class="btn-primary" @click="handleUpdate">保存修改</button>
      <button class="btn-logout" @click="handleLogout">退出登录</button>
    </view>
  </view>
</template>

<script>
import { getUserMsg, updateUser, logout } from '../../common/api'
import { store } from '../../common/store'

export default {
  data() {
    return {
      isLogin: false,     // ⭐ 新增：控制"未登录/已登录"显示
      form: { id: '', nickName: '', phone: '', password: '', icon: '' }
    }
  },
  onShow() {
    // ⭐ 未登录：留在本页显示"请登录"，不跳转
    if (!store.isLogin) {
      this.isLogin = false
      return
    }
    this.isLogin = true
    this.loadUser()
  },
  methods: {
    async loadUser() {
      try {
        const res = await getUserMsg()
        const u = res.data
        this.form = {
          id: u.id,
          nickName: u.nickName || '',
          phone: u.phone || '',
          password: '',
          icon: u.icon || ''
        }
      } catch (e) {}
    },
    async handleUpdate() {
      try {
        const res = await updateUser(
          this.form.phone,
          this.form.nickName,
          this.form.password,
          this.form.icon
        )
        store.setUserInfo(res.data)
        uni.showToast({ title: '修改成功', icon: 'success' })
        this.form.password = ''
      } catch (e) {}
    },
    async handleLogout() {
      try { await logout() } catch (e) {}
      store.clear()
      uni.showToast({ title: '已退出', icon: 'success' })
      // ⭐ 退出后不跳登录页，直接切回"未登录"状态
      this.isLogin = false
    },
    goLogin() {
      // ⭐ 用户主动点"立即登录"才跳登录页
      uni.navigateTo({ url: '/pages/login/login' })
    }
  }
}
</script>

<style scoped>
.page { padding: 30rpx; min-height: 100vh; background: #f5f5f5; }

/* 未登录提示 */
.login-tip {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}
.login-icon { font-size: 100rpx; margin-bottom: 30rpx; }
.login-text { font-size: 30rpx; color: #666; margin-bottom: 40rpx; }
.login-btn {
  padding: 20rpx 80rpx;
  background: linear-gradient(135deg, #ff8c42 0%, #ff5000 100%);
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
}

/* 已登录表单 */
.form { background: #fff; border-radius: 12rpx; padding: 20rpx; }
.row {
  display: flex; align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}
.label { width: 160rpx; color: #666; font-size: 28rpx; }
.input { flex: 1; font-size: 28rpx; }
.btn-primary {
  margin-top: 40rpx;
  background: linear-gradient(135deg, #ff8c42 0%, #ff5000 100%);
  color: #fff;
  border-radius: 44rpx;
  height: 88rpx; line-height: 88rpx;
  font-size: 30rpx;
  border: none;
}
.btn-primary::after { border: none; }
.btn-logout {
  margin-top: 20rpx;
  background: #fff; color: #ff5000;
  border: 1rpx solid #ff5000;
  border-radius: 44rpx;
  height: 88rpx; line-height: 88rpx;
  font-size: 30rpx;
}
</style>