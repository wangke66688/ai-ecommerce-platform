<template>
  <view class="page">
    <!-- 顶部 tab -->
    <view class="tabs">
      <view
        class="tab"
        :class="{ active: currentTab === 'seckill' }"
        @click="switchTab('seckill')"
      >抢购优惠券</view>
      <view
        class="tab"
        :class="{ active: currentTab === 'mine' }"
        @click="switchTab('mine')"
      >我的优惠券</view>
    </view>

    <!-- ========== 抢购优惠券 ========== -->
    <block v-if="currentTab === 'seckill'">
      <view v-if="loading" class="tip">加载中...</view>
      <view v-else-if="coupons.length === 0" class="empty">
        <view class="empty-icon">🎫</view>
        <view class="empty-text">暂无优惠券</view>
      </view>
      <view v-else class="coupon-list">
        <view
          v-for="item in coupons"
          :key="item.id"
          class="coupon-card"
          :class="{ disabled: item.stock <= 0 }"
        >
          <view class="coupon-left">
            <view class="coupon-amount">
              <text class="symbol">¥</text>
              <text class="num">{{ item.discount }}</text>
            </view>
            <view class="coupon-cond">
              {{ item.threshold > 0 ? '满' + item.threshold + '可用' : '无门槛' }}
            </view>
          </view>
          <view class="coupon-mid">
            <view class="coupon-name">{{ item.name }}</view>
            <view class="coupon-time">{{ formatTime(item.startTime) }} ~ {{ formatTime(item.endTime) }}</view>
            <view class="coupon-stock">剩余 {{ item.stock }} 张</view>
          </view>
          <view class="coupon-right">
            <view
              class="btn-seckill"
              :class="{ disabled: item.stock <= 0 }"
              @click="handleSeckill(item)"
            >{{ item.stock > 0 ? '立即抢' : '已抢光' }}</view>
          </view>
        </view>
      </view>
    </block>

    <!-- ========== 我的优惠券 ========== -->
    <block v-else>
      <!-- 未登录 -->
      <view v-if="!isLogin" class="empty">
        <view class="empty-icon">🔒</view>
        <view class="empty-text">登录后查看我的优惠券</view>
        <view class="empty-btn" @click="goLogin">去登录</view>
      </view>
      
      <!-- 加载中 -->
      <view v-else-if="myLoading" class="tip">加载中...</view>
      
      <!-- 没领过 -->
      <view v-else-if="myCoupons.length === 0" class="empty">
        <view class="empty-icon">🎫</view>
        <view class="empty-text">还没有领取优惠券</view>
      </view>
      
      <!-- 我的券列表 -->
      <view v-else class="coupon-list">
        <view
          v-for="item in myCoupons"
          :key="item.couponId"
          class="coupon-card"
          :class="{ disabled: item.status !== 0 }"
        >
          <view class="coupon-left">
            <view class="coupon-amount">
              <text class="symbol">¥</text>
              <text class="num">{{ item.discount }}</text>
            </view>
            <view class="coupon-cond">
              {{ item.threshold > 0 ? '满' + item.threshold + '可用' : '无门槛' }}
            </view>
          </view>
          <view class="coupon-mid">
            <view class="coupon-name">{{ item.name }}</view>
            <view class="coupon-time" v-if="item.expireTime">
              有效期至 {{ formatTime(item.expireTime) }}
            </view>
          </view>
          <view class="coupon-right">
            <view class="coupon-status" :class="statusClass(item.status)">
              {{ statusText(item.status) }}
            </view>
          </view>
        </view>
      </view>
    </block>
  </view>
</template>

<script>
import { getCouponList, seckillCoupon, getMyCoupons } from '../../common/api'
import { store } from '../../common/store'

export default {
  data() {
    return {
      currentTab: 'seckill',
      isLogin: false,
      
      // 抢购相关
      coupons: [],
      loading: false,
      
      // 我的券相关
      myCoupons: [],
      myLoading: false
    }
  },
  onShow() {
    // 每次进页面刷新一下登录状态
    this.isLogin = store.isLogin
    
    if (this.currentTab === 'seckill') {
      this.loadCoupons()
    } else {
      this.loadMyCoupons()
    }
  },
  methods: {
    switchTab(tab) {
      if (this.currentTab === tab) return
      this.currentTab = tab
      if (tab === 'seckill') {
        this.loadCoupons()
      } else {
        this.loadMyCoupons()
      }
    },

    // 拉可抢的券
    async loadCoupons() {
      this.loading = true
      try {
        const res = await getCouponList()
        this.coupons = res.data || []
      } catch (e) {
        this.coupons = []
      } finally {
        this.loading = false
      }
    },

    // ⭐ 拉我的券
    async loadMyCoupons() {
      if (!store.isLogin) {
        this.isLogin = false
        this.myCoupons = []
        return
      }
      this.isLogin = true
      this.myLoading = true
      try {
        const res = await getMyCoupons()
        this.myCoupons = res.data || []
      } catch (e) {
        this.myCoupons = []
      } finally {
        this.myLoading = false
      }
    },

    // 抢券
    async handleSeckill(item) {
      if (item.stock <= 0) {
        return uni.showToast({ title: '已抢光', icon: 'none' })
      }
      if (!store.isLogin) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        setTimeout(() => {
          uni.navigateTo({ url: '/pages/login/login' })
        }, 800)
        return
      }
      try {
        await seckillCoupon(item.id)
        uni.showToast({ title: '抢券成功', icon: 'success' })
        this.loadCoupons()
      } catch (e) {}
    },

    // 状态文本
    statusText(status) {
      if (status === 0) return '未使用'
      if (status === 1) return '已使用'
      if (status === 2) return '已过期'
      return '未知'
    },
    
    // 状态样式类
    statusClass(status) {
      if (status === 0) return 'unused'
      if (status === 1) return 'used'
      if (status === 2) return 'expired'
      return ''
    },

    // 时间格式化
    formatTime(t) {
      if (!t) return ''
      return t.replace('T', ' ').substring(0, 16)
    },

    goLogin() {
      uni.navigateTo({ url: '/pages/login/login' })
    }
  }
}
</script>

<style scoped>
/* ===== 页面与 Tab ===== */
.page { padding: 20rpx; min-height: 100vh; background: #f5f5f5; }
.tabs {
  display: flex; background: #fff; border-radius: 16rpx;
  margin-bottom: 20rpx; overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.tab {
  flex: 1; text-align: center; padding: 28rpx 0;
  font-size: 30rpx; color: #666; position: relative; transition: all 0.2s;
}
.tab.active { color: #ff5000; font-weight: 600; }
.tab.active::after {
  content: ''; position: absolute; left: 50%; bottom: 8rpx;
  transform: translateX(-50%); width: 60rpx; height: 6rpx;
  background: #ff5000; border-radius: 3rpx;
}

/* ===== 空状态 / 加载中 ===== */
.empty {
  display: flex; flex-direction: column; align-items: center; padding-top: 200rpx;
}
.empty-icon { font-size: 120rpx; margin-bottom: 30rpx; }
.empty-text { font-size: 28rpx; color: #999; margin-bottom: 40rpx; }
.empty-btn {
  padding: 20rpx 80rpx; background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff; border-radius: 44rpx; font-size: 30rpx;
}
.tip { text-align: center; padding: 100rpx 0; color: #999; font-size: 26rpx; }

/* ===== 券卡片通用 ===== */
.coupon-card {
  display: flex; align-items: center; background: #fff; border-radius: 16rpx;
  padding: 28rpx 24rpx; margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}
.coupon-card.disabled { opacity: 0.6; }
.coupon-left {
  width: 160rpx; flex-shrink: 0; text-align: center;
  border-right: 2rpx dashed #f0f0f0; padding-right: 20rpx;
}
.coupon-amount {
  color: #ff4400; font-weight: bold; display: flex; align-items: baseline; justify-content: center;
}
.coupon-amount .symbol { font-size: 26rpx; }
.coupon-amount .num { font-size: 56rpx; line-height: 1; }
.coupon-cond { font-size: 22rpx; color: #999; margin-top: 8rpx; }
.coupon-mid { flex: 1; min-width: 0; padding: 0 20rpx; }
.coupon-name {
  font-size: 30rpx; color: #222; font-weight: 600;
  overflow: hidden; text-overflow: ellipsis; white-space: nowrap;
}
.coupon-time { font-size: 22rpx; color: #999; margin-top: 10rpx; }
.coupon-stock { font-size: 22rpx; color: #ff4400; margin-top: 8rpx; }
.coupon-right { flex-shrink: 0; }
.btn-seckill {
  padding: 16rpx 36rpx; background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff; border-radius: 40rpx; font-size: 26rpx; font-weight: 500;
}
.btn-seckill.disabled { background: #ccc; }

/* ⭐ 我的券状态标签 */
.coupon-status { padding: 10rpx 24rpx; border-radius: 30rpx; font-size: 24rpx; font-weight: 500;}
.coupon-status.unused { background: #fff2eb; color: #ff5000; }
.coupon-status.used { background: #f0f0f0; color: #999; }
.coupon-status.expired { background: #f0f0f0; color: #999; }
</style>