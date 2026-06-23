const ai = require("../../utils/ai");
const md = require("../../utils/markdown");
const { request, getCurrentUser, requireLogin } = require("../../utils/request");

const WELCOME =
  "你好，我是本草药房的中药智能助手 🌿\n可以咨询对症选药、药材功效、用法用量、煎煮方法、配伍禁忌、体质调理。涉及门店在售药材时，我会直接给你可加购/购买的推荐。";

Page({
  data: {
    // 每条消息：{ role, type, content?, html?, products? }；type: text/md/products
    messages: [{ role: "assistant", type: "md", content: WELCOME, html: md.mdToHtml(WELCOME) }],
    // 猜你想问（仿管理员）：带 rec 的会联动门店药材，给出可操作商品卡
    suggestions: [
      { q: "失眠多梦，帮我推荐门店在售的中药", rec: "失眠" },
      { q: "想买黄芪，有哪些功效和规格？", rec: "黄芪" },
      { q: "气血不足适合用哪些药材调理？", rec: "气血" },
      { q: "风寒感冒和风热感冒用药有什么区别？" },
      { q: "孕妇用药有哪些禁忌？" },
      { q: "中药一般怎么煎煮和服用？" },
    ],
    input: "",
    loading: false,
    scrollIntoId: "",
  },

  onLoad() {
    requireLogin();
  },

  onInput(e) {
    this.setData({ input: e.detail.value });
  },

  openSetting() {
    ai.openSetting();
  },

  pushMsg(msg) {
    this.setData({ messages: this.data.messages.concat([msg]) });
    this.scrollBottom();
  },

  // 发送（自由输入）
  send() {
    const text = (this.data.input || "").trim();
    if (!text) {
      return;
    }
    this.core(text, null);
  },

  // 点击“猜你想问”
  selectSuggestion(e) {
    if (this.data.loading) {
      return;
    }
    const item = this.data.suggestions[e.currentTarget.dataset.index];
    if (item) {
      this.core(item.q, item.rec || null);
    }
  },

  // 核心流程：推送用户消息 → 联动门店药材（命中则展示商品卡）→ AI 解读
  async core(text, recKeyword) {
    if (this.data.loading) {
      return;
    }
    this.pushMsg({ role: "user", type: "text", content: text });
    this.setData({ input: "", loading: true });

    try {
      const keyword = (recKeyword || text || "").trim();
      let products = [];
      // 与系统联动：按关键词查询门店真实在售药材
      try {
        const res = await request({ url: "/mall/products", data: { keyword } });
        products = (res.data || []).slice(0, 6);
      } catch (e) {
        // 后端异常时忽略，仍给出通用建议
      }
      if (products.length) {
        this.pushMsg({ role: "assistant", type: "products", products });
      }

      let reply;
      if (products.length) {
        // 命中在售药材：让 AI 基于这些药材做推荐解读
        const ctx = products
          .map((p) => `${p.name}（${p.category}，¥${p.price}，适用：${(p.symptomTags || []).join("/")}）`)
          .join("；");
        reply = await ai.chat(
          [
            {
              role: "user",
              content: `用户：${text}。门店在售相关药材：${ctx}。请结合上述在售药材推荐 2-3 款，说明理由与用法注意，并提醒遵医嘱。`,
            },
          ],
          { system: ai.SYSTEM_PROMPT }
        );
      } else {
        // 普通问答：带上历史对话
        const history = this.data.messages
          .filter((m) => m.type === "text" || m.type === "md")
          .map((m) => ({ role: m.role, content: m.content }));
        reply = await ai.chat(history, { system: ai.SYSTEM_PROMPT });
      }
      const content = reply || "（暂时没有获取到回复）";
      this.pushMsg({ role: "assistant", type: "md", content, html: md.mdToHtml(content) });
    } catch (err) {
      this.handleErr(err);
    } finally {
      this.setData({ loading: false });
    }
  },

  handleErr(err) {
    if (err && err.type === "auth") {
      wx.showToast({ title: err.msg, icon: "none" });
      ai.openSetting();
    } else {
      wx.showToast({ title: (err && err.msg) || "请求失败", icon: "none" });
    }
  },

  // 商品卡片：加入购物车
  async addToCart(e) {
    const product = e.currentTarget.dataset.product;
    if (!product) return;
    try {
      await request({
        url: "/mall/cart/add",
        method: "POST",
        data: { username: getCurrentUser(), productId: product.id, quantity: 1 },
        showLoading: true,
        loadingText: "加入中",
      });
      wx.showToast({ title: "已加入购物车", icon: "success" });
    } catch (err) {
      console.error(err);
    }
  },

  // 商品卡片：立即购买
  buyNow(e) {
    const product = e.currentTarget.dataset.product;
    if (!product) return;
    wx.setStorageSync("checkoutPayload", {
      source: "buyNow",
      items: [{ productId: product.id, quantity: 1, product }],
    });
    wx.navigateTo({ url: "/pages/checkout/index" });
  },

  scrollBottom() {
    this.setData({ scrollIntoId: "msg-" + (this.data.messages.length - 1) });
  },
});
