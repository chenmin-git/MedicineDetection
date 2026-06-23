const ai = require("../../utils/ai");

Page({
  data: {
    baseUrl: "",
    model: "",
    apiKey: "",
    // 常见服务商预设，点击快速填充地址与模型（带 apiKey 的会一并填充密钥）
    providers: [
      {
        key: "spark",
        label: "讯飞星火",
        baseUrl: "https://spark-api-open.xf-yun.com/v1/chat/completions",
        model: "generalv3",
      },
      { key: "kimi", label: "Kimi", baseUrl: "https://api.moonshot.cn/v1/chat/completions", model: "moonshot-v1-8k" },
      { key: "deepseek", label: "DeepSeek", baseUrl: "https://api.deepseek.com/chat/completions", model: "deepseek-chat" },
    ],
  },

  onLoad() {
    const cfg = ai.getConfig();
    this.setData({ baseUrl: cfg.baseUrl, model: cfg.model, apiKey: cfg.key });
  },

  onInput(e) {
    this.setData({ [e.currentTarget.dataset.field]: e.detail.value });
  },

  // 选择服务商预设：填充地址与模型；预设自带密钥时一并填充，否则保留用户输入
  usePreset(e) {
    const item = this.data.providers.find((p) => p.key === e.currentTarget.dataset.key);
    if (item) {
      const patch = { baseUrl: item.baseUrl, model: item.model };
      this.setData(patch);
    }
  },

  restoreDefault() {
    const d = ai.getDefaults();
    this.setData({ baseUrl: d.baseUrl, model: d.model, apiKey: d.key });
  },

  save() {
    const baseUrl = (this.data.baseUrl || "").trim();
    const model = (this.data.model || "").trim();
    const apiKey = (this.data.apiKey || "").trim();
    if (!/^https?:\/\//.test(baseUrl)) {
      wx.showToast({ title: "请输入正确的服务地址", icon: "none" });
      return;
    }
    if (!model) {
      wx.showToast({ title: "请输入模型名称", icon: "none" });
      return;
    }
    if (!apiKey) {
      wx.showToast({ title: "请输入密钥", icon: "none" });
      return;
    }
    ai.setConfig({ baseUrl, model, key: apiKey });
    wx.showToast({ title: "已保存", icon: "success" });
    setTimeout(() => wx.navigateBack(), 600);
  },
});
