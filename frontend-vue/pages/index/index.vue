<template>
  <view class="page">
    <view class="top-decor"></view>

    <!-- 首页轮播图 -->
    <view v-if="bannerList.length > 0" class="banner-wrap">
      <swiper
        class="banner"
        indicator-dots
        indicator-color="rgba(255,255,255,0.5)"
        indicator-active-color="#fff"
        circular
        autoplay
        :interval="3000"
        :duration="500"
      >
        <swiper-item v-for="item in bannerList" :key="item.id">
          <image
            :src="item.mainImg"
            mode="aspectFit"
            class="banner-img"
            @click="goDetail(item.id)"
          />
        </swiper-item>
      </swiper>
    </view>

    <!-- 搜索框 -->
    <view class="search-bar">
      <text class="search-icon">🔍</text>
      <input
        v-model="keyword"
        class="search-input"
        placeholder="搜索你喜欢的商品"
        confirm-type="search"
        @confirm="handleSearch"
      />
      <view class="search-btn" @click="handleSearch">搜索</view>
      <view v-if="isSearching" class="search-cancel" @click="cancelSearch">取消</view>
    </view>

    <!-- 搜索模式 -->
    <block v-if="isSearching">
      <view class="grid">
        <view
          v-for="p in searchResults"
          :key="p.id"
          class="card"
          @click="goDetail(p.id)"
        >
          <view class="card-img-wrap">
            <image :src="p.mainImg" mode="aspectFill" class="card-img" />
          </view>
          <view class="card-info">
            <view class="card-name">{{ p.name }}</view>
            <view class="card-title">{{ p.title }}</view>
            <view class="card-bottom">
              <view class="card-price">
                <text class="price-symbol">¥</text>
                <text class="price-num">{{ p.price }}</text>
                <text class="price-qi">起</text>
              </view>
              <view class="card-sales">{{ p.sales || 0 }}人已购</view>
            </view>
          </view>
        </view>
      </view>
      <view v-if="searchLoading" class="tip">搜索中...</view>
      <view v-else-if="searchResults.length === 0" class="tip">没有找到相关商品</view>
      <view v-else-if="!searchHasMore" class="tip">没有更多了</view>
    </block>

    <!-- 正常模式 -->
    <block v-else>
      <scroll-view scroll-x class="cat-bar">
        <view
          class="cat-item"
          :class="{ active: currentCategoryId === null }"
          @click="selectCategory(null)"
        >全部</view>
        <view
          v-for="cat in categories"
          :key="cat.id"
          class="cat-item"
          :class="{ active: currentCategoryId === cat.id }"
          @click="selectCategory(cat.id)"
        >{{ cat.name }}</view>
      </scroll-view>

      <view class="grid">
        <view
          v-for="p in products"
          :key="p.id"
          class="card"
          @click="goDetail(p.id)"
        >
          <view class="card-img-wrap">
            <image :src="p.mainImg" mode="aspectFill" class="card-img" />
          </view>
          <view class="card-info">
            <view class="card-name">{{ p.name }}</view>
            <view class="card-title">{{ p.title }}</view>
            <view class="card-bottom">
              <view class="card-price">
                <text class="price-symbol">¥</text>
                <text class="price-num">{{ p.price }}</text>
                <text class="price-qi">起</text>
              </view>
              <view class="card-sales">{{ p.sales || 0 }}人已购</view>
            </view>
          </view>
        </view>
      </view>

      <view v-if="loading" class="tip">加载中...</view>
      <view v-else-if="products.length === 0" class="tip">暂无商品</view>
      <view v-else-if="!hasMore" class="tip">没有更多了</view>
    </block>
  </view>
</template>

<script>
import {
  getCategoryList,
  getProductsByCategory,
  getProductsByPage,
  searchProducts
} from '../../common/api'

export default {
  data() {
    return {
      categories: [],
      products: [],
      bannerList: [],
      currentCategoryId: null,
      minScore: null,
      offset: 0,
      loading: false,
      hasMore: true,
      size: 12,

      keyword: '',
      isSearching: false,
      searchResults: [],
      searchLoading: false,
      searchPage: 1,
      searchHasMore: true,
      searchSize: 15
    }
  },
  onLoad() {
    this.loadCategories()
    this.loadProducts(true)
  },
  onReachBottom() {
    if (this.isSearching) {
      if (this.searchHasMore && !this.searchLoading) {
        this.loadSearchResults()
      }
      return
    }
    if (this.hasMore && !this.loading) {
      this.loadProducts(false)
    }
  },
  methods: {
    async loadCategories() {
      try {
        const res = await getCategoryList()
        this.categories = res.data || []
      } catch (e) {}
    },
    async loadProducts(reset) {
      if (this.loading) return
      this.loading = true
      if (reset) {
        this.products = []
        this.minScore = null
        this.offset = 0
        this.hasMore = true
      }
      try {
        const params = { size: this.size, offset: this.offset }
        if (this.minScore !== null) params.minScore = this.minScore
        let res
        if (this.currentCategoryId === null) {
          res = await getProductsByPage(params)
        } else {
          res = await getProductsByCategory({
            ...params,
            categoryId: this.currentCategoryId
          })
        }
        const { records, minScore, offset } = res.data
        if (records && records.length > 0) {
          this.products = this.products.concat(records)
          if (reset && this.currentCategoryId === null && records.length > 0) {
            this.bannerList = records.slice(0, 5)
          }
          this.minScore = minScore
          this.offset = offset
        } else {
          this.hasMore = false
        }
      } catch (e) {
        this.hasMore = false
      } finally {
        this.loading = false
      }
    },
    selectCategory(id) {
      if (this.currentCategoryId === id) return
      this.currentCategoryId = id
      this.loadProducts(true)
    },
    async handleSearch() {
      const kw = (this.keyword || '').trim()
      if (!kw) {
        uni.showToast({ title: '请输入搜索内容', icon: 'none' })
        return
      }
      this.isSearching = true
      this.searchResults = []
      this.searchPage = 1
      this.searchHasMore = true
      await this.loadSearchResults()
    },
    async loadSearchResults() {
      if (this.searchLoading || !this.searchHasMore) return
      this.searchLoading = true
      try {
        const res = await searchProducts({
          productName: this.keyword,
          page: this.searchPage,
          size: this.searchSize
        })
        const list = res.data || []
        if (list.length > 0) {
          this.searchResults = this.searchResults.concat(list)
          this.searchPage++
          if (list.length < this.searchSize) {
            this.searchHasMore = false
          }
        } else {
          this.searchHasMore = false
        }
      } catch (e) {
        this.searchHasMore = false
      } finally {
        this.searchLoading = false
      }
    },
    cancelSearch() {
      this.isSearching = false
      this.keyword = ''
      this.searchResults = []
      this.searchPage = 1
      this.searchHasMore = true
    },
    goDetail(id) {
      uni.navigateTo({ url: `/pages/detail/detail?id=${id}` })
    }
  }
}
</script>

<style scoped>
/* ========== 页面背景 ========== */
.page {
  padding: 20rpx;
  min-height: 100vh;
  background: linear-gradient(180deg, #fef4ee 0%, #f5f5f5 30%, #f5f5f5 100%);
  box-sizing: border-box;
  position: relative;
}
.top-decor {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 240rpx;
  background: linear-gradient(180deg, rgba(255, 80, 0, 0.08) 0%, rgba(255, 80, 0, 0) 100%);
  pointer-events: none;
  z-index: 0;
}

/* ===== 首页轮播图 ===== */
.banner-wrap {
  position: relative;
  z-index: 1;
  width: 100%;
  height: 420rpx;
  border-radius: 20rpx;
  overflow: hidden;
  margin-bottom: 24rpx;
  background: #fff;
  box-shadow: 0 8rpx 24rpx rgba(0, 0, 0, 0.06);
}
.banner { width: 100%; height: 100%; }
.banner-img { width: 100%; height: 420rpx; background: #fff; }

/* ===== 搜索框 ===== */
.search-bar {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  background: #fff;
  border-radius: 44rpx;
  padding: 8rpx 8rpx 8rpx 28rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(255, 80, 0, 0.08);
  border: 1rpx solid rgba(255, 80, 0, 0.08);
}
.search-icon { font-size: 28rpx; margin-right: 12rpx; opacity: 0.6; }
.search-input {
  flex: 1;
  height: 68rpx;
  font-size: 28rpx;
  color: #333;
  background: transparent;
}
.search-btn {
  padding: 0 36rpx;
  height: 68rpx;
  line-height: 68rpx;
  background: linear-gradient(135deg, #ff8c42 0%, #ff5000 100%);
  color: #fff;
  border-radius: 36rpx;
  font-size: 28rpx;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(255, 80, 0, 0.3);
}
.search-cancel {
  margin-left: 12rpx;
  padding: 0 20rpx;
  height: 68rpx;
  line-height: 68rpx;
  color: #666;
  font-size: 26rpx;
}

/* ===== 分类栏 ===== */
.cat-bar {
  position: relative;
  z-index: 1;
  white-space: nowrap;
  background: #fff;
  border-radius: 16rpx;
  padding: 16rpx;
  margin-bottom: 24rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
}
.cat-item {
  display: inline-block;
  padding: 14rpx 32rpx;
  margin-right: 14rpx;
  border-radius: 36rpx;
  font-size: 26rpx;
  color: #555;
  background: #f7f7f7;
  transition: all 0.2s;
}
.cat-item.active {
  background: linear-gradient(135deg, #ff8c42 0%, #ff5000 100%);
  color: #fff;
  font-weight: 500;
  box-shadow: 0 4rpx 12rpx rgba(255, 80, 0, 0.3);
}

/* ===== 商品网格：3 列（grid 布局，靠左排列）===== */
.grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 18rpx;
}
.card {
  background: #fff;
  border-radius: 16rpx;
  overflow: hidden;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  transition: all 0.2s;
}
.card:active {
  transform: translateY(2rpx) scale(0.98);
  box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
}

.card-img-wrap {
  width: 100%;
  height: 0;
  padding-bottom: 75%;
  position: relative;
  background: #fafafa;
  overflow: hidden;
}
.card-img {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
}

.card-info {
  padding: 14rpx 14rpx 16rpx;
}
.card-name {
  font-size: 24rpx;
  color: #222;
  font-weight: 500;
  line-height: 34rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}
.card-title {
  font-size: 20rpx;
  color: #999;
  margin-top: 6rpx;
  line-height: 28rpx;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
}

/* 价格 + 销量 */
.card-bottom {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-top: 12rpx;
}
.card-price {
  color: #ff5000;
  font-weight: bold;
  display: flex;
  align-items: baseline;
}
.price-symbol {
  font-size: 18rpx;
  margin-right: 2rpx;
}
.price-num {
  font-size: 30rpx;
  line-height: 1;
}
.price-qi {
  font-size: 18rpx;
  color: #ff5000;
  margin-left: 2rpx;
  font-weight: normal;
}
.card-sales {
  font-size: 18rpx;
  color: #999;
  transform: scale(0.9);
  transform-origin: right center;
}

.tip {
  text-align: center;
  padding: 40rpx 0;
  color: #999;
  font-size: 26rpx;
}
</style>