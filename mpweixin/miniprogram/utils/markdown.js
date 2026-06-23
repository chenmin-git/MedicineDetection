// 轻量 Markdown → HTML 转换，供 <rich-text nodes> 渲染 AI 返回内容
// 支持：标题、加粗、斜体、行内代码、代码块、有序/无序列表、引用、分割线、段落

function escapeHtml(s) {
  return String(s)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;");
}

// 行内标记：代码、加粗、斜体
function inline(s) {
  s = s.replace(/`([^`]+)`/g, '<code style="background:#f0ece3;padding:2rpx 8rpx;border-radius:6rpx;">$1</code>');
  s = s.replace(/\*\*([^*]+)\*\*/g, "<strong>$1</strong>");
  s = s.replace(/__([^_]+)__/g, "<strong>$1</strong>");
  s = s.replace(/(^|[^*])\*([^*\n]+)\*/g, "$1<em>$2</em>");
  return s;
}

function mdToHtml(md) {
  if (!md) return "";
  const lines = escapeHtml(md).split(/\r?\n/);
  let html = "";
  let listType = null;
  let inCode = false;
  let codeBuf = "";

  const closeList = () => {
    if (listType) {
      html += listType === "ul" ? "</ul>" : "</ol>";
      listType = null;
    }
  };

  for (let i = 0; i < lines.length; i++) {
    const line = lines[i];
    // 代码块围栏
    if (/^```/.test(line.trim())) {
      if (inCode) {
        html += '<pre style="background:#f3efe7;padding:16rpx;border-radius:10rpx;white-space:pre-wrap;">' + codeBuf + "</pre>";
        inCode = false;
        codeBuf = "";
      } else {
        closeList();
        inCode = true;
        codeBuf = "";
      }
      continue;
    }
    if (inCode) {
      codeBuf += (codeBuf ? "\n" : "") + line;
      continue;
    }

    const t = line.trim();
    if (t === "") {
      closeList();
      continue;
    }
    // 分割线
    if (/^---+$/.test(t)) {
      closeList();
      html += '<hr style="border:none;border-top:1rpx solid #e3d7c6;margin:14rpx 0;"/>';
      continue;
    }
    // 标题
    const h = t.match(/^(#{1,6})\s+(.*)$/);
    if (h) {
      closeList();
      const lvl = Math.min(h[1].length, 4);
      const size = lvl <= 1 ? "34rpx" : lvl === 2 ? "31rpx" : "29rpx";
      html += '<p style="font-weight:700;font-size:' + size + ';margin:14rpx 0 6rpx;color:#3d3026;">' + inline(h[2]) + "</p>";
      continue;
    }
    // 引用
    if (/^>\s?/.test(t)) {
      closeList();
      html += '<p style="border-left:6rpx solid #cfe1cb;padding-left:16rpx;color:#5a6a52;margin:6rpx 0;">' + inline(t.replace(/^>\s?/, "")) + "</p>";
      continue;
    }
    // 有序列表
    const ol = t.match(/^(\d+)[.)]\s+(.*)$/);
    if (ol) {
      if (listType !== "ol") {
        closeList();
        html += '<ol style="margin:6rpx 0;padding-left:40rpx;">';
        listType = "ol";
      }
      html += '<li style="margin:4rpx 0;">' + inline(ol[2]) + "</li>";
      continue;
    }
    // 无序列表
    const ul = t.match(/^[-*•]\s+(.*)$/);
    if (ul) {
      if (listType !== "ul") {
        closeList();
        html += '<ul style="margin:6rpx 0;padding-left:40rpx;">';
        listType = "ul";
      }
      html += '<li style="margin:4rpx 0;">' + inline(ul[1]) + "</li>";
      continue;
    }
    // 普通段落
    closeList();
    html += '<p style="margin:6rpx 0;">' + inline(t) + "</p>";
  }

  closeList();
  if (inCode) {
    html += '<pre style="background:#f3efe7;padding:16rpx;border-radius:10rpx;white-space:pre-wrap;">' + codeBuf + "</pre>";
  }
  return html;
}

module.exports = { mdToHtml };
