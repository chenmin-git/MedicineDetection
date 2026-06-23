const { request, uploadImage, getCurrentUser, requireLogin } = require("../../utils/request");

Page({
  data: {
    imagePath: "",
    detecting: false,
    tips: [
      "尽量让药品主体完整入镜，避免反光和遮挡。",
      "一次上传一张图片，查询完成后会展示可购商品。",
      "收货后可在订单页扫码确认，查看验收状态。",
    ],
  },

  onShow() {
    requireLogin();
    // 同步自定义 tabBar 选中态
    if (typeof this.getTabBar === "function" && this.getTabBar()) {
      this.getTabBar().setData({ selected: 1 });
    }
  },

  chooseImage() {
    if (!requireLogin()) {
      return;
    }
    wx.chooseMedia({
      count: 1,
      mediaType: ["image"],
      sourceType: ["camera", "album"],
      success: (res) => {
        const file = (res.tempFiles || [])[0];
        if (!file) {
          return;
        }
        this.setData({
          imagePath: file.tempFilePath,
        });
      },
    });
  },

  async startRecognition() {
    if (!requireLogin()) {
      return;
    }
    if (!this.data.imagePath) {
      wx.showToast({ title: "请先拍照或选择图片", icon: "none" });
      return;
    }
    this.setData({ detecting: true });
    try {
      const imageUrl = await uploadImage(this.data.imagePath);
      const res = await request({
        url: "/mall/recommend/photo",
        method: "POST",
        data: {
          username: getCurrentUser(),
          inputImg: imageUrl,
          weight: "best.pt",
          conf: "0.4",
        },
        showLoading: true,
        loadingText: "图片查询中",
      });
      wx.setStorageSync("mallPhotoResult", res.data);
      wx.navigateTo({
        url: "/pages/result/index?mode=photo&cacheKey=mallPhotoResult",
      });
    } catch (error) {
      console.error(error);
    } finally {
      this.setData({ detecting: false });
    }
  },
});
