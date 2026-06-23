const { request, getCurrentUser, requireLogin } = require("../../utils/request");

Page({
  data: {
    title: "查找结果",
    summary: "",
    products: [],
    detectedLabels: [],
    prediction: null,
    mode: "",
  },

  onLoad(options) {
    if (!requireLogin()) {
      return;
    }
    this.loadResult(options || {});
  },

  async loadResult(options) {
    if (!requireLogin()) {
      return;
    }
    const mode = options.mode || "";
    this.setData({ mode });
    if (mode === "photo") {
      const cacheKey = options.cacheKey || "mallPhotoResult";
      const cached = wx.getStorageSync(cacheKey);
      if (cached) {
        this.applyResult(cached, "图片查找结果", mode);
        return;
      }
      wx.showToast({ title: "图片结果已失效，请重新拍照", icon: "none" });
      return;
    }

    try {
      const keyword = decodeURIComponent(options.keyword || "");
      const symptom = decodeURIComponent(options.symptom || "");
      const isAllMode = mode === "all";
      const res = await request({
        url: "/mall/products",
        data: {
          keyword: isAllMode ? "" : keyword,
          symptom: isAllMode ? "" : symptom,
        },
        showLoading: true,
        loadingText: isAllMode ? "加载中" : "查询中",
      });
      const products = res.data || [];
      const title = this.getResultTitle(mode);
      this.applyResult(
        {
          summary: this.buildSummary(mode, keyword, symptom, products.length),
          products,
        },
        title,
        mode
      );
    } catch (error) {
      console.error(error);
    }
  },

  getResultTitle(mode) {
    if (mode === "symptom") {
      return "按症状查找";
    }
    if (mode === "all") {
      return "全部药品";
    }
    return "搜索结果";
  },

  buildSummary(mode, keyword, symptom, total) {
    if (mode === "all") {
      return `当前已同步 ${total} 条门店在售药品数据。`;
    }
    if (mode === "symptom") {
      return total
        ? `已根据症状“${symptom}”查询到 ${total} 款真实药品。`
        : `未查询到与症状“${symptom}”相关的药品。`;
    }
    return total
      ? `已根据关键词“${keyword}”查询到 ${total} 款真实药品。`
      : `未查询到与关键词“${keyword}”匹配的药品。`;
  },

  applyResult(result, title, mode) {
    let summary = result.summary || "";
    if (mode === "photo" && summary) {
      summary = "已根据图片为你匹配到以下可购药材。";
    }
    this.setData({
      title,
      summary,
      products: result.products || [],
      detectedLabels: result.detectedLabels || [],
      prediction: result.prediction || null,
    });
  },

  async addToCart(e) {
    const product = this.data.products[e.currentTarget.dataset.index];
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
    const product = this.data.products[e.currentTarget.dataset.index];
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
