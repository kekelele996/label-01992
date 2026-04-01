const app = getApp()

Page({
  data: {
    periodType: 'week',
    statistics: null,
    dateRangeText: '',
    loading: false,
    activeTab: 'overview',
    chartData: null
  },

  onLoad() {
    if (!app.isOwner()) {
      wx.showModal({
        title: '权限不足',
        content: '只有家庭主人可以查看统计数据',
        showCancel: false,
        success: () => {
          wx.navigateBack()
        }
      })
      return
    }
    this.loadStatistics()
  },

  onShow() {
    if (app.isOwner() && app.checkFamily()) {
      this.loadStatistics()
    }
  },

  switchPeriod(e) {
    const periodType = e.currentTarget.dataset.type
    this.setData({ periodType })
    this.loadStatistics()
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    if (tab === 'chart') {
      setTimeout(() => this.drawCharts(), 100)
    }
  },

  async loadStatistics() {
    if (!app.checkFamily()) return

    this.setData({ loading: true })
    try {
      const familyId = app.globalData.familyInfo.id
      const { periodType } = this.data
      const api = periodType === 'week' ? 'weekly' : 'monthly'
      
      const statistics = await app.request({
        url: `/api/statistics/${api}/${familyId}`
      })

      this.processStatisticsData(statistics)
    } catch (err) {
      console.error('加载统计失败', err)
      wx.showToast({ title: '加载统计失败', icon: 'none' })
    } finally {
      this.setData({ loading: false })
    }
  },

  processStatisticsData(statistics) {
    if (!statistics) {
      this.setData({ statistics: null, dateRangeText: '' })
      return
    }

    const dateRangeText = `${statistics.startDate} 至 ${statistics.endDate}`

    statistics.dailyStats = statistics.dailyStats.map(day => ({
      ...day,
      breakfastDishesText: day.breakfastDishes && day.breakfastDishes.length > 0 
        ? day.breakfastDishes.join('、') 
        : '',
      lunchDishesText: day.lunchDishes && day.lunchDishes.length > 0 
        ? day.lunchDishes.join('、') 
        : '',
      dinnerDishesText: day.dinnerDishes && day.dinnerDishes.length > 0 
        ? day.dinnerDishes.join('、') 
        : ''
    }))

    this.setData({ statistics, dateRangeText }, () => {
      if (this.data.activeTab === 'chart') {
        setTimeout(() => this.drawCharts(), 100)
      }
    })
  },

  drawCharts() {
    const { statistics } = this.data
    if (!statistics) return

    this.drawRankChart(statistics.dishRankings.slice(0, 5))
    this.drawMealTypeChart(statistics.mealTypeStats)
  },

  drawRankChart(rankings) {
    if (!rankings || rankings.length === 0) return

    const query = wx.createSelectorQuery()
    query.select('#rankChart')
      .fields({ node: true, size: true })
      .exec((res) => {
        const canvas = res[0].node
        const ctx = canvas.getContext('2d')

        const dpr = wx.getSystemInfoSync().pixelRatio
        canvas.width = res[0].width * dpr
        canvas.height = res[0].height * dpr
        ctx.scale(dpr, dpr)

        const width = res[0].width
        const height = res[0].height
        const padding = 60
        const chartWidth = width - padding * 2
        const barHeight = 25
        const barGap = 15
        const startY = 40

        ctx.clearRect(0, 0, width, height)

        ctx.fillStyle = '#333'
        ctx.font = 'bold 14px sans-serif'
        ctx.fillText('菜品排行 TOP5', 20, 25)

        const maxCount = Math.max(...rankings.map(r => r.orderCount), 1)

        rankings.forEach((dish, index) => {
          const y = startY + index * (barHeight + barGap)
          const barWidth = (dish.orderCount / maxCount) * (chartWidth - 80)

          ctx.fillStyle = '#FFE0B2'
          ctx.fillRect(padding, y, barWidth, barHeight)

          ctx.fillStyle = '#E85D04'
          ctx.fillRect(padding, y, 4, barHeight)

          ctx.fillStyle = '#666'
          ctx.font = '12px sans-serif'
          ctx.textAlign = 'right'
          ctx.fillText(dish.dishName, padding - 10, y + 17)

          ctx.fillStyle = '#E85D04'
          ctx.textAlign = 'left'
          ctx.fillText(`${dish.orderCount}次`, padding + barWidth + 10, y + 17)
        })
      })
  },

  drawMealTypeChart(mealTypeStats) {
    if (!mealTypeStats) return

    const query = wx.createSelectorQuery()
    query.select('#mealChart')
      .fields({ node: true, size: true })
      .exec((res) => {
        const canvas = res[0].node
        const ctx = canvas.getContext('2d')

        const dpr = wx.getSystemInfoSync().pixelRatio
        canvas.width = res[0].width * dpr
        canvas.height = res[0].height * dpr
        ctx.scale(dpr, dpr)

        const width = res[0].width
        const height = res[0].height
        const centerX = width / 2
        const centerY = height / 2 + 10
        const radius = Math.min(width, height) / 2 - 50

        ctx.clearRect(0, 0, width, height)

        ctx.fillStyle = '#333'
        ctx.font = 'bold 14px sans-serif'
        ctx.fillText('餐次分布', 20, 25)

        const total = Object.values(mealTypeStats).reduce((a, b) => a + b, 0)
        if (total === 0) {
          ctx.fillStyle = '#999'
          ctx.font = '12px sans-serif'
          ctx.textAlign = 'center'
          ctx.fillText('暂无数据', centerX, centerY)
          return
        }

        const colors = { '早餐': '#FFB74D', '午餐': '#FF8A65', '晚餐': '#E85D04' }
        const labels = Object.keys(mealTypeStats)
        
        let startAngle = -Math.PI / 2

        labels.forEach(label => {
          const value = mealTypeStats[label]
          const sliceAngle = (value / total) * 2 * Math.PI

          ctx.beginPath()
          ctx.moveTo(centerX, centerY)
          ctx.arc(centerX, centerY, radius, startAngle, startAngle + sliceAngle)
          ctx.closePath()
          ctx.fillStyle = colors[label] || '#ccc'
          ctx.fill()

          startAngle += sliceAngle
        })

        ctx.beginPath()
        ctx.moveTo(centerX, centerY)
        ctx.arc(centerX, centerY, radius * 0.6, 0, 2 * Math.PI)
        ctx.closePath()
        ctx.fillStyle = '#fff'
        ctx.fill()

        ctx.fillStyle = '#333'
        ctx.font = 'bold 16px sans-serif'
        ctx.textAlign = 'center'
        ctx.fillText(`${total}次`, centerX, centerY - 5)
        ctx.font = '12px sans-serif'
        ctx.fillStyle = '#999'
        ctx.fillText('总点餐', centerX, centerY + 12)

        let legendX = 30
        labels.forEach(label => {
          ctx.fillStyle = colors[label] || '#ccc'
          ctx.fillRect(legendX, height - 35, 12, 12)
          ctx.fillStyle = '#666'
          ctx.font = '11px sans-serif'
          ctx.textAlign = 'left'
          ctx.fillText(`${label}: ${mealTypeStats[label]}次`, legendX + 18, height - 25)
          legendX += 90
        })
      })
  },

  onPullDownRefresh() {
    this.loadStatistics().then(() => {
      wx.stopPullDownRefresh()
    })
  }
})
