import { get, post, postQuery, deleteQuery } from './request'

// ===== 用户 =====
export const sendCode = (phone) => postQuery('/api/user/code', { phone })
export const loginByCode = (phone, code) => postQuery('/api/user/login', { phone, code })
export const createUser = (nickName, password) =>
  postQuery('/api/user/createWithNickName', { nickName, password })
export const loginByNickName = (nickName, password) =>
  postQuery('/api/user/loginWithNickName', { nickName, password })
export const getUserDto = () => get('/api/user/Dto/msg')
export const getUserMsg = () => get('/api/user/msg')
export const updateUser = (phone, nickName, password, icon) =>
  postQuery('/api/user/updateUserData', { phone, nickName, password, icon })
export const logout = () => post('/api/user/loginout')

// ===== 分类 =====
export const getCategoryList = () => get('/api/category/list')
export const getProductsByCategory = (params) => get('/api/category/scroll', params)

// ===== 商品 =====
export const getProductsByPage = (params) => get('/api/product/page', params)
export const getProductDetail = (productId) => get('/api/product/productId', { productId })
export const searchProducts = (params) => get('/api/product/search', params)

// ===== 购物车 =====
export const addToCart = (params) => postQuery('/api/cart/add', params)
export const getCartList = () => get('/api/cart/select')
export const updateCartQuantity = (params) => postQuery('/api/cart/updateQuantity', params)   // ⭐ 加这行
export const removeCart = (params) => deleteQuery('/api/cart/deleteCart', params)   // ⭐ 用 deleteQuery + 路径改 /deleteCart
// =====确认订单信息
export const createOrder = (data) => post('/api/order/create', data)
//=====查询订单信息
export const selectOrders = () => get('/api/order/select') 
//立即下单
export const createOrderDirect = (data) => post('/api/order/createDirect', data)
// ===== 优惠券 =====
export const getCouponList = () => get('/api/coupon/select')
export const seckillCoupon = (couponId) => postQuery('/api/coupon/buy', { couponId })
export const getMyCoupons = () => get('/api/coupon/check') 