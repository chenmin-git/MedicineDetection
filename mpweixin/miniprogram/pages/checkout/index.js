const { request, getCurrentUser, requireLogin } = require("../../utils/request");

Page({
  data: {
    payload: null,
    orderResult: null,
    form: {
      receiverName: "",
      phone: "",
      address: "",
    },
  },

  onLoad() {
    if (!requireLogin()) {
      return;
    }
    const payload = wx.getStorageSync("checkoutPayload") || null;
    const form = wx.getStorageSync("mallReceiverForm") || {
      receiverName: "",
      phone: "",
      address: "",
    };
    this.setData({
      payload,
      form,
    });
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({
      [`form.${field}`]: e.detail.value,
    });
  },

  async submitOrder() {
    if (!requireLogin()) {
      return;
    }
    const { payload, form } = this.data;
    if (!payload || !(payload.items || []).length) {
      wx.showToast({ title: "没有可结算药品", icon: "none" });
      return;
    }
    if (!form.receiverName || !form.phone || !form.address) {
      wx.showToast({ title: "请完整填写收货信息", icon: "none" });
      return;
    }

    const data = {
      username: getCurrentUser(),
      receiverName: form.receiverName,
      phone: form.phone,
      address: form.address,
      cartIds: payload.source === "cart" ? payload.cartIds : [],
      items:
        payload.source === "buyNow"
          ? payload.items.map((item) => ({
              productId: item.productId,
              quantity: item.quantity,
            }))
          : [],
    };

    try {
      const res = await request({
        url: "/mall/orders/create",
        method: "POST",
        data,
        showLoading: true,
        loadingText: "提交订单中",
      });
      wx.setStorageSync("mallReceiverForm", form);
      wx.removeStorageSync("checkoutPayload");
      this.setData({
        orderResult: res.data,
      });
    } catch (error) {
      console.error(error);
    }
  },

  async payNow() {
    if (!requireLogin()) {
      return;
    }
    const { orderResult } = this.data;
    if (!orderResult || orderResult.status !== "待支付") {
      return;
    }
    try {
      const res = await request({
        url: "/mall/orders/pay",
        method: "POST",
        data: {
          orderId: orderResult.id,
          username: getCurrentUser(),
        },
        showLoading: true,
        loadingText: "支付中",
      });
      this.setData({
        orderResult: res.data,
      });
      wx.showToast({
        title: "支付成功",
        icon: "success",
      });
    } catch (error) {
      console.error(error);
    }
  },

  goOrders() {
    wx.switchTab({
      url: "/pages/orders/index",
    });
  },
});
