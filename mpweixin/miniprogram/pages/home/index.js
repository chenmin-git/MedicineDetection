const { request, getCurrentUser, requireLogin } = require("../../utils/request");

Page({
  data: {
    currentUser: getCurrentUser(),
    keyword: "",
    hotSymptoms: [],
    featuredProducts: [],
  },

  onLoad() {
    this.loadHomeData();
  },

  onShow() {
    if (!requireLogin()) {
      return;
    }
    // 同步自定义 tabBar 选中态
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 0 });
    }
    this.setData({
      currentUser: getCurrentUser(),
    });
  },

  onPullDownRefresh() {
    this.loadHomeData().finally(() => wx.stopPullDownRefresh());
  },

  async loadHomeData() {
    if (!requireLogin()) {
      return;
    }
    try {
      const [symptomRes, productRes] = await Promise.all([
        request({ url: "/mall/symptoms" }),
        request({ url: "/mall/products", data: { featured: 1 } }),
      ]);
      const symptoms = symptomRes.data || [];
      this.setData({
        hotSymptoms: symptoms.slice(0, 8),
        featuredProducts: (productRes.data || []).slice(0, 8),
      });
    } catch (error) {
      console.error(error);
    }
  },

  onKeywordInput(e) {
    this.setData({
      keyword: e.detail.value,
    });
  },

  searchByKeyword() {
    if (!this.data.keyword.trim()) {
      wx.showToast({ title: "请输入药名或症状", icon: "none" });
      return;
    }
    wx.navigateTo({
      url: `/pages/result/index?mode=keyword&keyword=${encodeURIComponent(this.data.keyword.trim())}`,
    });
  },

  useHotSymptom(e) {
    const symptom = e.currentTarget.dataset.symptom;
    wx.navigateTo({
      url: `/pages/result/index?mode=symptom&symptom=${encodeURIComponent(symptom)}`,
    });
  },

  openCamera() {
    wx.switchTab({
      url: "/pages/camera/index",
    });
  },

  viewAllProducts() {
    wx.navigateTo({
      url: "/pages/result/index?mode=all",
    });
  },

  // 跳转到个人中心（退出登录已移至"我的"页面）
  goMine() {
    wx.switchTab({ url: "/pages/mine/index" });
  },

  // 跳转到智能助手
  goAssistant() {
    wx.navigateTo({ url: "/pages/assistant/index" });
  },

  async addToCart(e) {
    const product = this.data.featuredProducts[e.currentTarget.dataset.index];
    try {
      await request({
        url: "/mall/cart/add",
        method: "POST",
        data: {
          username: getCurrentUser(),
          productId: product.id,
          quantity: 1,
        },
        showLoading: true,
        loadingText: "加入中",
      });
      wx.showToast({ title: "已加入购物车", icon: "success" });
    } catch (error) {
      console.error(error);
    }
  },

  buyNow(e) {
    const product = this.data.featuredProducts[e.currentTarget.dataset.index];
    wx.setStorageSync("checkoutPayload", {
      source: "buyNow",
      items: [
        {
          productId: product.id,
          quantity: 1,
          product,
        },
      ],
    });
    wx.navigateTo({
      url: "/pages/checkout/index",
    });
  },
});
