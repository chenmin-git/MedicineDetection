const { request, getCurrentUser, requireLogin, clearCurrentUser } = require("../../utils/request");

Page({
  data: {
    currentUser: getCurrentUser(),
    // 各状态订单数量统计，用于个人中心订单概览（键用英文，避免 WXML 绑定中文报错）
    stats: { pendingPay: 0, pendingReview: 0, pendingShip: 0, done: 0 },
    totalOrders: 0,
  },

  onShow() {
    if (!requireLogin()) {
      return;
    }
    // 同步自定义 tabBar 选中态（我的为第 5 个，下标 4）
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 4 });
    }
    this.setData({ currentUser: getCurrentUser() });
    this.loadStats();
  },

  // 拉取当前账号全部订单并按状态汇总数量
  async loadStats() {
    try {
      const res = await request({
        url: "/mall/orders",
        data: { username: getCurrentUser(), status: "" },
      });
      const orders = res.data || [];
      // 中文订单状态映射到英文统计键
      const statusKeyMap = {
        待支付: "pendingPay",
        待审核: "pendingReview",
        待发货: "pendingShip",
        已完成: "done",
      };
      const stats = { pendingPay: 0, pendingReview: 0, pendingShip: 0, done: 0 };
      orders.forEach((order) => {
        const key = statusKeyMap[order.status];
        if (key) {
          stats[key] += 1;
        }
      });
      this.setData({ stats, totalOrders: orders.length });
    } catch (error) {
      console.error(error);
    }
  },

  goOrders() {
    wx.switchTab({ url: "/pages/orders/index" });
  },

  goCart() {
    wx.switchTab({ url: "/pages/cart/index" });
  },

  goAssistant() {
    wx.navigateTo({ url: "/pages/assistant/index" });
  },

  showAddress() {
    wx.showToast({ title: "收货信息在下单结算时填写", icon: "none" });
  },

  showAbout() {
    wx.showModal({
      title: "关于本草药房",
      content: "本草药房 · 中药材识别与在线选购小程序，下单后由药师审核发货。",
      showCancel: false,
      confirmText: "知道了",
    });
  },

  handleLogout() {
    wx.showModal({
      title: "退出登录",
      content: "确认退出当前账号吗？",
      success: (res) => {
        if (!res.confirm) {
          return;
        }
        clearCurrentUser();
        wx.removeStorageSync("checkoutPayload");
        wx.removeStorageSync("mallReceiverForm");
        wx.removeStorageSync("mallPhotoResult");
        wx.reLaunch({ url: "/pages/auth/index" });
      },
    });
  },
});
