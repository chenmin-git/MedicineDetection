const { request, isLoggedIn, setCurrentUser } = require("../../utils/request");

Page({
  data: {
    mode: "login",
    form: {
      username: "",
      password: "",
      confirmPassword: "",
    },
  },

  onLoad() {
    if (isLoggedIn()) {
      wx.switchTab({
        url: "/pages/home/index",
      });
    }
  },

  switchMode(e) {
    this.setData({
      mode: e.currentTarget.dataset.mode,
      "form.password": "",
      "form.confirmPassword": "",
    });
  },

  onInput(e) {
    const field = e.currentTarget.dataset.field;
    this.setData({
      [`form.${field}`]: e.detail.value,
    });
  },

  validateForm() {
    const { username, password, confirmPassword } = this.data.form;
    if (!username.trim()) {
      wx.showToast({ title: "请输入用户名", icon: "none" });
      return false;
    }
    if (!password.trim()) {
      wx.showToast({ title: "请输入密码", icon: "none" });
      return false;
    }
    if (username.trim().length < 3 || username.trim().length > 12) {
      wx.showToast({ title: "用户名长度 3-12 位", icon: "none" });
      return false;
    }
    if (password.trim().length < 3 || password.trim().length > 12) {
      wx.showToast({ title: "密码长度 3-12 位", icon: "none" });
      return false;
    }
    if (this.data.mode === "register" && password !== confirmPassword) {
      wx.showToast({ title: "两次密码不一致", icon: "none" });
      return false;
    }
    return true;
  },

  async submit() {
    if (!this.validateForm()) {
      return;
    }
    const { username, password } = this.data.form;
    const payload = {
      username: username.trim(),
      password: password.trim(),
    };

    try {
      if (this.data.mode === "register") {
        await request({
          url: "/user/register",
          method: "POST",
          data: payload,
          showLoading: true,
          loadingText: "注册中",
        });
      }

      const loginRes = await request({
        url: "/user/login",
        method: "POST",
        data: payload,
        showLoading: true,
        loadingText: "登录中",
      });
      setCurrentUser(loginRes.data || payload);
      wx.showToast({
        title: this.data.mode === "register" ? "注册成功" : "登录成功",
        icon: "success",
      });
      setTimeout(() => {
        wx.switchTab({
          url: "/pages/home/index",
        });
      }, 400);
    } catch (error) {
      console.error(error);
    }
  },
});
