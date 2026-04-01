Component({
  data: {
    selected: 0,
    list: [
      { pagePath: "/pages/index/index", text: "首页", icon: "🏠" },
      { pagePath: "/pages/menu/menu", text: "菜单", icon: "📋" },
      { pagePath: "/pages/wish/wish", text: "心愿", icon: "💫" },
      { pagePath: "/pages/mine/mine", text: "我的", icon: "👤" }
    ]
  },

  methods: {
    switchTab(e) {
      const data = e.currentTarget.dataset
      const url = data.path
      wx.switchTab({ url })
    }
  }
})
