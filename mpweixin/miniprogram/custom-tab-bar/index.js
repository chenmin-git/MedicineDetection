Component({
  data: {
    selected: 0,
    // tab 列表：图标使用本地 SVG，普通态棕色、选中态深绿
    list: [
      {
        pagePath: 'pages/home/index',
        text: '首页',
        iconPath: '/images/tabbar/home.svg',
        selectedIconPath: '/images/tabbar/home-active.svg',
      },
      {
        pagePath: 'pages/camera/index',
        text: '图片查药',
        iconPath: '/images/tabbar/scan.svg',
        selectedIconPath: '/images/tabbar/scan-active.svg',
      },
      {
        pagePath: 'pages/cart/index',
        text: '购物车',
        iconPath: '/images/tabbar/cart.svg',
        selectedIconPath: '/images/tabbar/cart-active.svg',
      },
      {
        pagePath: 'pages/orders/index',
        text: '订单',
        iconPath: '/images/tabbar/order.svg',
        selectedIconPath: '/images/tabbar/order-active.svg',
      },
      {
        pagePath: 'pages/mine/index',
        text: '我的',
        iconPath: '/images/tabbar/mine.svg',
        selectedIconPath: '/images/tabbar/mine-active.svg',
      },
    ],
  },
  methods: {
    // 点击切换 tab；switchTab 需要以 / 开头的绝对路径
    switchTab(e) {
      const path = e.currentTarget.dataset.path;
      wx.switchTab({ url: '/' + path });
    },
  },
});
