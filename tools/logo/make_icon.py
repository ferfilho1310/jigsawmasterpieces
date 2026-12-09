"""Gera o ícone do app: SVG mestre, VectorDrawables do ícone adaptativo, PNGs legados e o ícone 512 da Play."""
import pathlib, cairosvg

ROOT = pathlib.Path(__file__).resolve().parents[2]
RES = ROOT / "app/src/main/res"
NIGHT, GOLD, GOLD_DEEP = "#15131F", "#D9B26A", "#B48A3E"

# Peça de quebra-cabeça (encaixe em cima e à direita, fêmea à esquerda) numa grade 108x108.
PIECE = ("M40,44 H49 C47.5,40 49,36 53,36 C57,36 58.5,40 57,44 H66 V53 "
         "C70,51.5 74,53 74,57 C74,61 70,62.5 66,61 V70 H40 V61 "
         "C44,62.5 48,61 48,57 C48,53 44,51.5 40,53 Z")
# centraliza a peça (limites x 40..74, y 36..70) em 54,54 e reduz um pouco
GROUP = "translate(54 54) scale(0.88) translate(-57 -53)"
FRAME_OUT = (30, 30, 48, 48)
FRAME_IN = (33.5, 33.5, 41, 41)

def svg(size=108, background=True, foreground=True, rounded=False, zoom=1.0):
    r = 'rx="22"' if rounded else ""
    parts = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="0 0 108 108">']
    if background:
        parts.append(f'<rect width="108" height="108" {r} fill="{NIGHT}"/>')
    parts.append(f'<g transform="translate(54 54) scale({zoom}) translate(-54 -54)">')
    if background:
        x, y, w, h = FRAME_OUT
        parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="3" fill="none" stroke="{GOLD}" stroke-width="2.4"/>')
        x, y, w, h = FRAME_IN
        parts.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="1.5" fill="none" stroke="{GOLD}" stroke-opacity="0.45" stroke-width="0.8"/>')
    if foreground:
        parts.append(f'<g transform="{GROUP}"><path d="{PIECE}" fill="{GOLD}" stroke="{GOLD_DEEP}" stroke-width="1.2"/></g>')
    parts.append("</g></svg>")
    return "".join(parts)

(ROOT / "tools/logo/logo.svg").write_text(svg(512, rounded=True, zoom=1.55))

def vector(body):
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    android:width="108dp" android:height="108dp"\n'
            '    android:viewportWidth="108" android:viewportHeight="108">\n' + body + '</vector>\n')

def rect_path(x, y, w, h):
    return f"M{x},{y} H{x+w} V{y+h} H{x} Z"

bg = vector(
    f'    <path android:fillColor="{NIGHT}" android:pathData="M0,0 H108 V108 H0 Z"/>\n'
    f'    <path android:strokeColor="{GOLD}" android:strokeWidth="2.4" android:pathData="{rect_path(*FRAME_OUT)}"/>\n'
    f'    <path android:strokeColor="{GOLD}" android:strokeAlpha="0.45" android:strokeWidth="0.8" android:pathData="{rect_path(*FRAME_IN)}"/>\n')
group_open = ('    <group android:translateX="54" android:translateY="54">\n'
              '      <group android:scaleX="0.88" android:scaleY="0.88">\n'
              '        <group android:translateX="-57" android:translateY="-53">\n')
group_close = '        </group>\n      </group>\n    </group>\n'
fg = vector(group_open +
            f'          <path android:fillColor="{GOLD}" android:strokeColor="{GOLD_DEEP}" android:strokeWidth="1.2" android:pathData="{PIECE}"/>\n'
            + group_close)
mono = vector(group_open + f'          <path android:fillColor="#FFFFFFFF" android:pathData="{PIECE}"/>\n' + group_close)

(RES / "drawable/ic_launcher_background.xml").write_text(bg)
(RES / "drawable/ic_launcher_foreground.xml").write_text(fg)
(RES / "drawable/ic_launcher_monochrome.xml").write_text(mono)
adaptive = ('<?xml version="1.0" encoding="utf-8"?>\n'
            '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
            '    <background android:drawable="@drawable/ic_launcher_background" />\n'
            '    <foreground android:drawable="@drawable/ic_launcher_foreground" />\n'
            '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n'
            '</adaptive-icon>\n')
for name in ("ic_launcher.xml", "ic_launcher_round.xml"):
    (RES / "mipmap-anydpi-v26" / name).write_text(adaptive)

# PNGs para Android 7.x (API 24-25), que não usam ícone adaptativo
from PIL import Image
import io
for folder, px in {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}.items():
    d = RES / f"mipmap-{folder}"
    for old in d.glob("*.webp"):
        old.unlink()
    for name, rounded in (("ic_launcher", True), ("ic_launcher_round", True)):
        png = cairosvg.svg2png(bytestring=svg(px, rounded=rounded, zoom=1.35).encode(), output_width=px, output_height=px)
        img = Image.open(io.BytesIO(png))
        if name == "ic_launcher_round":
            mask = Image.new("L", (px, px), 0)
            from PIL import ImageDraw
            ImageDraw.Draw(mask).ellipse((0, 0, px - 1, px - 1), fill=255)
            img.putalpha(mask)
        img.save(d / f"{name}.webp", "WEBP", lossless=True)

store = ROOT / "store"
store.mkdir(exist_ok=True)
cairosvg.svg2png(bytestring=svg(512, zoom=1.55).encode(), write_to=str(store / "play_icon_512.png"), output_width=512, output_height=512)
print("ícones gerados")
