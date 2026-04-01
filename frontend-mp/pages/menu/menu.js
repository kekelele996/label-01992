const app = getApp()

Page({
  data: {
    dishes: [],
    categories: ['全部', '荤菜', '素菜', '家常菜'],
    currentCategory: '全部',
    isOwner: false,
    showAddModal: false,
    newDish: {
      name: '',
      category: '家常菜',
      description: ''
    }
  },

  onLoad() {
    this.setData({ isOwner: app.isOwner() })
  },

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: 1 })
    }
    // 每次显示时刷新权限（用户可能刚登录或切换账号）
    this.setData({ isOwner: app.isOwner() })
    if (app.checkFamily()) {
      this.loadDishes()
    }
  },

  async loadDishes() {
    try {
      const familyId = app.globalData.familyInfo.id
      const dishes = await app.request({
        url: `/api/dish/list/${familyId}`
      })
      this.setData({ dishes: dishes || [] })
    } catch (err) {
      console.error('加载菜单失败', err)
    }
  },

  // 切换分类
  switchCategory(e) {
    const category = e.currentTarget.dataset.category
    this.setData({ currentCategory: category })
  },

  // 获取过滤后的菜品
  getFilteredDishes() {
    if (this.data.currentCategory === '全部') {
      return this.data.dishes
    }
    return this.data.dishes.filter(d => d.category === this.data.currentCategory)
  },

  // 显示添加弹窗
  showAdd() {
    this.setData({ 
      showAddModal: true,
      newDish: { name: '', category: '家常菜', description: '' }
    })
  },

  // 隐藏弹窗
  hideModal() {
    this.setData({ showAddModal: false })
  },

  // 输入菜名
  inputName(e) {
    this.setData({ 'newDish.name': e.detail.value })
  },

  // 输入描述
  inputDesc(e) {
    this.setData({ 'newDish.description': e.detail.value })
  },

  // 选择分类
  selectCategory(e) {
    const category = e.currentTarget.dataset.category
    this.setData({ 'newDish.category': category })
  },

  // 添加菜品
  async addDish() {
    if (!this.data.newDish.name.trim()) {
      wx.showToast({ title: '请输入菜名', icon: 'none' })
      return
    }

    try {
      await app.request({
        url: '/api/dish/add',
        method: 'POST',
        data: {
          familyId: app.globalData.familyInfo.id,
          name: this.data.newDish.name,
          category: this.data.newDish.category,
          description: this.data.newDish.description
        }
      })

      wx.showToast({ title: '添加成功', icon: 'success' })
      this.hideModal()
      this.loadDishes()
    } catch (err) {
      console.error('添加失败', err)
    }
  },

  // 删除菜品
  deleteDish(e) {
    const id = e.currentTarget.dataset.id
    const name = e.currentTarget.dataset.name

    wx.showModal({
      title: '确认删除',
      content: `确定要删除"${name}"吗？`,
      success: async (res) => {
        if (res.confirm) {
          try {
            await app.request({
              url: `/api/dish/${id}`,
              method: 'DELETE'
            })
            wx.showToast({ title: '删除成功', icon: 'success' })
            this.loadDishes()
          } catch (err) {
            console.error('删除失败', err)
          }
        }
      }
    })
  },

  onPullDownRefresh() {
    this.loadDishes().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
