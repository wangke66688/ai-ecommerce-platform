<template>
  <view class="page">
    <!-- 未登录 -->
    <view v-if="!isLogin" class="empty">
      <view class="empty-icon">🔒</view>
      <view class="empty-text">登录后查看订单</view>
      <view class="empty-btn" @click="goLogin">去登录</view>
    </view>

    <!-- 无订单 -->
    <view v-else-if="orders.length === 0" class="empty">
      <view class="empty-icon">📦</view>
      <view class="empty-text">还没有订单</view>
      <view class="empty-btn" @click="goShopping">去逛逛</view>
    </view>

    <!-- 订单列表 -->
    <view v-else class="order-list">
      <view v-for="order in orders" :key="order.id" class="order-card">
        <!-- 订单头 -->
        <view class="order-header">
          <text class="order-id">订单号：{{ order.id }}</text>
          <text class="order-status">{{ order.statusText }}</text>
        </view>

        <!-- 商品列表 -->
        <view
          v-for="(item, idx) in order.items"
          :key="idx"
          class="goods-item"
        >
          <image
            :src="item.mainImg"
            mode="aspectFill"
            class="goods-img"
            @click="goProductDetail(item.productId)"
          />
          <view class="goods-info">
            <view class="goods-name">{{ item.productName }}</view>
            <view class="goods-spec">{{ item.specName }}</view>
            <view class="goods-bottom">
              <text class="goods-price">¥{{ item.price }}</text>
              <text class="goods-qty">x{{ item.quantity }}</text>
            </view>
          </view>
        </view>

        <!-- 订单底部 -->
        <view class="order-footer">
          <text class="order-time">{{ order.createTime }}</text>
          <view class="order-total">
            合计：<text class="total-price">¥{{ order.totalAmount }}</text>
          </view>
        </view>

        <!-- ⭐ 查看订单详情按钮 -->
        <view class="detail-btn" @click="showOrderDetail(order)">
          查看订单详情
        </view>
      </view>
    </view>

    <!-- ⭐ 订单详情弹窗 -->
    <view v-if="popupVisible" class="popup-mask" @click="closePopup">
      <view class="popup" @click.stop>
        <view class="popup-title">订单详情</view>

        <!-- 订单信息 -->
        <view class="popup-row">
          <text class="popup-label">订单号</text>
          <text class="popup-value">{{ currentOrder.id }}</text>
        </view>
        <view class="popup-row">
          <text class="popup-label">状态</text>
          <text class="popup-value status">{{ currentOrder.statusText }}</text>
        </view>
        <view class="popup-row">
          <text class="popup-label">下单时间</text>
          <text class="popup-value">{{ currentOrder.createTime }}</text>
        </view>

        <view class="popup-divider"></view>
        <view class="popup-subtitle">收货信息</view>

        <view class="popup-row">
          <text class="popup-label">收货人</text>
          <text class="popup-value">{{ currentOrder.receiverName }}</text>
        </view>
        <view class="popup-row">
          <text class="popup-label">电话</text>
          <text class="popup-value">{{ currentOrder.receiverPhone }}</text>
        </view>
        <view class="popup-row">
          <text class="popup-label">地址</text>
          <text class="popup-value">{{ currentOrder.receiverAddress }}</text>
        </view>

        <view class="popup-divider"></view>
        <view class="popup-subtitle">商品清单</view>

        <!-- ⭐ 弹窗里的商品，点图片跳商品详情 -->
        <view
          v-for="(item, idx) in currentOrder.items"
          :key="idx"
          class="popup-goods"
        >
          <image
            :src="item.mainImg"
            mode="aspectFill"
            class="popup-goods-img"
            @click="goProductDetail(item.productId)"
          />
          <view class="popup-goods-info">
            <view class="popup-goods-name">{{ item.productName }}</view>
            <view class="popup-goods-spec">{{ item.specName }}</view>
            <view class="popup-goods-bottom">
              <text class="popup-goods-price">¥{{ item.price }}</text>
              <text class="popup-goods-qty">x{{ item.quantity }}</text>
            </view>
          </view>
        </view>

        <!-- 合计 -->
        <view class="popup-total">
          合计：<text class="total-price">¥{{ currentOrder.totalAmount }}</text>
        </view>

        <view class="popup-btn" @click="closePopup">关闭</view>
      </view>
    </view>
  </view>
</template>

<script>
import { selectOrders } from '../../common/api'
import { store } from '../../common/store'

export default {
  data() {
    return {
      isLogin: false,
      orders: [],

      // 弹窗
      popupVisible: false,
      currentOrder: {}
    }
  },
  onShow() {
    if (!store.isLogin) {
      this.isLogin = false
      this.orders = []
      return
    }
    this.isLogin = true
    this.loadOrders()
  },
  methods: {
    async loadOrders() {
      try {
        const res = await selectOrders()
        this.orders = res.data || []
      } catch (e) {
        this.orders = []
      }
    },

    // ⭐ 点击"查看订单详情" → 展示整单信息
    showOrderDetail(order) {
      this.currentOrder = order
      this.popupVisible = true
    },

    closePopup() {
      this.popupVisible = false
    },

    // ⭐ 点弹窗里的商品图片 → 跳商品详情页
    goProductDetail(productId) {
      if (!productId) {
        return uni.showToast({ title: '商品信息异常', icon: 'none' })
      }
      uni.navigateTo({ url: `/pages/detail/detail?id=${productId}` })
    },

    goLogin() {
      uni.navigateTo({ url: '/pages/login/login' })
    },
    goShopping() {
      uni.switchTab({ url: '/pages/index/index' })
    }
  }
}
</script>

<style scoped>
.page {
  padding: 20rpx;
  min-height: 100vh;
  background: #f5f5f5;
}

/* ===== 空状态 ===== */
.empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}
.empty-icon { font-size: 120rpx; margin-bottom: 30rpx; }
.empty-text { font-size: 28rpx; color: #999; margin-bottom: 40rpx; }
.empty-btn {
  padding: 20rpx 80rpx;
  background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
}

/* ===== 订单卡片 ===== */
.order-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}
.order-id { font-size: 26rpx; color: #666; }
.order-status { font-size: 26rpx; color: #ff5000; font-weight: 500; }

/* ===== 商品项 ===== */
.goods-item {
  display: flex;
  align-items: center;
  padding: 20rpx 0;
  border-bottom: 1rpx solid #f8f8f8;
}
.goods-img {
  width: 140rpx;
  height: 140rpx;
  border-radius: 12rpx;
  background: #fafafa;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.goods-info { flex: 1; min-width: 0; }
.goods-name {
  font-size: 28rpx;
  color: #222;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.goods-spec { font-size: 22rpx; color: #999; margin-top: 6rpx; }
.goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 14rpx;
}
.goods-price { color: #ff5000; font-size: 30rpx; font-weight: bold; }
.goods-qty { color: #666; font-size: 26rpx; }

/* ===== 订单底部 ===== */
.order-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 20rpx;
}
.order-time { font-size: 22rpx; color: #999; }
.order-total { font-size: 26rpx; color: #333; }
.total-price { color: #ff5000; font-size: 32rpx; font-weight: bold; }

/* ⭐ 查看订单详情按钮 */
.detail-btn {
  margin-top: 20rpx;
  height: 72rpx;
  line-height: 72rpx;
  text-align: center;
  border: 1rpx solid #ff5000;
  color: #ff5000;
  border-radius: 36rpx;
  font-size: 26rpx;
  background: #fff;
}
.detail-btn:active {
  background: #fff2eb;
}

/* ===== 弹窗 ===== */
.popup-mask {
  position: fixed;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 999;
  display: flex;
  align-items: center;
  justify-content: center;
}
.popup {
  width: 640rpx;
  max-height: 82vh;
  overflow-y: auto;
  background: #fff;
  border-radius: 20rpx;
  padding: 32rpx;
  box-sizing: border-box;
}
.popup-title {
  font-size: 32rpx;
  font-weight: 600;
  color: #222;
  margin-bottom: 24rpx;
  text-align: center;
}
.popup-subtitle {
  font-size: 28rpx;
  font-weight: 600;
  color: #333;
  margin-bottom: 12rpx;
}
.popup-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12rpx 0;
  font-size: 28rpx;
}
.popup-label { color: #999; flex-shrink: 0; margin-right: 20rpx; }
.popup-value { color: #333; text-align: right; flex: 1; word-break: break-all; }
.popup-value.status { color: #ff5000; font-weight: 500; }

.popup-divider {
  height: 1rpx;
  background: #f0f0f0;
  margin: 24rpx 0;
}

/* ⭐ 弹窗里的商品 */
.popup-goods {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f8f8f8;
}
.popup-goods:last-child { border-bottom: none; }
.popup-goods-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  background: #fafafa;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.popup-goods-info { flex: 1; min-width: 0; }
.popup-goods-name {
  font-size: 28rpx;
  color: #222;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.popup-goods-spec { font-size: 22rpx; color: #999; margin-top: 6rpx; }
.popup-goods-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 12rpx;
}
.popup-goods-price { color: #ff5000; font-size: 28rpx; font-weight: bold; }
.popup-goods-qty { color: #666; font-size: 24rpx; }

.popup-total {
  text-align: right;
  font-size: 28rpx;
  color: #333;
  margin-top: 24rpx;
}

.popup-btn {
  margin-top: 30rpx;
  height: 88rpx;
  line-height: 88rpx;
  text-align: center;
  background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
}
</style>