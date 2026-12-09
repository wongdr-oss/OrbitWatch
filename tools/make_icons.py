#!/usr/bin/env python3
"""Generate OrbitWatch launcher icons (navy, orbit ring, planet, satellite dot)."""
import math
import os

from PIL import Image, ImageDraw

NAVY = (24, 36, 91, 255)
WHITE = (255, 255, 255, 255)
CYAN = (56, 189, 248, 255)


def draw_icon(size, background=True):
    s = size * 4  # supersample
    img = Image.new("RGBA", (s, s), NAVY if background else (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    cx = cy = s / 2
    # tilted elliptical orbit ring
    rx, ry = s * 0.38, s * 0.16
    angle = math.radians(-24)
    pts = []
    for i in range(361):
        t = math.radians(i)
        x, y = rx * math.cos(t), ry * math.sin(t)
        pts.append((cx + x * math.cos(angle) - y * math.sin(angle),
                    cy + x * math.sin(angle) + y * math.cos(angle)))
    d.line(pts, fill=WHITE, width=max(2, int(s * 0.022)))
    # planet
    r = s * 0.13
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=WHITE)
    # satellite dot on the ring (upper right)
    t = math.radians(-38)
    x, y = rx * math.cos(t), ry * math.sin(t)
    sx = cx + x * math.cos(angle) - y * math.sin(angle)
    sy = cy + x * math.sin(angle) + y * math.cos(angle)
    sr = s * 0.045
    d.ellipse([sx - sr, sy - sr, sx + sr, sy + sr], fill=CYAN)
    return img.resize((size, size), Image.LANCZOS)


def main():
    root = os.path.join(os.path.dirname(__file__), "..", "app", "res")
    sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}
    for density, size in sizes.items():
        folder = os.path.join(root, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        icon = draw_icon(size)
        icon.save(os.path.join(folder, "ic_launcher.png"))
        icon.save(os.path.join(folder, "ic_launcher_round.png"))
    fg_dir = os.path.join(root, "drawable-nodpi")
    os.makedirs(fg_dir, exist_ok=True)
    draw_icon(432, background=False).save(os.path.join(fg_dir, "ic_launcher_foreground.png"))
    print("icons generated")


if __name__ == "__main__":
    main()
