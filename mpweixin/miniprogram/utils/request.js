function getBaseUrl() {
  const app = getApp();
  return (app && app.globalData && app.globalData.apiBase) || "http://127.0.0.1:9999";
}

function getCurrentUser() {
  const app = getApp();
  return (
    wx.getStorageSync("mallUserName") ||
    (app && app.globalData && app.globalData.mallUserName) ||
    ""
  );
}

function getCurrentUserInfo() {
  return wx.getStorageSync("mallUserInfo") || null;
}

function setCurrentUser(user) {
  const app = getApp();
  wx.setStorageSync("mallUserInfo", user || {});
  wx.setStorageSync("mallUserName", (user && user.username) || "");
  wx.setStorageSync("mallAuthToken", `mall_${(user && user.username) || "user"}_${Date.now()}`);
  if (app && app.globalData) {
    app.globalData.mallUserName = (user && user.username) || "";
  }
}

function clearCurrentUser() {
  const app = getApp();
  wx.removeStorageSync("mallUserInfo");
  wx.removeStorageSync("mallUserName");
  wx.removeStorageSync("mallAuthToken");
  if (app && app.globalData) {
    app.globalData.mallUserName = "";
  }
}

function isLoggedIn() {
  return Boolean(wx.getStorageSync("mallAuthToken") && getCurrentUser());
}

function requireLogin() {
  if (isLoggedIn()) {
    return true;
  }
  wx.showToast({
    title: "请先登录",
    icon: "none",
  });
  setTimeout(() => {
    wx.reLaunch({
      url: "/pages/auth/index",
    });
  }, 300);
  return false;
}

function request(options) {
  const {
    url,
    method = "GET",
    data = {},
    header = {},
    showLoading = false,
    loadingText = "加载中",
  } = options;

  if (showLoading) {
    wx.showLoading({ title: loadingText, mask: true });
  }

  return new Promise((resolve, reject) => {
    wx.request({
      url: `${getBaseUrl()}${url}`,
      method,
      data,
      header: Object.assign(
        {
          "content-type": "application/json",
        },
        header
      ),
      success(res) {
        const result = res.data || {};
        if (result.code === 0 || result.code === "0" || typeof result.code === "undefined") {
          resolve(result);
          return;
        }
        const error = new Error(result.msg || "请求失败");
        wx.showToast({
          title: error.message,
          icon: "none",
        });
        reject(error);
      },
      fail(err) {
        wx.showToast({
          title: "网络连接失败",
          icon: "none",
        });
        reject(err);
      },
      complete() {
        if (showLoading) {
          wx.hideLoading();
        }
      },
    });
  });
}

function uploadFileRequest(options) {
  const {
    url,
    filePath,
    name = "file",
    formData = {},
    header = {},
    showLoading = false,
    loadingText = "上传中",
  } = options;

  if (showLoading) {
    wx.showLoading({ title: loadingText, mask: true });
  }

  return new Promise((resolve, reject) => {
    wx.uploadFile({
      url: `${getBaseUrl()}${url}`,
      filePath,
      name,
      formData,
      header,
      success(res) {
        try {
          const result = JSON.parse(res.data || "{}");
          if (result.code === 0 || result.code === "0" || typeof result.code === "undefined") {
            resolve(result);
            return;
          }
          throw new Error(result.msg || "上传失败");
        } catch (error) {
          wx.showToast({
            title: error.message || "上传失败",
            icon: "none",
          });
          reject(error);
        }
      },
      fail(err) {
        wx.showToast({
          title: "网络连接失败",
          icon: "none",
        });
        reject(err);
      },
      complete() {
        if (showLoading) {
          wx.hideLoading();
        }
      },
    });
  });
}

function uploadImage(filePath) {
  return uploadFileRequest({
    url: "/files/upload",
    filePath,
    showLoading: true,
    loadingText: "上传图片",
  }).then((result) => result.data);
}

module.exports = {
  getBaseUrl,
  getCurrentUser,
  getCurrentUserInfo,
  setCurrentUser,
  clearCurrentUser,
  isLoggedIn,
  requireLogin,
  request,
  uploadFileRequest,
  uploadImage,
};
