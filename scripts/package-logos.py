"""Descarga de logos al compilar; Android nunca solicita imágenes por red."""
import concurrent.futures
import hashlib
import io
import json
from pathlib import Path
from urllib.parse import quote, urljoin
from html.parser import HTMLParser
from urllib.request import Request, urlopen
from PIL import Image

assets = Path("app/src/main/assets")
out = assets / "logos"
out.mkdir(parents=True, exist_ok=True)
sources = json.loads(Path("logos-sources.json").read_text(encoding="utf-8"))
channels = [line.split("|") for line in (assets / "canales.txt").read_text(encoding="utf-8").splitlines() if line.strip()]

class LogoParser(HTMLParser):
    def __init__(self):
        super().__init__()
        self.candidates = []
    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag == "meta" and a.get("property") == "og:image" and a.get("content"):
            self.candidates.append(a["content"])
        elif tag == "link" and "icon" in a.get("rel", "").lower() and a.get("href"):
            self.candidates.append(a["href"])
        elif tag == "img" and a.get("src") and ("logo" in (a.get("alt","") + " " + a.get("class","") + " " + a["src"]).lower()):
            self.candidates.insert(0, a["src"])

def resolve(source):
    if source.startswith("page:"):
        page = source[5:]
        request = Request(page, headers={"User-Agent": "Mozilla/5.0"})
        with urlopen(request, timeout=10) as response:
            parser = LogoParser()
            parser.feed(response.read(1_500_000).decode("utf-8", errors="replace"))
            if parser.candidates:
                return urljoin(response.geturl(), parser.candidates[0])
        raise ValueError("No se encontró imagen de identificación")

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
        try:
            url = resolve(source)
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
