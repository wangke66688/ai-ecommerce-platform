<template>
  <view class="page">
    <!-- 未登录 -->
    <view v-if="!isLogin" class="empty">
      <view class="empty-icon">🔒</view>
      <view class="empty-text">登录后查看购物车</view>
      <view class="empty-btn" @click="goLogin">去登录</view>
    </view>

    <!-- 空购物车 -->
    <view v-else-if="cartList.length === 0" class="empty">
      <view class="empty-icon">🛒</view>
      <view class="empty-text">购物车还是空的</view>
      <view class="empty-btn" @click="goShopping">去逛逛</view>
    </view>

    <!-- 列表 -->
    <view v-else class="cart-wrap">
      <view
        v-for="item in cartList"
        :key="item.id"
        class="cart-item"
      >
        <!-- ⭐ 勾选框 -->
        <view
          class="checkbox"
          :class="{ checked: item.selected === 1 }"
          @click.stop="toggleSelected(item)"
        >
          <text v-if="item.selected === 1">✓</text>
        </view>

        <!-- 商品图 + 信息（点跳详情） -->
        <view class="item-main" @click="goDetail(item.productId)">
          <image :src="item.mainImg" mode="aspectFill" class="item-img" />
          <view class="item-info">
            <view class="item-name">{{ item.productName }}</view>
            <view class="item-spec">{{ item.specName }}</view>
            <view class="item-price">¥{{ item.price }}</view>
          </view>
        </view>

        <!-- 数量控件 + 删除 -->
        <view class="qty-ctrl">
          <view
            class="qty-btn"
            :class="{ disabled: item.quantity <= 1 }"
            @click.stop="decQuantity(item)"
          >-</view>
          <view class="qty-num">{{ item.quantity }}</view>
          <view
            class="qty-btn"
            :class="{ disabled: item.stock != null && item.quantity >= item.stock }"
            @click.stop="incQuantity(item)"
          >+</view>
          <view class="delete-btn" @click.stop="handleDelete(item)">删除</view>
        </view>
      </view>

      <!-- ⭐ 底部结算栏 -->
      <view class="footer">
        <view class="footer-left" @click="toggleAllSelected">
          <view
            class="checkbox"
            :class="{ checked: isAllSelected }"
          >
            <text v-if="isAllSelected">✓</text>
          </view>
          <text class="footer-text">全选</text>
        </view>
        <view class="footer-right">
          <view class="total">
            合计：<text class="total-price">¥{{ totalPrice }}</text>
          </view>
          <view
            class="checkout-btn"
            :class="{ disabled: selectedCount === 0 }"
            @click="goCheckout"
          >去结算({{ selectedCount }})</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import { getCartList, updateCartQuantity, removeCart } from '../../common/api'
import { store } from '../../common/store'

export default {
  data() {
    return {
      isLogin: false,
      cartList: []
    }
  },
  computed: {
    // 已勾选的商品
    selectedItems() {
      return this.cartList.filter(i => i.selected === 1)
    },
    // 已勾选的数量
    selectedCount() {
      return this.selectedItems.length
    },
    // 是否全选
    isAllSelected() {
      return this.cartList.length > 0 &&
        this.selectedItems.length === this.cartList.length
    },
    // 总价（只算勾选的）
    totalPrice() {
      let total = 0
      this.selectedItems.forEach(item => {
        total += item.price * item.quantity
      })
      return total.toFixed(2)
    }
  },
  onShow() {
    if (!store.isLogin) {
      this.isLogin = false
      this.cartList = []
      return
    }
    this.isLogin = true
    this.loadCart()
  },
  methods: {
    async loadCart() {
      try {
        const res = await getCartList()
        this.cartList = res.data || []
      } catch (e) {
        this.cartList = []
      }
    },

    // ⭐ 勾选 / 取消勾选（本地，暂不调后端）
    toggleSelected(item) {
      item.selected = item.selected === 1 ? 0 : 1
    },

    // ⭐ 全选 / 取消全选
    toggleAllSelected() {
      const newVal = this.isAllSelected ? 0 : 1
      this.cartList.forEach(item => {
        item.selected = newVal
      })
    },

    async decQuantity(item) {
      if (item.quantity <= 1) {
        return uni.showToast({ title: '不能再少了', icon: 'none' })
      }
      const newQty = item.quantity - 1
      try {
        await updateCartQuantity({ cartId: item.id, quantity: newQty })
        item.quantity = newQty
      } catch (e) {}
    },

    async incQuantity(item) {
      if (item.stock != null && item.quantity >= item.stock) {
        return uni.showToast({ title: '库存不足', icon: 'none' })
      }
      const newQty = item.quantity + 1
      try {
        await updateCartQuantity({ cartId: item.id, quantity: newQty })
        item.quantity = newQty
      } catch (e) {}
    },

    handleDelete(item) {
      uni.showModal({
        title: '提示',
        content: `确定将该商品「${item.productName}」从购物车移除吗？`,
        confirmText: '移除',
        confirmColor: '#ff5000',
        success: async (res) => {
          if (res.confirm) {
            try {
              await removeCart({ cartId: item.id })
              uni.showToast({ title: '已移除', icon: 'success' })
              const idx = this.cartList.findIndex(i => i.id === item.id)
              if (idx > -1) this.cartList.splice(idx, 1)
            } catch (e) {}
          }
        }
      })
    },

    // ⭐ 去结算
    goCheckout() {
      if (this.selectedItems.length === 0) {
        return uni.showToast({ title: '请选择要结算的商品', icon: 'none' })
      }
      uni.setStorageSync('checkoutItems', this.selectedItems)
      uni.navigateTo({ url: '/pages/order/checkout' })
    },

    goDetail(productId) {
      if (!productId) {
        return uni.showToast({ title: '商品信息异常', icon: 'none' })
      }
      uni.navigateTo({ url: `/pages/detail/detail?id=${productId}` })
    },

    goLogin() { uni.navigateTo({ url: '/pages/login/login' }) },
    goShopping() { uni.switchTab({ url: '/pages/index/index' }) }
  }
}
</script>

<style scoped>
.page {
  padding: 20rpx;
  min-height: 100vh;
  background: #f5f5f5;
  padding-bottom: 200rpx;
}

.empty {
  display: flex; flex-direction: column; align-items: center;
  padding-top: 200rpx;
}
.empty-icon { font-size: 120rpx; margin-bottom: 30rpx; }
.empty-text { font-size: 28rpx; color: #999; margin-bottom: 40rpx; }
.empty-btn {
  padding: 20rpx 80rpx;
  background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff; border-radius: 44rpx; font-size: 30rpx;
}

.cart-item {
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
}

/* ⭐ 勾选框 */
.checkbox {
  width: 44rpx;
  height: 44rpx;
  border: 2rpx solid #ddd;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16rpx;
  flex-shrink: 0;
  color: #fff;
  font-size: 26rpx;
  transition: all 0.15s;
}
.checkbox.checked {
  background: #ff5000;
  border-color: #ff5000;
}

.item-main {
  flex: 1;
  min-width: 0;
  display: flex;
  align-items: center;
  transition: transform 0.15s;
}
.item-main:active { transform: scale(0.98); }

.item-img {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  background: #fafafa;
  margin-right: 20rpx;
  flex-shrink: 0;
}
.item-info { flex: 1; min-width: 0; }
.item-name {
  font-size: 28rpx;
  color: #222;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.item-spec { font-size: 22rpx; color: #999; margin-top: 6rpx; }
.item-price {
  color: #ff5000;
  font-size: 32rpx;
  font-weight: bold;
  margin-top: 20rpx;
}

.qty-ctrl {
  display: flex;
  align-items: center;
  margin-left: 20rpx;
  flex-shrink: 0;
}
.qty-btn {
  width: 56rpx;
  height: 56rpx;
  line-height: 52rpx;
  text-align: center;
  border: 1rpx solid #ddd;
  border-radius: 50%;
  font-size: 32rpx;
  color: #333;
  background: #fff;
  transition: all 0.15s;
}
.qty-btn:active { background: #f5f5f5; }
.qty-btn.disabled { color: #ccc; border-color: #eee; }
.qty-num {
  margin: 0 16rpx;
  font-size: 28rpx;
  min-width: 40rpx;
  text-align: center;
  font-weight: 500;
}
.delete-btn {
  margin-left: 24rpx;
  padding: 0 8rpx;
  height: 56rpx;
  line-height: 56rpx;
  font-size: 26rpx;
  color: #999;
}

/* ⭐ 底部结算栏 */
.footer {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 100rpx;
  background: #fff;
  padding: 20rpx 30rpx;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.06);
  z-index: 10;
}
.footer-left {
  display: flex;
  align-items: center;
  cursor: pointer;
}
.footer-text {
  font-size: 28rpx;
  color: #333;
  margin-left: 12rpx;
}
.footer-right {
  display: flex;
  align-items: center;
}
.total {
  font-size: 28rpx;
  color: #333;
  margin-right: 20rpx;
}
.total-price {
  color: #ff5000;
  font-size: 36rpx;
  font-weight: bold;
}
.checkout-btn {
  padding: 16rpx 40rpx;
  background: linear-gradient(135deg, #ff8c42, #ff5000);
  color: #fff;
  border-radius: 44rpx;
  font-size: 28rpx;
  font-weight: 500;
}
.checkout-btn.disabled {
  background: #ccc;
}
</style>