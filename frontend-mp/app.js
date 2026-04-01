App({
  globalData: {
    baseUrl: 'http://localhost:8080',
    userInfo: null,
    familyInfo: null,
    token: null
  },

  onLaunch() {
    const userInfo = wx.getStorageSync('userInfo')
    const familyInfo = wx.getStorageSync('familyInfo')
    const token = wx.getStorageSync('token')
    if (userInfo) {
      this.globalData.userInfo = userInfo
    }
    if (familyInfo) {
      this.globalData.familyInfo = familyInfo
    }
    if (token) {
      this.globalData.token = token
    }
  },

  request(options) {
    const header = {
      'Content-Type': 'application/json'
    }
    if (this.globalData.token) {
      header['Authorization'] = 'Bearer ' + this.globalData.token
    }

    return new Promise((resolve, reject) => {
      wx.request({
        url: this.globalData.baseUrl + options.url,
        method: options.method || 'GET',
        data: options.data,
        header: header,
        success: (res) => {
          if (res.statusCode === 401) {
            this.clearLogin()
            wx.showToast({ title: '登录已过期，请重新登录', icon: 'none' })
            reject(res.data)
            return
          }
          if (res.data.code === 0) {
            resolve(res.data.data)
          } else {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            })
            reject(res.data)
          }
        },
        fail: (err) => {
          wx.showToast({
            title: '网络错误',
            icon: 'none'
          })
          reject(err)
        }
      })
    })
  },

  setUserInfo(userInfo) {
    this.globalData.userInfo = userInfo
    wx.setStorageSync('userInfo', userInfo)
  },

  setToken(token) {
    this.globalData.token = token
    wx.setStorageSync('token', token)
  },

  setFamilyInfo(familyInfo) {
    this.globalData.familyInfo = familyInfo
    wx.setStorageSync('familyInfo', familyInfo)
  },

  clearLogin() {
    this.globalData.userInfo = null
    this.globalData.familyInfo = null
    this.globalData.token = null
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('familyInfo')
    wx.removeStorageSync('token')
  },

  checkLogin() {
    return !!this.globalData.userInfo && !!this.globalData.token
  },

  checkFamily() {
    return !!this.globalData.familyInfo
  },

  isOwner() {
    return this.globalData.userInfo && this.globalData.userInfo.role === 1
  }
})
