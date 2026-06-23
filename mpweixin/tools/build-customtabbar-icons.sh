#!/usr/bin/env bash
# 生成自定义 tabBar 使用的 SVG 图标（5 个 tab × 普通/选中两态）
# 通过 <image> 渲染 SVG，规避原生 tabBar PNG 不显示的问题
set -euo pipefail

OUT="$(cd "$(dirname "$0")/.." && pwd)/miniprogram/images/tabbar"
mkdir -p "$OUT"

NORMAL="#8A7455"
ACTIVE="#2E7D32"

# $1 名称 $2 路径内容（{C} 颜色占位）
emit() {
  local name="$1" body="$2"
  for variant in normal active; do
    local color out
    if [ "$variant" = normal ]; then color="$NORMAL"; out="$OUT/$name.svg"; else color="$ACTIVE"; out="$OUT/$name-active.svg"; fi
    cat > "$out" <<SVG
<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="$color" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round">
$(echo "$body" | sed "s|{C}|$color|g")
</svg>
SVG
  done
}

# 首页：房屋 + 嫩芽
emit home '<path d="M3.2 11.3 12 4l8.8 7.3"/><path d="M5 9.8V19a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V9.8"/><path d="M10 20v-5h4v5"/>'
# 图片查药：相机 + 叶片镜头
emit scan '<rect x="3" y="7" width="18" height="13" rx="2.4"/><path d="M8.5 7l1.3-2.2h4.4L15.5 7"/><circle cx="12" cy="13.4" r="3.4"/><path d="M12 11.8c-1 .5-1.4 1.6-1 2.7 1.1.3 2.2-.3 2.5-1.4" stroke-width="1.2"/>'
# 购物车
emit cart '<circle cx="9" cy="20" r="1.3"/><circle cx="17.5" cy="20" r="1.3"/><path d="M2.5 3.5h2.2l2 11.2a1.4 1.4 0 0 0 1.4 1.1h8.3a1.4 1.4 0 0 0 1.4-1.1L20.5 7H6.2"/>'
# 订单：单据 + 条目
emit order '<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 8h6"/><path d="M9 12h6"/><path d="M9 16h4"/>'
# 我的：用户头像
emit mine '<circle cx="12" cy="8.2" r="4"/><path d="M4.5 20a7.5 7.5 0 0 1 15 0"/>'

echo "自定义 tabBar 图标已生成至 $OUT"
ls "$OUT"
