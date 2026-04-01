const app = getApp()

Page({
  data: {
    wishes: [],
    isOwner: false,
    userInfo: null,
    showAddModal: false,
    newWish: {
      name: '',
      reason: ''
    }
  },

  onLoad() {
    this.setData({ 
      isOwner: app.isOwner(),
      userInfo: app.globalData.userInfo
    })
  },

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 2 })
    }
    // 刷新用户信息（可能在其他页面登录了）
    this.setData({
      isOwner: app.isOwner(),
      userInfo: app.globalData.userInfo
    })
    if (app.checkFamily()) {
      this.loadWishes()
    }
  },

  async loadWishes() {
    try {
      const familyId = app.globalData.familyInfo.id
      const wishes = await app.request({
        url: `/api/wish/list/${familyId}`
      })
      this.setData({ wishes: wishes || [] })
    } catch (err) {
      console.error('加载心愿失败', err)
    }
  },

  // 显示添加弹窗
  showAdd() {
    this.setData({ 
      showAddModal: true,
      newWish: { name: '', reason: '' }
    })
  },

  hideModal() {
    this.setData({ showAddModal: false })
  },

  inputName(e) {
    this.setData({ 'newWish.name': e.detail.value })
  },

  inputReason(e) {
    this.setData({ 'newWish.reason': e.detail.value })
  },

  // 提交心愿
  async submitWish() {
    if (!this.data.newWish.name.trim()) {
      wx.showToast({ title: '请输入菜名', icon: 'none' })
      return
    }

    try {
      await app.request({
        url: '/api/wish/submit',
        method: 'POST',
        data: {
          familyId: app.globalData.familyInfo.id,
          userId: app.globalData.userInfo.id,
          name: this.data.newWish.name,
          reason: this.data.newWish.reason
        }
      })

      wx.showToast({ title: '提交成功', icon: 'success' })
      this.hideModal()
      this.loadWishes()
    } catch (err) {
      console.error('提交失败', err)
    }
  },

  // 通过心愿（添加到菜单）
  async approveWish(e) {
    const id = e.currentTarget.dataset.id
    const name = e.currentTarget.dataset.name

    wx.showModal({
      title: '添加到菜单',
      content: `确定将"${name}"添加到菜单吗？`,
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: `/api/wish/approve/${id}`,
              method: 'POST',
              data: { category: '家常菜' }
            })
            wx.showToast({ title: '已添加到菜单', icon: 'success' })
            this.loadWishes()
          } catch (err) {
            console.error('操作失败', err)
          }
        }
      }
    })
  },

  // 拒绝心愿
  async rejectWish(e) {
    const id = e.currentTarget.dataset.id

    try {
      await app.request({
        url: `/api/wish/reject/${id}`,
        method: 'POST'
      })
      wx.showToast({ title: '已拒绝', icon: 'success' })
      this.loadWishes()
    } catch (err) {
      console.error('操作失败', err)
    }
  },

  // 删除心愿
  deleteWish(e) {
    const id = e.currentTarget.dataset.id

    wx.showModal({
      title: '确认删除',
      content: '确定要删除这个心愿吗？',
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: `/api/wish/${id}`,
              method: 'DELETE'
            })
            wx.showToast({ title: '删除成功', icon: 'success' })
            this.loadWishes()
          } catch (err) {
            console.error('删除失败', err)
          }
        }
      }
    })
  },

  onPullDownRefresh() {
    this.loadWishes().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
