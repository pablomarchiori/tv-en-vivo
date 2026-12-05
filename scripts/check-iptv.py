"""Chequeo simultáneo de manifiestos públicos desde el runner; no confirma reproducción en Android TV."""
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
from urllib.request import Request, urlopen
from urllib.parse import urljoin

assets = Path("app/src/main/assets")
entries = []
for line in (assets / "canales.txt").read_text(encoding="utf-8").splitlines():
    a = line.split("|")
    if len(a) == 4 and a[2] == "hls":
        entries.append((a[1], a[3]))
for line in (assets / "alternativas.txt").read_text(encoding="utf-8").splitlines():
    if "|" in line:
        entries.append(tuple(line.split("|", 1)))

def fetch(url):
    with urlopen(Request(url, headers={"User-Agent": "VLC/3.0"}), timeout=9) as response:
        return response.geturl(), response.read(512_000).decode("utf-8", errors="replace")

def check(item):
    name, url = item
    try:
        final, body = fetch(url)
        if body.lstrip("\ufeff \n\r").startswith("#EXTM3U"):
            lines = body.splitlines()
            if any(x.startswith("#EXT-X-STREAM-INF") for x in lines):
                variants = [x.strip() for x in lines if x.strip() and not x.startswith("#")]
                if not variants:
                    raise ValueError("sin variantes")
                final, body = fetch(urljoin(final, variants[0]))
            if "#EXTINF:" in body:
                status = "HLS: manifiesto multimedia accesible"
            else:
                status = "HLS: manifiesto sin segmentos confirmados"
        elif "<MPD" in body:
            status = "DASH: manifiesto accesible"
        else:
            status = "No es un manifiesto HLS/DASH"
    except Exception as exc:
        status = f"No verificado desde runner: {exc}"
    return f"{name} | {status} | {url}"

with ThreadPoolExecutor(max_workers=12) as pool:
    report = list(pool.map(check, entries))
heading = "Prueba de manifiestos desde GitHub Actions; no verifica reproducción, región ni disponibilidad futura.\n"
Path("iptv-report.txt").write_text(heading + "\n".join(report) + "\n", encoding="utf-8")
print(heading + "\n".join(report))
