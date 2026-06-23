// 小程序 AI 工具：支持自定义服务地址、模型与密钥
// - 服务地址 / 模型 / 密钥都存本地（wx.storage），可在「AI 设置」页修改
// - 兼容 OpenAI 协议（可切换不同服务商）
// 注意：小程序需在「开发者工具-本地设置」勾选“不校验合法域名”，或在公众平台配置 request 合法域名

const KEY_STORAGE = "aiApiKey";
const URL_STORAGE = "aiBaseUrl";
const MODEL_STORAGE = "aiModel";

// 默认服务地址与模型，仅作为公开版占位；密钥必须由使用者自行配置
const DEFAULT_BASE_URL = "https://spark-api-open.xf-yun.com/v1/chat/completions";
const DEFAULT_MODEL = "generalv3";
const DEFAULT_API_KEY = "";

// 智能助手系统提示词
const SYSTEM_PROMPT =
  "你是“本草药房”的中药智能助手，请用通俗中文回答中药材功效、对症选药、用法用量、煎煮方法、配伍禁忌与体质调理等问题，回答简明实用，可用 Markdown 排版，并提醒用户具体用药需遵医嘱。";

// 智能识别风险（审方）系统提示词
const RISK_PROMPT =
  "你是专业中药师，请针对用户提供的同购中药材，分析配伍禁忌、用药风险与注意事项，并给出简明用药建议。回答控制在 150 字以内，先给风险等级（低/中/高），再用要点列出，可用 Markdown。";

// 读取完整配置（含默认值）
function getConfig() {
  return {
    baseUrl: wx.getStorageSync(URL_STORAGE) || DEFAULT_BASE_URL,
    model: wx.getStorageSync(MODEL_STORAGE) || DEFAULT_MODEL,
    key: wx.getStorageSync(KEY_STORAGE) || DEFAULT_API_KEY,
  };
}

// 保存配置（仅保存传入的字段）
function setConfig(config) {
  const c = config || {};
  if (c.baseUrl !== undefined) wx.setStorageSync(URL_STORAGE, c.baseUrl);
  if (c.model !== undefined) wx.setStorageSync(MODEL_STORAGE, c.model);
  if (c.key !== undefined) wx.setStorageSync(KEY_STORAGE, c.key);
}

function getDefaults() {
  return { baseUrl: DEFAULT_BASE_URL, model: DEFAULT_MODEL, key: DEFAULT_API_KEY };
}

// 打开 AI 设置页（服务地址 / 模型 / 密钥）
function openSetting() {
  wx.navigateTo({ url: "/pages/aiSetting/index" });
}

// 调用 AI（非流式），messages 为 [{role, content}]，opts.system 为可选系统提示词
function chat(messages, opts) {
  const options = opts || {};
  const cfg = getConfig();
  const finalMessages = options.system
    ? [{ role: "system", content: options.system }].concat(messages)
    : messages;
  return new Promise((resolve, reject) => {
    wx.request({
      url: cfg.baseUrl,
      method: "POST",
      timeout: 60000,
      header: {
        Authorization: "Bearer " + cfg.key,
        "Content-Type": "application/json",
      },
      data: {
        model: cfg.model,
        messages: finalMessages,
        temperature: 0.7,
        max_tokens: 2048,
        stream: false,
      },
      success: (res) => {
        const data = res.data || {};
        if (res.statusCode === 200 && data.choices && data.choices[0]) {
          resolve((data.choices[0].message && data.choices[0].message.content) || "");
        } else if (res.statusCode === 401 || res.statusCode === 403) {
          reject({ type: "auth", msg: "AI 密钥无效或已过期，请在 AI 设置中重新填写" });
        } else {
          reject({ type: "http", msg: "AI 服务请求失败（" + res.statusCode + "）" });
        }
      },
      fail: () => reject({ type: "network", msg: "网络异常，请检查网络或合法域名设置" }),
    });
  });
}

module.exports = {
  SYSTEM_PROMPT,
  RISK_PROMPT,
  getConfig,
  setConfig,
  getDefaults,
  openSetting,
  chat,
};
