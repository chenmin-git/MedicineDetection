const { request, uploadFileRequest, getCurrentUser, requireLogin } = require("../../utils/request");
const ai = require("../../utils/ai");
const md = require("../../utils/markdown");

Page({
  data: {
    tabs: [
      { label: "全部", value: "" },
      { label: "待支付", value: "待支付" },
      { label: "待审核", value: "待审核" },
      { label: "待发货", value: "待发货" },
      { label: "已发货", value: "已发货" },
      { label: "已完成", value: "已完成" },
      { label: "已拒绝", value: "已拒绝" },
    ],
    activeStatus: "",
    orders: [],
  },

  onShow() {
    if (!requireLogin()) {
      return;
    }
    // 同步自定义 tabBar 选中态
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 3 });
    }
    this.loadOrders();
  },

  async loadOrders() {
    if (!requireLogin()) {
      return;
    }
    try {
      const res = await request({
        url: "/mall/orders",
        data: {
          username: getCurrentUser(),
          status: this.data.activeStatus,
        },
      });
      const orders = (res.data || []).map((order) => ({
        ...order,
        statusClass: this.getStatusClass(order.status),
        riskSummaryText: (order.riskSummary || "").replace(/^(智能识别风险|DeepSeek 模拟审方)[:：]?/, ""),
        items: (order.items || []).map((item) => ({
          ...item,
          receiptStatus: item.unlockStatus === "已解锁" ? "已验收" : "待验收",
        })),
      }));
      this.setData({
        orders,
      });
    } catch (error) {
      console.error(error);
    }
  },

  getStatusClass(status) {
    if (status === "待支付") return "status-pay";
    if (status === "待审核") return "status-pending";
    if (status === "待发货") return "status-ready";
    if (status === "已发货" || status === "已完成") return "status-shipped";
    if (status === "已拒绝") return "status-rejected";
    return "";
  },

  switchTab(e) {
    this.setData({
      activeStatus: e.currentTarget.dataset.status,
    });
    this.loadOrders();
  },

  // 智能识别风险：取该订单药品，调用 AI 实时分析配伍禁忌与用药风险
  async analyzeRisk(e) {
    const index = e.currentTarget.dataset.index;
    const order = this.data.orders[index];
    if (!order) {
      return;
    }
    const names = (order.items || []).map((item) => item.productName).filter(Boolean);
    if (!names.length) {
      wx.showToast({ title: "暂无药品信息", icon: "none" });
      return;
    }
    this.setData({ [`orders[${index}].riskLoading`]: true });
    try {
      const prompt = `请分析以下中药材同时服用的配伍禁忌、用药风险与注意事项：${names.join("、")}。`;
      const reply = await ai.chat([{ role: "user", content: prompt }], { system: ai.RISK_PROMPT });
      const text = reply || "未获取到分析结果";
      this.setData({
        [`orders[${index}].aiRisk`]: text,
        [`orders[${index}].aiRiskHtml`]: md.mdToHtml(text),
        [`orders[${index}].riskLoading`]: false,
      });
    } catch (err) {
      this.setData({ [`orders[${index}].riskLoading`]: false });
      if (err && err.type === "auth") {
        wx.showToast({ title: err.msg, icon: "none" });
        ai.openSetting();
      } else {
        wx.showToast({ title: (err && err.msg) || "分析失败", icon: "none" });
      }
    }
  },

  copyShipping(e) {
    const shippingNo = e.currentTarget.dataset.shipping;
    if (!shippingNo) {
      return;
    }
    wx.setClipboardData({
      data: shippingNo,
    });
  },

  async payOrder(e) {
    if (!requireLogin()) {
      return;
    }
    const orderId = e.currentTarget.dataset.id;
    try {
      await request({
        url: "/mall/orders/pay",
        method: "POST",
        data: {
          orderId,
          username: getCurrentUser(),
        },
        showLoading: true,
        loadingText: "支付中",
      });
      wx.showToast({
        title: "支付成功",
        icon: "success",
      });
      this.loadOrders();
    } catch (error) {
      console.error(error);
    }
  },

  async submitUnlock(scanContent) {
    await request({
      url: "/mall/orders/unlock",
      method: "POST",
      data: {
        username: getCurrentUser(),
        scanContent,
      },
      showLoading: true,
      loadingText: "确认中",
    });
    wx.showToast({
      title: "已确认收货",
      icon: "success",
    });
    this.loadOrders();
  },

  async submitUnlockByImage(filePath) {
    await uploadFileRequest({
      url: "/mall/orders/unlock/upload",
      filePath,
      name: "file",
      formData: {
        username: getCurrentUser(),
      },
      showLoading: true,
      loadingText: "识别中",
    });
    wx.showToast({
      title: "已确认收货",
      icon: "success",
    });
    this.loadOrders();
  },

  startCameraScan() {
    wx.scanCode({
      onlyFromCamera: false,
      scanType: ["qrCode"],
      success: async (scanRes) => {
        try {
          await this.submitUnlock(scanRes.result);
        } catch (error) {
          console.error(error);
        }
      },
      fail: (error) => {
        if (error && typeof error.errMsg === "string" && error.errMsg.includes("cancel")) {
          return;
        }
        wx.showToast({
          title: "没有识别到二维码",
          icon: "none",
        });
      },
    });
  },

  chooseUnlockImage() {
    wx.chooseImage({
      count: 1,
      sizeType: ["original", "compressed"],
      sourceType: ["album"],
      success: async (res) => {
        const filePath = (res.tempFilePaths || [])[0];
        if (!filePath) {
          wx.showToast({
            title: "请选择二维码图片",
            icon: "none",
          });
          return;
        }
        try {
          await this.submitUnlockByImage(filePath);
        } catch (error) {
          console.error(error);
        }
      },
      fail: (error) => {
        if (error && typeof error.errMsg === "string" && error.errMsg.includes("cancel")) {
          return;
        }
        wx.showToast({
          title: "图片选择失败",
          icon: "none",
        });
      },
    });
  },

  scanUnlock(e) {
    if (!requireLogin()) {
      return;
    }
    const orderIndex = e.currentTarget.dataset.orderIndex;
    const itemIndex = e.currentTarget.dataset.itemIndex;
    const item = this.data.orders[orderIndex].items[itemIndex];
    if (!item || item.unlockStatus === "已解锁") {
      return;
    }
    wx.showActionSheet({
      itemList: ["直接扫码", "上传二维码图片"],
      success: (res) => {
        if (res.tapIndex === 0) {
          this.startCameraScan();
          return;
        }
        this.chooseUnlockImage();
      },
    });
  },
});
