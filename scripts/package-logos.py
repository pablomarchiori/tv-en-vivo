"""Descarga de logos al compilar; Android nunca solicita imágenes por red."""
import concurrent.futures
import hashlib
import io
import json
from pathlib import Path
from urllib.parse import quote
from urllib.request import Request, urlopen
from PIL import Image

assets = Path("app/src/main/assets")
out = assets / "logos"
out.mkdir(parents=True, exist_ok=True)
sources = json.loads(Path("logos-sources.json").read_text(encoding="utf-8"))
channels = [line.split("|") for line in (assets / "canales.txt").read_text(encoding="utf-8").splitlines() if line.strip()]

def resolve(source):
    if source.startswith("wiki:"):
        name = source[5:].replace(" ", "_")
        digest = hashlib.md5(name.encode()).hexdigest()
        return "https://upload.wikimedia.org/wikipedia/commons/" + digest[0] + "/" + digest[:2] + "/" + quote(name)
    return source

def download(item):
    number, channel = item
    name = channel[1]
    target = out / f"{number:02d}.png"
    if target.exists():
        try:
            with Image.open(target) as im:
                im.verify()
            return f"{number:02d} {name}: logo existente"
        except Exception:
            target.unlink()
    for source in sources.get(name, []):
        url = resolve(source)
        try:
            request = Request(url, headers={"User-Agent": "TVEnVivo/1.2 (personal Android TV launcher)"})
            with urlopen(request, timeout=12) as response:
                data = response.read(12_000_001)
            if len(data) > 12_000_000:
                raise ValueError("Imagen demasiado grande")
            with Image.open(io.BytesIO(data)) as im:
                im = im.convert("RGBA")
                im.thumbnail((240, 150), Image.Resampling.LANCZOS)
                im.save(target, "PNG")
            return f"{number:02d} {name}: OK {url}"
        except Exception as exc:
            print(f"{name}: {source}: {exc}", flush=True)
    return f"{number:02d} {name}: SIN LOGO (se muestran iniciales)"

with concurrent.futures.ThreadPoolExecutor(max_workers=8) as executor:
    report = list(executor.map(download, enumerate(channels, 1)))
Path("logos-report.txt").write_text("\n".join(report) + "\n", encoding="utf-8")
print("\n".join(report))
