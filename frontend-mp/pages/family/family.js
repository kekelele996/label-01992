const app = getApp()

Page({
  data: {
    familyInfo: null,
    members: [],
    familyName: '',
    inviteCode: '',
    showCreateModal: false,
    showJoinModal: false
  },

  onShow() {
    if (app.checkFamily()) {
      this.loadFamilyInfo()
    }
    this.setData({ familyInfo: app.globalData.familyInfo })
  },

  async loadFamilyInfo() {
    try {
      const userId = app.globalData.userInfo.id
      const data = await app.request({
        url: `/api/user/family/${userId}`
      })
      
      if (data) {
        this.setData({
          familyInfo: data.family,
          members: data.members || []
        })
        app.setFamilyInfo(data.family)
      }
    } catch (err) {
      console.error('加载家庭信息失败', err)
    }
  },

  // 显示创建弹窗
  showCreate() {
    this.setData({ showCreateModal: true, familyName: '' })
  },

  // 显示加入弹窗
  showJoin() {
    this.setData({ showJoinModal: true, inviteCode: '' })
  },

  hideModal() {
    this.setData({ showCreateModal: false, showJoinModal: false })
  },

  inputFamilyName(e) {
    this.setData({ familyName: e.detail.value })
  },

  inputInviteCode(e) {
    this.setData({ inviteCode: e.detail.value })
  },

  // 创建家庭
  async createFamily() {
    if (!this.data.familyName.trim()) {
      wx.showToast({ title: '请输入家庭名称', icon: 'none' })
      return
    }

    try {
      const family = await app.request({
        url: '/api/user/family/create',
        method: 'POST',
        data: {
          userId: app.globalData.userInfo.id,
          familyName: this.data.familyName
        }
      })

      app.setFamilyInfo(family)
      // 更新用户角色
      const userInfo = app.globalData.userInfo
      userInfo.role = 1
      userInfo.familyId = family.id
      app.setUserInfo(userInfo)

      this.setData({ 
        familyInfo: family,
        showCreateModal: false 
      })
      
      wx.showToast({ title: '创建成功', icon: 'success' })
      this.loadFamilyInfo()
    } catch (err) {
      console.error('创建失败', err)
    }
  },

  // 加入家庭
  async joinFamily() {
    if (!this.data.inviteCode.trim()) {
      wx.showToast({ title: '请输入邀请码', icon: 'none' })
      return
    }

    try {
      const family = await app.request({
        url: '/api/user/family/join',
        method: 'POST',
        data: {
          userId: app.globalData.userInfo.id,
          inviteCode: this.data.inviteCode.toUpperCase()
        }
      })

      app.setFamilyInfo(family)
      // 更新用户
      const userInfo = app.globalData.userInfo
      userInfo.familyId = family.id
      app.setUserInfo(userInfo)

      this.setData({ 
        familyInfo: family,
        showJoinModal: false 
      })
      
      wx.showToast({ title: '加入成功', icon: 'success' })
      this.loadFamilyInfo()
    } catch (err) {
      console.error('加入失败', err)
    }
  },

  // 复制邀请码
  copyInviteCode() {
    wx.setClipboardData({
      data: this.data.familyInfo.inviteCode,
      success: () => {
        wx.showToast({ title: '已复制', icon: 'success' })
      }
    })
  }
})
