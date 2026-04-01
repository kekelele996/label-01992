const app = getApp()

Page({
  data: {
    periodType: 'week',
    currentDate: new Date(),
    startDate: '',
    endDate: '',
    statistics: null,
    loading: false
  },

  onLoad() {
    if (!this.checkPermission()) {
      return
    }
    this.initDateRange()
    this.loadStatistics()
  },

  checkPermission() {
    if (!app.globalData.userInfo || app.globalData.userInfo.role !== 1) {
      wx.showModal({
        title: '无权限',
        content: '仅家庭主人可查看用餐统计',
        showCancel: false,
        success: () => {
          wx.navigateBack()
        }
      })
      return false
    }
    return true
  },

  onShow() {
    if (typeof this.getTabBar === 'function' && this.getTabBar()) {
      this.getTabBar().setData({ selected: -1 })
    }
  },

  initDateRange() {
    const now = new Date()
    this.calculateDateRange(now, this.data.periodType)
  },

  calculateDateRange(baseDate, periodType) {
    const year = baseDate.getFullYear()
    const month = baseDate.getMonth()
    const date = baseDate.getDate()
    const day = baseDate.getDay()

    let start, end

    if (periodType === 'week') {
      const monday = new Date(year, month, date - (day === 0 ? 6 : day - 1))
      const sunday = new Date(monday)
      sunday.setDate(monday.getDate() + 6)
      start = monday
      end = sunday
    } else {
      start = new Date(year, month, 1)
      end = new Date(year, month + 1, 0)
    }

    this.setData({
      currentDate: baseDate,
      startDate: this.formatDate(start),
      endDate: this.formatDate(end)
    })
  },

  formatDate(date) {
    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    return `${year}-${month}-${day}`
  },

  switchPeriod(e) {
    const periodType = e.currentTarget.dataset.type
    this.setData({ periodType })
    this.calculateDateRange(this.data.currentDate, periodType)
    this.loadStatistics()
  },

  prevPeriod() {
    const baseDate = new Date(this.data.currentDate)
    if (this.data.periodType === 'week') {
      baseDate.setDate(baseDate.getDate() - 7)
    } else {
      baseDate.setMonth(baseDate.getMonth() - 1)
    }
    this.calculateDateRange(baseDate, this.data.periodType)
    this.loadStatistics()
  },

  nextPeriod() {
    const baseDate = new Date(this.data.currentDate)
    if (this.data.periodType === 'week') {
      baseDate.setDate(baseDate.getDate() + 7)
    } else {
      baseDate.setMonth(baseDate.getMonth() + 1)
    }
    this.calculateDateRange(baseDate, this.data.periodType)
    this.loadStatistics()
  },

  async loadStatistics() {
    if (!app.globalData.familyInfo) {
      return
    }

    this.setData({ loading: true })

    try {
      const data = await app.request({
        url: `/api/statistics/family/${app.globalData.familyInfo.id}`,
        method: 'POST',
        data: {
          periodType: this.data.periodType,
          startDate: this.data.startDate,
          endDate: this.data.endDate
        }
      })

      data.userPreferences.forEach(user => {
        user.userNameFirstChar = user.userName ? user.userName.charAt(0) : ''
      })

      data.dailyOrders.forEach(day => {
        const dateParts = day.date.split('-')
        day.dateDay = dateParts[2]
        day.dateMonth = dateParts[1]
      })

      this.setData({ statistics: data })
      this.drawChart()
    } catch (err) {
      console.error('加载统计数据失败', err)
      wx.showToast({ title: '加载失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  drawChart() {
    if (!this.data.statistics || !this.data.statistics.dailyOrders) {
      return
    }

    const query = wx.createSelectorQuery()
    query.select('#chartCanvas')
      .fields({ node: true, size: true })
      .exec((res) => {
        if (!res[0]) return

        const canvas = res[0].node
        const ctx = canvas.getContext('2d')
        const dpr = wx.getSystemInfoSync().pixelRatio
        canvas.width = res[0].width * dpr
        canvas.height = res[0].height * dpr
        ctx.scale(dpr, dpr)

        this.renderChart(ctx, res[0].width, res[0].height)
      })
  },

  renderChart(ctx, width, height) {
    const padding = { top: 30, right: 20, bottom: 40, left: 40 }
    const chartWidth = width - padding.left - padding.right
    const chartHeight = height - padding.top - padding.bottom

    const dailyOrders = this.data.statistics.dailyOrders
    const maxCount = Math.max(...dailyOrders.map(d => d.totalOrders), 1)

    ctx.clearRect(0, 0, width, height)

    ctx.strokeStyle = '#E5E7EB'
    ctx.lineWidth = 1
    for (let i = 0; i <= 4; i++) {
      const y = padding.top + (chartHeight / 4) * i
      ctx.beginPath()
      ctx.moveTo(padding.left, y)
      ctx.lineTo(width - padding.right, y)
      ctx.stroke()
    }

    const barWidth = chartWidth / dailyOrders.length * 0.6
    const barGap = chartWidth / dailyOrders.length * 0.4

    dailyOrders.forEach((item, index) => {
      const x = padding.left + index * (barWidth + barGap) + barGap / 2
      const barHeight = (item.totalOrders / maxCount) * chartHeight
      const y = padding.top + chartHeight - barHeight

      const gradient = ctx.createLinearGradient(x, y, x, padding.top + chartHeight)
      gradient.addColorStop(0, '#E85D04')
      gradient.addColorStop(1, '#FFBA08')
      ctx.fillStyle = gradient

      ctx.beginPath()
      ctx.roundRect(x, y, barWidth, barHeight, 4)
      ctx.fill()

      ctx.fillStyle = '#6B7280'
      ctx.font = '10px sans-serif'
      ctx.textAlign = 'center'
      const date = new Date(item.date)
      ctx.fillText(`${date.getMonth() + 1}/${date.getDate()}`, x + barWidth / 2, height - padding.bottom + 20)
    })

    ctx.fillStyle = '#374151'
    ctx.font = 'bold 14px sans-serif'
    ctx.textAlign = 'center'
    ctx.fillText('每日点餐数量', width / 2, 20)
  }
})
