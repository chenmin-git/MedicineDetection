App({
  onLaunch() {
    const mallUserName = wx.getStorageSync("mallUserName") || "";
    this.globalData = {
      apiBase: "http://127.0.0.1:9999",
      mallUserName,
    };
  },
});
