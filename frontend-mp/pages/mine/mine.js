const app = getApp()

Page({
  data: {
    userInfo: null,
    familyInfo: null,
    phone: '',
    showLoginModal: false
  },

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 3 })
    }
    this.setData({
      userInfo: app.globalData.userInfo,
      familyInfo: app.globalData.familyInfo
    })
  },

  // 显示登录弹窗
  showLogin() {
    this.setData({ showLoginModal: true, phone: '' })
  },

  hideModal() {
    this.setData({ showLoginModal: false })
  },

  inputPhone(e) {
    this.setData({ phone: e.detail.value })
  },

  // 登录
  async login() {
    const phone = this.data.phone.trim()
    if (!/^1\d{10}$/.test(phone)) {
      wx.showToast({ title: '请输入正确的手机号', icon: 'none' })
      return
    }

    try {
      const data = await app.request({
        url: '/api/user/login',
        method: 'POST',
        data: { phone }
      })

      app.setToken(data.token)
      app.setUserInfo(data.user)
      if (data.family) {
        app.setFamilyInfo(data.family)
      }

      this.setData({
        userInfo: data.user,
        familyInfo: data.family,
        showLoginModal: false
      })

      wx.showToast({ title: '登录成功', icon: 'success' })

      // 如果没有家庭，提示创建或加入
      if (!data.family) {
        setTimeout(() => {
          wx.showModal({
            title: '提示',
            content: '您还没有加入家庭，是否现在设置？',
            confirmText: '去设置',
            success: (res) => {
              if (res.confirm) {
                wx.navigateTo({ url: '/pages/family/family' })
              }
            }
          })
        }, 1500)
      }
    } catch (err) {
      console.error('登录失败', err)
    }
  },

  // 退出登录
  logout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      success: (res) => {
        if (res.confirm) {
          app.clearLogin()
          this.setData({
            userInfo: null,
            familyInfo: null
          })
          wx.showToast({ title: '已退出', icon: 'success' })
        }
      }
    })
  },

  // 跳转到家庭设置
  goToFamily() {
    wx.navigateTo({ url: '/pages/family/family' })
  },

  // 跳转到点餐记录
  goToOrder() {
    wx.navigateTo({ url: '/pages/order/order' })
  },

  // 跳转到用餐统计
  goToStatistics() {
    wx.navigateTo({ url: '/pages/statistics/statistics' })
  }
})
