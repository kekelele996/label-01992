const app = getApp()

Page({
  data: {
    userInfo: null,
    familyInfo: null,
    todayOrders: [],
    orderItems: {},
    mealTypes: [
      { type: 1, name: '早餐', icon: '🌅' },
      { type: 2, name: '午餐', icon: '☀️' },
      { type: 3, name: '晚餐', icon: '🌙' }
    ],
    currentMealType: 2,
    selectedDishes: [],
    selectedMap: {},
    dishes: [],
    loading: false,
    submitting: false,
    hasLogin: false,
    hasFamily: false
  },

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 0 })
    }

    const hasLogin = app.checkLogin()
    const hasFamily = app.checkFamily()

    this.setData({
      hasLogin,
      hasFamily,
      userInfo: app.globalData.userInfo,
      familyInfo: app.globalData.familyInfo
    })

    if (hasLogin && hasFamily) {
      this.loadDishes()
      this.loadTodayOrders()
    }
  },

  // 加载菜品列表
  async loadDishes() {
    try {
      const familyId = app.globalData.familyInfo.id
      const dishes = await app.request({
        url: `/api/dish/list/${familyId}`
      })
      this.setData({ dishes: dishes || [] })
    } catch (err) {
      console.error('加载菜品失败', err)
    }
  },

  // 加载今日点餐记录
  async loadTodayOrders() {
    try {
      const familyId = app.globalData.familyInfo.id
      const result = await app.request({
        url: `/api/order/today/${familyId}`
      })
      const orders = result.orders || []
      const orderItems = result.orderItems || {}

      this.setData({ todayOrders: orders, orderItems })
    } catch (err) {
      console.error('加载今日点餐失败', err)
    }
  },

  // 切换餐次
  switchMealType(e) {
    const type = parseInt(e.currentTarget.dataset.type)
    this.setData({
      currentMealType: type,
      selectedDishes: [],
      selectedMap: {}
    })
  },

  // 选择/取消菜品
  toggleDish(e) {
    const dishId = parseInt(e.currentTarget.dataset.id)
    let selected = [...this.data.selectedDishes]
    let selectedMap = { ...this.data.selectedMap }

    const index = selected.indexOf(dishId)
    if (index > -1) {
      selected.splice(index, 1)
      delete selectedMap[dishId]
    } else {
      selected.push(dishId)
      selectedMap[dishId] = true
    }

    this.setData({
      selectedDishes: selected,
      selectedMap: selectedMap
    })
  },

  // 提交点餐
  async submitOrder() {
    if (this.data.selectedDishes.length === 0) {
      wx.showToast({ title: '请先选择菜品', icon: 'none' })
      return
    }

    if (this.data.submitting) return
    this.setData({ submitting: true })

    try {
      const today = new Date()
      const mealDate = today.getFullYear() + '-' +
        String(today.getMonth() + 1).padStart(2, '0') + '-' +
        String(today.getDate()).padStart(2, '0')

      await app.request({
        url: '/api/order/create',
        method: 'POST',
        data: {
          familyId: app.globalData.familyInfo.id,
          userId: app.globalData.userInfo.id,
          mealDate: mealDate,
          mealType: this.data.currentMealType,
          dishIds: this.data.selectedDishes
        }
      })

      this.setData({
        selectedDishes: [],
        selectedMap: {},
        submitting: false
      })
      await this.loadTodayOrders()
      wx.showToast({ title: '点餐成功', icon: 'success' })
    } catch (err) {
      console.error('点餐失败', err)
      this.setData({ submitting: false })
    }
  },

  // 跳转登录
  goLogin() {
    wx.switchTab({ url: '/pages/mine/mine' })
  },

  // 跳转家庭设置
  goFamily() {
    wx.navigateTo({ url: '/pages/family/family' })
  },

  // 跳转点餐记录
  goToOrder() {
    wx.navigateTo({ url: '/pages/order/order' })
  },

  onPullDownRefresh() {
    Promise.all([this.loadDishes(), this.loadTodayOrders()]).then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
