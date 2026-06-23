#!/usr/bin/env bash
# 生成小程序底部 tabBar 图标（中药主题描边风格）
# 每个图标渲染普通态(#8A7455)与选中态(#2E7D32)两张 81x81 PNG
# 依赖：rsvg-convert（brew install librsvg）
set -euo pipefail

OUT="$(cd "$(dirname "$0")/.." && pwd)/miniprogram/images/icons"
TMP="$(mktemp -d)"
SIZE=81
NORMAL="#8A7455"
ACTIVE="#2E7D32"

# 描边图标主体，{C} 为颜色占位符，统一 24x24 视图、圆角线帽
svg() {
  cat <<SVG
<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24"
     fill="none" stroke="{C}" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
$1
</svg>
SVG
}

# 首页：屋顶 + 房身，顶部点缀一片药草嫩芽
HOME='<path d="M3.2 11.3 12 4l8.8 7.3"/><path d="M5 9.8V19a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V9.8"/><path d="M10 20v-5h4v5"/><path d="M12 4c.9-1 2.3-1.2 3.2-.5-.2 1.1-1.2 1.9-2.4 1.8" fill="{C}" stroke="none" opacity="0.85"/>'

# 图片查药：相机机身 + 镜头，镜头内一片叶子，表达“拍照识药”
CAMERA='<rect x="3" y="7" width="18" height="13" rx="2.4"/><path d="M8.5 7l1.3-2.2h4.4L15.5 7"/><circle cx="12" cy="13.4" r="3.4"/><path d="M12 11.8c-1 .5-1.4 1.6-1 2.7 1.1.3 2.2-.3 2.5-1.4" stroke-width="1.3"/>'

# 购物车：常见购物车造型
CART='<circle cx="9" cy="20" r="1.3"/><circle cx="17.5" cy="20" r="1.3"/><path d="M2.5 3.5h2.2l2 11.2a1.4 1.4 0 0 0 1.4 1.1h8.3a1.4 1.4 0 0 0 1.4-1.1L20.5 7H6.2"/>'

# 订单：单据/清单，带勾选与条目线
ORDERS='<rect x="5" y="3" width="14" height="18" rx="2"/><path d="M9 3.5h6V6a1 1 0 0 1-1 1h-4a1 1 0 0 1-1-1z" fill="{C}" stroke="none" opacity="0.85"/><path d="M9 11.5l1.6 1.6 2.6-2.8"/><path d="M15.6 11.2H17"/><path d="M9 16h8"/>'

render() {
  local name="$1" body="$2"
  for variant in normal active; do
    local color out
    if [ "$variant" = normal ]; then color="$NORMAL"; out="$OUT/$name.png"; else color="$ACTIVE"; out="$OUT/$name-active.png"; fi
    svg "$body" | sed "s|{C}|$color|g" > "$TMP/$name-$variant.svg"
    rsvg-convert -w $SIZE -h $SIZE "$TMP/$name-$variant.svg" -o "$out"
  done
}

render home "$HOME"
render business "$CAMERA"   # tabBar 第二项沿用 business.png 文件名（图片查药）
render goods "$CART"        # tabBar 第三项沿用 goods.png 文件名（购物车）
render usercenter "$ORDERS" # tabBar 第四项沿用 usercenter.png 文件名（订单）

# 重新编码为干净的 8-bit RGBA，剔除 bKGD 等附属块，确保微信 tabBar 正常渲染
python3 - "$OUT" <<'PY'
import sys, glob
from PIL import Image
out = sys.argv[1]
for name in ['home','business','goods','usercenter']:
    for v in ['', '-active']:
        p = f"{out}/{name}{v}.png"
        Image.open(p).convert('RGBA').save(p, 'PNG', optimize=True)
PY

rm -rf "$TMP"
echo "tabBar 图标已生成至 $OUT"
