<template>
  <view class="page">
    <!-- 收货信息 -->
    <view class="card">
      <view class="card-title">
        <text class="bar"></text>
        <text>收货信息</text>
      </view>
      <view class="form-item">
        <text class="label">收货人</text>
        <input v-model="form.receiverName" placeholder="请输入收货人姓名" class="input" />
      </view>
      <view class="form-item">
        <text class="label">手机号</text>
        <input v-model="form.receiverPhone" placeholder="请输入手机号" class="input" type="number" maxlength="11" />
      </view>
      <view class="form-item">
        <text class="label">收货地址</text>
        <input v-model="form.receiverAddress" placeholder="请输入详细地址" class="input" />
      </view>
    </view>

    <!-- 商品清单 -->
    <view class="card">
      <view class="card-title">
        <text class="bar"></text>
        <text>商品清单</text>
      </view>
      <view v-for="item in items" :key="item.id || item.skuId" class="item">
        <image :src="item.mainImg" mode="aspectFill" class="item-img" />
        <view class="item-info">
          <view class="item-name">{{ item.productName }}</view>
          <view class="item-spec">{{ item.specName }}</view>
          <view class="item-bottom">
            <text class="item-price">¥{{ item.price }}</text>
            <text class="item-qty">x{{ item.quantity }}</text>
          </view>
        </view>
      </view>
    </view>

    <!-- 底部提交栏 -->
    <view class="footer">
      <view class="total">
        合计：<text class="total-price">¥{{ totalPrice }}</text>
      </view>
      <view
        class="submit-btn"
        :class="{ disabled: submitting }"
        @click="handleSubmit"
      >{{ submitting ? '提交中...' : '提交订单' }}</view>
    </view>
  </view>
</template>

<script>
import { createOrder, createOrderDirect } from '../../common/api'

export default {
  data() {
    return {
      items: [],
      from: 'cart',          // ⭐ 来源：cart / buyNow
      form: {
        receiverName: '',
        receiverPhone: '',
        receiverAddress: ''
      },
      submitting: false
    }
  },
  computed: {
    totalPrice() {
      let total = 0
      this.items.forEach(item => {
        total += item.price * item.quantity
      })
      return total.toFixed(2)
    }
  },
  onLoad() {
    // 从购物车 / 详情页传过来的待结算商品
    const items = uni.getStorageSync('checkoutItems') || []
    if (items.length === 0) {
      uni.showToast({ title: '没有要结算的商品', icon: 'none' })
      setTimeout(() => uni.navigateBack(), 800)
      return
    }
    this.items = items
    // ⭐ 读取来源
    this.from = uni.getStorageSync('checkoutFrom') || 'cart'
  },
  methods: {
    async handleSubmit() {
      // 1. 校验收货信息
      if (!this.form.receiverName.trim()) {
        return uni.showToast({ title: '请填写收货人', icon: 'none' })
      }
      if (!/^1[3-9]\d{9}$/.test(this.form.receiverPhone)) {
        return uni.showToast({ title: '手机号格式不正确', icon: 'none' })
      }
      if (!this.form.receiverAddress.trim()) {
        return uni.showToast({ title: '请填写收货地址', icon: 'none' })
      }

      // 2. 防重复提交
      if (this.submitting) return
      this.submitting = true

      try {
        // 3. ⭐ 根据来源分流
        if (this.from === 'buyNow') {
          // 立即购买 → 调 createDirect
          const it = this.items[0]
          await createOrderDirect({
            productId: it.productId,
            skuId: it.skuId,
            quantity: it.quantity,
            receiverName: this.form.receiverName.trim(),
            receiverPhone: this.form.receiverPhone.trim(),
            receiverAddress: this.form.receiverAddress.trim()
          })
        } else {
          // 购物车下单 → 调 createOrder
          await createOrder({
            cartIds: this.items.map(i => i.id),
            receiverName: this.form.receiverName.trim(),
            receiverPhone: this.form.receiverPhone.trim(),
            receiverAddress: this.form.receiverAddress.trim()
          })
        }

        // 4. 下单成功
        uni.showToast({ title: '下单成功', icon: 'success' })
        uni.removeStorageSync('checkoutItems')
        uni.removeStorageSync('checkoutFrom')   // ⭐ 清理来源标记

        // 5. 跳订单页（tabBar 页面必须 switchTab）
        setTimeout(() => {
          uni.switchTab({ url: '/pages/order/order' })
        }, 800)
      } catch (e) {
        // 失败提示（request.js 已 toast）
      } finally {
        this.submitting = false
      }
    }
  }
}
</script>

<style scoped>
.page {
  padding: 20rpx;
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 140rpx;
}

.card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

.card-title {
  display: flex;
  align-items: center;
  font-size: 30rpx;
  font-weight: 600;
  color: #222;
  margin-bottom: 20rpx;
}
.card-title .bar {
  width: 6rpx;
  height: 30rpx;
  background: #ff4400;
  border-radius: 3rpx;
  margin-right: 14rpx;
}

/* 收货信息表单 */
.form-item {
  display: flex;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}
.form-item:last-child {
  border-bottom: none;
}
.label {
  width: 160rpx;
  font-size: 28rpx;
  color: #666;
}
.input {
  flex: 1;
  font-size: 28rpx;
  color: #333;
}

/* 商品清单 */
.item {
  display: flex;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
}
.item:last-child {
  border-bottom: none;
}
.item-img {
  width: 120rpx;
  height: 120rpx;
  border-radius: 12rpx;
  background: #fafafa;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.item-info {
  flex: 1;
  min-width: 0;
}
.item-name {
  font-size: 28rpx;
  color: #222;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item-spec {
  font-size: 22rpx;
  color: #999;
  margin-top: 6rpx;
}
.item-bottom {
  display: flex;
  justify-content: space-between;
  margin-top: 12rpx;
}
.item-price {
  color: #ff5000;
  font-size: 30rpx;
  font-weight: bold;
}
.item-qty {
  color: #666;
  font-size: 26rpx;
}

/* 底部提交栏 */
.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  padding: 20rpx 30rpx calc(20rpx + env(safe-area-inset-bottom));
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.06);
  z-index: 10;
}
.total {
  font-size: 28rpx;
  color: #333;
}
.total-price {
  color: #ff5000;
  font-size: 36rpx;
  font-weight: bold;
}
.submit-btn {
  padding: 16rpx 60rpx;
  background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff;
  border-radius: 44rpx;
  font-size: 30rpx;
  font-weight: 500;
}
.submit-btn.disabled {
  background: #ccc;
}
</style>