#!/usr/bin/env bash
# 生成小程序页面内使用的本地 SVG 线性图标（中药主题）
# 这些 SVG 直接通过 <image src> 引用，颜色已内嵌，无需在线图标库
set -euo pipefail

OUT="$(cd "$(dirname "$0")/.." && pwd)/miniprogram/images/ui"
mkdir -p "$OUT"

# 统一生成函数：$1 文件名，$2 描边色，$3 路径内容
emit() {
  cat > "$OUT/$1.svg" <<SVG
<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="$2" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
$3
</svg>
SVG
}

BROWN="#8b6a4c"
GREEN="#2e7d32"
RUST="#98512b"
MUTED="#b7a892"

# 按症状找药：心电脉搏线
emit symptom "$BROWN" '<path d="M3 12h3.2l2-5.5 3.4 11 2.4-7 1.6 1.5H21"/>'
# 搜索药品：放大镜
emit search "$BROWN" '<circle cx="11" cy="11" r="6.5"/><path d="M20 20l-3.8-3.8"/>'
# 热门症状：火苗
emit fire "$RUST" '<path d="M12 3c2.5 3 4.5 5.2 4.5 8.4A4.5 4.5 0 0 1 12 21a4.5 4.5 0 0 1-4.5-4.6c0-1.6.8-3 1.8-4.2.4 1 .9 1.6 1.7 2 0-2.6.8-4.2 1.5-5.2z"/>'
# 门店常备：店铺招牌
emit shop "$BROWN" '<path d="M4 9.5V20a1 1 0 0 0 1 1h14a1 1 0 0 0 1-1V9.5"/><path d="M3 6.5 4.4 3.5h15.2L21 6.5a2.4 2.4 0 0 1-4.5 1 2.4 2.4 0 0 1-4.5 0 2.4 2.4 0 0 1-4.5 0A2.4 2.4 0 0 1 3 6.5z"/><path d="M9.5 21v-5h5v5"/>'
# 下拉箭头
emit chevron "$MUTED" '<path d="M6 9l6 6 6-6"/>'
# 拍照识药大图标（相机+叶）
emit scan "$BROWN" '<rect x="3" y="7" width="18" height="13" rx="2.4"/><path d="M8.5 7l1.3-2.2h4.4L15.5 7"/><circle cx="12" cy="13.4" r="3.4"/><path d="M12 11.8c-1 .5-1.4 1.6-1 2.7 1.1.3 2.2-.3 2.5-1.4" stroke-width="1.3"/>'
# 拍摄建议：灯泡
emit bulb "$RUST" '<path d="M9 18h6"/><path d="M10 21h4"/><path d="M12 3a6 6 0 0 0-3.6 10.8c.6.5 1 1.2 1.1 2H14.5c.1-.8.5-1.5 1.1-2A6 6 0 0 0 12 3z"/>'
# 药草叶（提示/列表项）
emit leaf "$GREEN" '<path d="M5 19c0-7 5-12 14-13 .6 7-3.5 13-11 13-1 0-2-.2-3 0z"/><path d="M5 19c2.5-4 5.5-6.5 9.5-8"/>'
# 空购物车
emit cart_empty "$MUTED" '<circle cx="9" cy="20" r="1.3"/><circle cx="17.5" cy="20" r="1.3"/><path d="M2.5 3.5h2.2l2 11.2a1.4 1.4 0 0 0 1.4 1.1h8.3a1.4 1.4 0 0 0 1.4-1.1L20.5 7H6.2"/>'
# 购物车（棕色，用于标题）
emit cart "$BROWN" '<circle cx="9" cy="20" r="1.3"/><circle cx="17.5" cy="20" r="1.3"/><path d="M2.5 3.5h2.2l2 11.2a1.4 1.4 0 0 0 1.4 1.1h8.3a1.4 1.4 0 0 0 1.4-1.1L20.5 7H6.2"/>'
# 空订单
emit order_empty "$MUTED" '<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 8h6"/><path d="M9 12h6"/><path d="M9 16h4"/>'
# 退出登录
emit logout "$BROWN" '<path d="M14 4H7a2 2 0 0 0-2 2v12a2 2 0 0 0 2 2h7"/><path d="M16 16l4-4-4-4"/><path d="M20 12H9"/>'
# 深色按钮上使用的白色图标变体
emit scan_light "#ffffff" '<rect x="3" y="7" width="18" height="13" rx="2.4"/><path d="M8.5 7l1.3-2.2h4.4L15.5 7"/><circle cx="12" cy="13.4" r="3.4"/><path d="M12 11.8c-1 .5-1.4 1.6-1 2.7 1.1.3 2.2-.3 2.5-1.4" stroke-width="1.3"/>'
emit cart_light "#ffffff" '<circle cx="9" cy="20" r="1.3"/><circle cx="17.5" cy="20" r="1.3"/><path d="M2.5 3.5h2.2l2 11.2a1.4 1.4 0 0 0 1.4 1.1h8.3a1.4 1.4 0 0 0 1.4-1.1L20.5 7H6.2"/>'
emit check_light "#ffffff" '<path d="M5 12.5l4.2 4.2L19 7"/>'
# 图片信息标题图标
emit image "$BROWN" '<rect x="3" y="4" width="18" height="16" rx="2.4"/><circle cx="8.5" cy="9.5" r="1.8"/><path d="M4 17l4.5-4.5 3.5 3.5 3-3L20 16.5"/>'
# 收货信息标题图标
emit address "$BROWN" '<path d="M12 21s7-5.6 7-11a7 7 0 0 0-14 0c0 5.4 7 11 7 11z"/><circle cx="12" cy="10" r="2.6"/>'
# 无搜索结果（灰）
emit empty_search "$MUTED" '<circle cx="11" cy="11" r="6.5"/><path d="M20 20l-3.8-3.8"/><path d="M8.6 11h4.8"/>'
# 下单成功（绿色对勾圆环）
emit success "$GREEN" '<circle cx="12" cy="12" r="9"/><path d="M8 12.4l2.6 2.6L16 9.4"/>'

echo "页面图标已生成至 $OUT"
ls "$OUT"
