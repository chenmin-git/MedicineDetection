const { request, getCurrentUser, requireLogin } = require("../../utils/request");

Page({
  data: {
    cartItems: [],
    totalAmount: "0.00",
  },

  onShow() {
    if (!requireLogin()) {
      return;
    }
    // 同步自定义 tabBar 选中态
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 2 });
    }
    this.loadCart();
  },

  async loadCart() {
    if (!requireLogin()) {
      return;
    }
    try {
      const res = await request({
        url: "/mall/cart",
        data: {
          username: getCurrentUser(),
        },
      });
      const cartItems = (res.data || []).map((item) => ({
        ...item,
        selected: Number(item.selected) === 1,
      }));
      this.setData({ cartItems });
      this.calculateTotal();
    } catch (error) {
      console.error(error);
    }
  },

  calculateTotal() {
    const total = this.data.cartItems
      .filter((item) => item.selected)
      .reduce((sum, item) => sum + Number(item.lineTotal || 0), 0);
    this.setData({
      totalAmount: total.toFixed(2),
    });
  },

  async toggleSelect(e) {
    if (!requireLogin()) {
      return;
    }
    const item = this.data.cartItems[e.currentTarget.dataset.index];
    try {
      await request({
        url: "/mall/cart/update",
        method: "POST",
        data: {
          id: item.id,
          selected: item.selected ? 0 : 1,
        },
      });
      this.loadCart();
    } catch (error) {
      console.error(error);
    }
  },

  async changeQuantity(e) {
    if (!requireLogin()) {
      return;
    }
    const item = this.data.cartItems[e.currentTarget.dataset.index];
    const nextQuantity = Math.max(1, Number(item.quantity) + Number(e.currentTarget.dataset.step));
    try {
      await request({
        url: "/mall/cart/update",
        method: "POST",
        data: {
          id: item.id,
          quantity: nextQuantity,
        },
      });
      this.loadCart();
    } catch (error) {
      console.error(error);
    }
  },

  async removeItem(e) {
    if (!requireLogin()) {
      return;
    }
    const item = this.data.cartItems[e.currentTarget.dataset.index];
    try {
      await request({
        url: `/mall/cart/${item.id}`,
        method: "DELETE",
      });
      wx.showToast({ title: "已移除", icon: "success" });
      this.loadCart();
    } catch (error) {
      console.error(error);
    }
  },

  checkout() {
    if (!requireLogin()) {
      return;
    }
    const selectedItems = this.data.cartItems.filter((item) => item.selected);
    if (!selectedItems.length) {
      wx.showToast({ title: "请先选择药品", icon: "none" });
      return;
    }
    wx.setStorageSync("checkoutPayload", {
      source: "cart",
      cartIds: selectedItems.map((item) => item.id),
      items: selectedItems,
    });
    wx.navigateTo({
      url: "/pages/checkout/index",
    });
  },
});
