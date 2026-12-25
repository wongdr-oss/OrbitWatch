#!/usr/bin/env python3
"""Generate OrbitWatch launcher icons from Griffin's uploaded artwork.

The source image is used exactly as given: no cropping, no extraction,
no recoloring, no redrawing -- only whole-image scaling.

Legacy mipmaps are the full original image resized directly.

Adaptive-icon foreground: Android launchers mask the 108dp adaptive
canvas down to roughly the center 72dp, so a foreground that fills the
whole canvas gets its edges clipped by the system mask (this is what
cut off the orbit ends in 4.5). To keep the ENTIRE original image
visible, the whole image is scaled to fit inside that center 72/108
safe area and centered on a navy canvas matching the image edges
(#19245C, same as ic_launcher_background). The padding is only there
to absorb the system mask; the artwork itself is untouched.
"""
import os

from PIL import Image

DEFAULT_SOURCE = os.path.expanduser(
    "~/workspace/user/files/1000012902_1_vwr7.jpg")
NAVY = (0x19, 0x24, 0x5C)  # sampled from image edges / adaptive background


def main():
    root = os.environ.get(
        "ICON_RES_ROOT",
        os.path.join(os.path.dirname(__file__), "..", "app", "res"))
    path = os.environ.get("ICON_SOURCE", DEFAULT_SOURCE)
    src = Image.open(path).convert("RGB")
    sizes = {"mdpi": 48, "hdpi": 72, "xhdpi": 96,
             "xxhdpi": 144, "xxxhdpi": 192}
    for density, size in sizes.items():
        folder = os.path.join(root, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        icon = src.resize((size, size), Image.LANCZOS)
        icon.save(os.path.join(folder, "ic_launcher.png"))
        icon.save(os.path.join(folder, "ic_launcher_round.png"))
    # Adaptive foreground: whole original image fitted inside the
    # center 72/108 visible safe area (288px of the 432px canvas),
    # centered on navy padding that blends with the image edges.
    canvas = 432
    safe = canvas * 72 // 108  # 288
    fg = Image.new("RGB", (canvas, canvas), NAVY)
    fg.paste(src.resize((safe, safe), Image.LANCZOS),
             ((canvas - safe) // 2, (canvas - safe) // 2))
    fg_dir = os.path.join(root, "drawable-nodpi")
    os.makedirs(fg_dir, exist_ok=True)
    fg.save(os.path.join(fg_dir, "ic_launcher_foreground.png"))
    print("icons generated (whole image, adaptive fitted to safe area) from", path)


if __name__ == "__main__":
    main()
