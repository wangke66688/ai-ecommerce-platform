<template>
  <view v-if="product" class="page">
    <!-- 轮播图 -->
    <swiper
      v-if="currentImgList.length > 0"
      class="swiper"
      indicator-dots
      indicator-color="rgba(255,255,255,0.4)"
      indicator-active-color="#fff"
      circular
    >
      <swiper-item v-for="(img, idx) in currentImgList" :key="idx">
        <image :src="img" mode="aspectFit" class="swiper-img" />
      </swiper-item>
    </swiper>
    <image v-else :src="product.mainImg" mode="aspectFit" class="swiper-img" />

    <!-- 商品信息区 -->
    <view class="info-card">
      <view class="price-row">
        <view class="price">
          <text class="price-symbol">¥</text>
          <text class="price-num">{{ product.price }}</text>
        </view>
        <view class="sales">已售 {{ product.sales || 0 }}</view>
      </view>

      <view class="name">{{ product.name }}</view>
      <view class="title">{{ product.title }}</view>
    </view>

    <!-- 规格选择 -->
    <view v-if="product.skuList && product.skuList.length" class="card">
      <view class="card-header">
        <text class="bar"></text>
        <text class="card-header-text">选择规格</text>
      </view>
      <view class="sku-list">
        <view
          v-for="sku in product.skuList"
          :key="sku.id"
          class="sku-item"
          :class="{ active: selectedSku && selectedSku.id === sku.id }"
          @click="selectSku(sku)"
        >{{ sku.specName }}</view>
      </view>

      <!-- ⭐ 购买数量 -->
      <view class="qty-row">
        <text class="qty-label">购买数量</text>
        <view class="qty-ctrl">
          <view
            class="qty-btn"
            :class="{ disabled: quantity <= 1 }"
            @click="decQuantity"
          >-</view>
          <view class="qty-num">{{ quantity }}</view>
          <view
            class="qty-btn"
            :class="{ disabled: selectedSku && quantity >= selectedSku.stock }"
            @click="incQuantity"
          >+</view>
        </view>
      </view>
    </view>

    <!-- 商品详情 -->
    <view v-if="product.detail" class="card">
      <view class="card-header">
        <text class="bar"></text>
        <text class="card-header-text">商品详情</text>
      </view>
      <view class="detail-text">{{ product.detail }}</view>
    </view>

    <view class="bottom-placeholder"></view>

    <!-- 底部操作栏：两个按钮 -->
    <view class="bottom-bar">
      <view class="btn-cart" @click="handleAddToCart">加入购物车</view>
      <view class="btn-buy" @click="handleBuy">立即购买</view>
    </view>
  </view>

  <view v-else class="tip">加载中...</view>
</template>

<script>
import { getProductDetail, addToCart } from '../../common/api'
import { store } from '../../common/store'

export default {
  data() {
    return {
      product: null,
      selectedSku: null,
      quantity: 1        // ⭐ 购买数量
    }
  },
  computed: {
    // 当前该显示的主图：优先用选中规格的图，否则用商品轮播图
    currentImgList() {
      // 1. 选中规格有图 → 用规格的图（字段是 img）
      if (this.selectedSku && this.selectedSku.img) {
        return [this.selectedSku.img]
      }
      // 2. 用商品轮播图
      if (this.product && this.product.images && this.product.images.length) {
        return this.product.images
      }
      // 3. 兜底用商品主图
      if (this.product && this.product.mainImg) {
        return [this.product.mainImg]
      }
      return []
    }
  },
  onLoad(options) {
    this.loadDetail(options.id)
  },
  methods: {
    async loadDetail(id) {
      try {
        const res = await getProductDetail(id)
        this.product = res.data
      } catch (e) {}
    },

    // ⭐ 选规格（顺带重置数量为 1）
    selectSku(sku) {
      this.selectedSku = sku
      this.quantity = 1
    },

    // ⭐ 减数量
    decQuantity() {
      if (this.quantity <= 1) {
        return uni.showToast({ title: '不能再少了', icon: 'none' })
      }
      this.quantity--
    },

    // ⭐ 加数量
    incQuantity() {
      if (this.selectedSku && this.selectedSku.stock != null) {
        if (this.quantity >= this.selectedSku.stock) {
          return uni.showToast({ title: '库存不足', icon: 'none' })
        }
      } else {
        if (this.quantity >= 99) {
          return uni.showToast({ title: '数量已达上限', icon: 'none' })
        }
      }
      this.quantity++
    },

    // 加入购物车
    async handleAddToCart() {
      // 1. 未登录 → 跳登录页
      if (!store.isLogin) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        setTimeout(() => {
          uni.navigateTo({ url: '/pages/login/login' })
        }, 800)
        return
      }

      // 2. 未选规格
      if (!this.selectedSku) {
        return uni.showToast({ title: '请选择规格', icon: 'none' })
      }

      // 3. 调接口
      try {
        await addToCart({
          productId: this.product.id,
          skuId: this.selectedSku.id,
          quantity: this.quantity        // ⭐ 用选中的数量
        })
        uni.showToast({ title: '已加入购物车', icon: 'success' })
      } catch (e) {
        // 401 会自动跳登录（request.js 已处理）
      }
    },

    // ⭐ 立即购买 → 跳确认订单页
    handleBuy() {
      // 1. 未登录 → 跳登录
      if (!store.isLogin) {
        uni.showToast({ title: '请先登录', icon: 'none' })
        setTimeout(() => {
          uni.navigateTo({ url: '/pages/login/login' })
        }, 800)
        return
      }

      // 2. 未选规格
      if (!this.selectedSku) {
        return uni.showToast({ title: '请选择规格', icon: 'none' })
      }

      // 3. 存"待结算商品 + 来源"，跳确认订单页
      uni.setStorageSync('checkoutItems', [{
        productId: this.product.id,
        skuId: this.selectedSku.id,
        productName: this.product.name,
        specName: this.selectedSku.specName,
        mainImg: this.selectedSku.img || this.product.mainImg,
        price: this.selectedSku.price,
        quantity: this.quantity
      }])
      uni.setStorageSync('checkoutFrom', 'buyNow')

      uni.navigateTo({ url: '/pages/order/checkout' })
    }
  }
}
</script>

<style scoped>
.page {
  background: #f5f5f5;
  min-height: 100vh;
}

/* ===== 轮播图 ===== */
.swiper {
  width: 100%;
  height: 800rpx;
  background: #fff;
}
.swiper-img {
  width: 100%;
  height: 800rpx;
}

/* ===== 卡片 ===== */
.info-card,
.card {
  background: #fff;
  margin-top: 16rpx;
  padding: 32rpx 28rpx;
  border-radius: 0;
}
.info-card {
  margin-top: 0;
  padding: 32rpx 28rpx 36rpx;
}

/* ===== 价格行 ===== */
.price-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 24rpx;
}
.price {
  color: #ff4400;
  display: flex;
  align-items: baseline;
  font-weight: bold;
}
.price-symbol {
  font-size: 32rpx;
  margin-right: 4rpx;
}
.price-num {
  font-size: 64rpx;
  line-height: 1;
  font-family: 'DIN', -apple-system, sans-serif;
}
.sales {
  color: #999;
  font-size: 24rpx;
}

/* ===== 名称 ===== */
.name {
  font-size: 36rpx;
  color: #222;
  font-weight: 600;
  line-height: 1.4;
  letter-spacing: 0.5rpx;
}
.title {
  font-size: 26rpx;
  color: #999;
  line-height: 1.5;
  margin-top: 10rpx;
}

/* ===== 卡片头部 ===== */
.card-header {
  display: flex;
  align-items: center;
  margin-bottom: 24rpx;
}
.card-header .bar {
  width: 6rpx;
  height: 32rpx;
  background: #ff4400;
  border-radius: 3rpx;
  margin-right: 16rpx;
}
.card-header-text {
  font-size: 32rpx;
  color: #222;
  font-weight: 600;
}

/* ===== SKU ===== */
.sku-list {
  display: flex;
  flex-wrap: wrap;
}
.sku-item {
  padding: 16rpx 40rpx;
  border: 2rpx solid #f0f0f0;
  border-radius: 12rpx;
  margin-right: 20rpx;
  margin-bottom: 20rpx;
  font-size: 28rpx;
  color: #333;
  background: #fafafa;
  transition: all 0.15s;
}
.sku-item.active {
  border-color: #ff4400;
  background: #fff2eb;
  color: #ff4400;
  font-weight: 600;
}

/* ===== ⭐ 购买数量 ===== */
.qty-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 16rpx;
  padding-top: 24rpx;
  border-top: 1rpx solid #f0f0f0;
}
.qty-label {
  font-size: 28rpx;
  color: #333;
}
.qty-ctrl {
  display: flex;
  align-items: center;
}
.qty-btn {
  width: 60rpx;
  height: 60rpx;
  line-height: 56rpx;
  text-align: center;
  border: 1rpx solid #ddd;
  border-radius: 50%;
  font-size: 34rpx;
  color: #333;
  background: #fff;
}
.qty-btn:active { background: #f5f5f5; }
.qty-btn.disabled { color: #ccc; border-color: #eee; }
.qty-num {
  margin: 0 24rpx;
  font-size: 30rpx;
  min-width: 40rpx;
  text-align: center;
  font-weight: 500;
}

/* ===== 详情 ===== */
.detail-text {
  font-size: 28rpx;
  color: #555;
  line-height: 1.8;
  word-break: break-all;
  white-space: pre-wrap;
}

/* ===== 底部操作栏（两个按钮）===== */
.bottom-placeholder {
  height: 160rpx;
}
.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  background: #fff;
  padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
  box-shadow: 0 -4rpx 16rpx rgba(0, 0, 0, 0.06);
  z-index: 100;
  display: flex;
  gap: 20rpx;
}

/* 加入购物车按钮（浅色） */
.btn-cart {
  flex: 1;
  background: #fff2eb;
  color: #ff4400;
  height: 92rpx;
  line-height: 92rpx;
  border-radius: 50rpx;
  font-size: 30rpx;
  font-weight: 600;
  text-align: center;
}

/* 立即购买按钮（渐变） */
.btn-buy {
  flex: 1;
  background: linear-gradient(90deg, #ff6b35 0%, #ff4400 100%);
  color: #fff;
  border-radius: 50rpx;
  font-size: 30rpx;
  font-weight: 600;
  height: 92rpx;
  line-height: 92rpx;
  text-align: center;
  box-shadow: 0 8rpx 20rpx rgba(255, 68, 0, 0.3);
}

/* ===== 加载 ===== */
.tip {
  text-align: center;
  padding: 100rpx 0;
  color: #999;
  font-size: 26rpx;
}
</style>