// 后端地址
// H5 端用 Vite 代理时，改成空字符串 ""，请求会自动走 /api 代理到 8080
// 小程序/App 端，改成完整地址，如 "http://192.168.1.100:8080"
const baseUrl = "http://127.0.0.1:8080"   // ← 改成绝对地址

// 基础请求方法
export function request(options) {
  return new Promise((resolve, reject) => {
    uni.request({
      url: baseUrl + options.url,
      method: options.method || "GET",
      data: options.data || {},
      header: {
        "Content-Type": "application/json",
        "token": uni.getStorageSync("token") || "",
        "Authorization": uni.getStorageSync("token") || "",
        ...(options.header || {})
      },
      success: res => {
        const { statusCode, data } = res

        // 401：未登录，跳转登录页
        if (statusCode === 401) {
          uni.showToast({ title: '请先登录', icon: 'none' })
          uni.removeStorageSync('token')
          setTimeout(() => {
            uni.navigateTo({ url: '/pages/login/login' })
          }, 800)
          reject(res)
          return
        }

        // 业务成功
        if (data && data.code === 200) {
          resolve(data)
        } else {
          uni.showToast({ title: (data && data.msg) || '请求失败', icon: 'none' })
          reject(data)
        }
      },
      fail: err => {
        uni.showToast({ title: "网络异常", icon: "none" })
        reject(err)
      }
    })
  })
}

// GET 请求
export const get = (url, data) => request({ url, method: 'GET', data })

// POST 请求（JSON body）
export const post = (url, data) => request({ url, method: 'POST', data })

// POST 请求（把参数拼到 URL 上，用于后端 @RequestParam 接口）
export const postQuery = (url, params) => {
  const qs = Object.keys(params || {})
    .map(k => `${encodeURIComponent(k)}=${encodeURIComponent(params[k])}`)
    .join('&')
  return request({ url: qs ? `${url}?${qs}` : url, method: 'POST' })
}
// DELETE 请求（参数拼到 URL 上）
export const deleteQuery = (url, params) => {
  const qs = Object.keys(params || {})
    .map(k => `${encodeURIComponent(k)}=${encodeURIComponent(params[k])}`)
    .join('&')
  return request({ url: qs ? `${url}?${qs}` : url, method: 'DELETE' })
}