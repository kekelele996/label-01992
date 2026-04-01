const app = getApp()

Page({
  data: {
    orders: [],
    orderItems: {},
    selectedDate: '',
    isOwner: false
  },

  onLoad() {
    const today = new Date().toISOString().split('T')[0]
    this.setData({ 
      selectedDate: today,
      isOwner: app.isOwner()
    })
  },

  onShow() {
    this.setData({ isOwner: app.isOwner() })
    if (app.checkFamily()) {
      this.loadOrders()
    }
  },

  async loadOrders() {
    try {
      const familyId = app.globalData.familyInfo.id
      const orders = await app.request({
        url: `/api/order/list/${familyId}?date=${this.data.selectedDate}`
      })

      // 加载每个订单的明细
      const orderItems = {}
      for (const order of orders) {
        const items = await app.request({
          url: `/api/order/items/${order.id}`
        })
        orderItems[order.id] = items
      }

      this.setData({ orders, orderItems })
    } catch (err) {
      console.error('加载订单失败', err)
    }
  },

  // 选择日期
  onDateChange(e) {
    this.setData({ selectedDate: e.detail.value })
    this.loadOrders()
  },

  // 确认订单
  async confirmOrder(e) {
    const orderId = e.currentTarget.dataset.id
    try {
      await app.request({
        url: `/api/order/status/${orderId}?status=1`,
        method: 'PUT'
      })
      wx.showToast({ title: '已确认', icon: 'success' })
      this.loadOrders()
    } catch (err) {
      console.error('确认失败', err)
    }
  },

  // 完成订单
  async completeOrder(e) {
    const orderId = e.currentTarget.dataset.id
    try {
      await app.request({
        url: `/api/order/status/${orderId}?status=2`,
        method: 'PUT'
      })
      wx.showToast({ title: '已完成', icon: 'success' })
      this.loadOrders()
    } catch (err) {
      console.error('操作失败', err)
    }
  },

  getMealTypeName(type) {
    const names = { 1: '早餐', 2: '午餐', 3: '晚餐' }
    return names[type] || ''
  },

  onPullDownRefresh() {
    this.loadOrders().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
