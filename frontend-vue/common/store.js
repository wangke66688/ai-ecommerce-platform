import { reactive } from 'vue'

export const store = reactive({
  token: uni.getStorageSync('token') || '',
  userInfo: uni.getStorageSync('userInfo') || null,

  get isLogin() {
    return !!this.token
  },

  setToken(t) {
    this.token = t
    uni.setStorageSync('token', t)
  },

  setUserInfo(info) {
    this.userInfo = info
    uni.setStorageSync('userInfo', info)
  },

  clear() {
    this.token = ''
    this.userInfo = null
    uni.removeStorageSync('token')
    uni.removeStorageSync('userInfo')
  }
})