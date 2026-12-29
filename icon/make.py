#!/usr/bin/env python3
"""Renders the icons of both apps from the drawings in this folder, with Chrome.

color.svg       screens with many colours, the phone and the store
flat.svg        screens with 64 or 16 colours: only colours they have, larger details
mono.svg        black and white screens, drawn on the pixels of a 62x62 icon
mono-small.svg  the same for a 26x26 icon

Writes watch/icons with an icon of the right size for each watch, the lines of watch/monkey.jungle
that choose it, the icon of the phone app and the cover for the store. The sizes come from the
device files of the Connect IQ SDK.
"""
import base64
import json
import os
import re
import subprocess
import tempfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
WATCH = HERE.parent / "watch"
PHONE = HERE.parent / "android/app/src/main/res/drawable-xxxhdpi/ic_icon.png"
COVER = HERE.parent / "store/garmin/cover-500x500.png"
DEVICES = Path.home() / "Library/Application Support/Garmin/ConnectIQ/Devices"
CHROME = os.environ.get("CHROME", "/Applications/Google Chrome.app/Contents/MacOS/Google Chrome")
MARK = "# Icons, written by icon/make.py: each watch gets one of its own size.\n"

PAGE = """<body><script>
const jobs = %s, out = {};
(async () => {
  for (const [name, svg, kind, w, h, scale] of jobs) {
    const img = new Image();
    img.src = 'data:image/svg+xml;base64,' + svg;
    await img.decode();
    const c = document.createElement('canvas');
    c.width = w; c.height = h;
    const g = c.getContext('2d'), k = scale * Math.min(w, h * 1.2);
    g.drawImage(img, (w - k) / 2, (h - k) / 2, k, k);
    if (kind != 'color') {  // no smooth edges on screens that cannot show them
      const d = g.getImageData(0, 0, w, h), p = d.data;
      for (let i = 0; i < p.length; i += 4) {
        const step = kind.startsWith('mono') ? 255 : 85;
        for (let j = 0; j < 3; j++) p[i + j] = Math.round(p[i + j] / step) * step;
        p[i + 3] = p[i + 3] < 128 ? 0 : 255;
      }
      g.putImageData(d, 0, 0);
    }
    out[name] = c.toDataURL('image/png').split(',')[1];
  }
  document.body.textContent = JSON.stringify(out);
})();
</script></body>"""


def icon_of(device):
    d = json.loads((DEVICES / device / "compiler.json").read_text())
    size = d["launcherIcon"]
    bits = d["bitsPerPixel"]
    kind = "mono" if bits == 1 else "flat" if bits <= 8 else "color"
    if kind == "mono" and size["width"] < 40:
        kind = "mono-small"
    return kind, size["width"], size["height"]


def render(icons):
    """icons: name -> (kind, width, height, share of the space to fill)"""
    # The camera is wider than it is high, so in a low icon it may be drawn larger than its height.
    jobs = [[name, base64.b64encode((HERE / f"{kind}.svg").read_bytes()).decode(), kind, *rest]
            for name, (kind, *rest) in icons.items()]
    with tempfile.TemporaryDirectory() as tmp:
        page = Path(tmp) / "page.html"
        page.write_text(PAGE % json.dumps(jobs))
        dom = subprocess.run(
            [CHROME, "--headless=new", "--disable-gpu", f"--user-data-dir={tmp}/profile",
             "--virtual-time-budget=5000", "--dump-dom", page.as_uri()],
            capture_output=True, text=True, timeout=60, check=True).stdout
    pictures = json.loads(re.search(r"\{.*\}", dom)[0])
    return {name: base64.b64decode(png) for name, png in pictures.items()}


def main():
    manifest = (WATCH / "manifest.xml").read_text()
    devices = {i: icon_of(i) for i in re.findall(r'product id="([^"]+)"', manifest)}
    out = WATCH / "icons"
    out.mkdir(exist_ok=True)
    icons = {f"{k}-{w}x{h}": (k, w, h, 1) for k, w, h in sorted(set(devices.values()))}
    # Android cuts the picture of 108 dp to a circle or a square of 72 dp.
    icons |= {"phone": ("color", 432, 432, 0.5), "cover": ("color", 500, 500, 0.94)}
    pictures = render(icons)
    PHONE.parent.mkdir(exist_ok=True)
    PHONE.write_bytes(pictures.pop("phone"))
    COVER.write_bytes(pictures.pop("cover"))
    for name, png in pictures.items():
        (out / f"{name}.png").write_bytes(png)
        (out / f"{name}.xml").write_text(
            f'<drawables>\n    <bitmap id="LauncherIcon" filename="{name}.png"/>\n</drawables>\n')
    jungle = WATCH / "monkey.jungle"
    lines = [f"{i}.resourcePath = $(base.resourcePath);icons/{k}-{w}x{h}.xml\n"
             for i, (k, w, h) in devices.items()]
    jungle.write_text(jungle.read_text().split(MARK)[0] + MARK + "".join(lines))
    print(len(devices), "watches,", len(set(devices.values())), "icons")


if __name__ == "__main__":
    main()
