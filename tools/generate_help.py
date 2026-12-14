"""Генерирует docs/HELP.md из встроенного текста WamHelp.java.

Запуск из корня проекта:
    python tools/generate_help.py
"""

import html
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "source/app/src/main/java/com/noillicedert/bus_unofficial_client/WamHelp.java"
OUTPUT = ROOT / "docs/HELP.md"

text = SOURCE.read_text(encoding="utf-8")
url = re.search(r'DOWNLOAD_URL\s*=\s*"([^"]+)"', text).group(1)
match = re.search(r'String\[\] SECTIONS\s*=\s*\{(.*?)\n\s*\};', text, re.S)
if not match:
    raise SystemExit("SECTIONS not found in WamHelp.java")

block = match.group(1)
sections = []
current = []
i = 0

while i < len(block):
    char = block[i]
    if char == '"':
        i += 1
        buffer = []
        while i < len(block):
            char = block[i]
            if char == "\\":
                nxt = block[i + 1] if i + 1 < len(block) else ""
                mapping = {"n": "\n", "r": "\r", "t": "\t", '"': '"', "\\": "\\"}
                if nxt == "u" and i + 5 < len(block):
                    buffer.append(chr(int(block[i + 2:i + 6], 16)))
                    i += 6
                    continue
                buffer.append(mapping.get(nxt, nxt))
                i += 2
                continue
            if char == '"':
                i += 1
                break
            buffer.append(char)
            i += 1
        current.append("".join(buffer))
        continue
    if char in " \t\r\n":
        i += 1
        continue
    if char == "+":
        i += 1
        continue
    if char == ",":
        sections.append("".join(current))
        current = []
        i += 1
        continue
    if char == "D" and block.startswith("DOWNLOAD_URL", i):
        current.append(url)
        i += len("DOWNLOAD_URL")
        continue
    i += 1

if current:
    sections.append("".join(current))


def to_markdown(value):
    value = value.replace("<br/><br/>", "\n\n").replace("<br/>", "\n").replace("<br>", "\n")
    if value.startswith("<b>"):
        value = re.sub(r"<b>(.*?)</b>", r"## \1", value, count=1)
    else:
        value = re.sub(r"<b>(.*?)</b>", r"**\1**", value)
    value = re.sub(r'<a href="([^"]+)">(.*?)</a>', r"[\2](\1)", value)
    value = html.unescape(value)
    value = re.sub(r"<[^>]+>", "", value)
    value = re.sub(r"\n{3,}", "\n\n", value)
    return value.strip()


parts = ["# Помощь — Прогноз транспорта", "", "*Полное описание приложения из раздела «Помощь».*", ""]
for section in sections:
    parts.append(to_markdown(section))
    parts.append("")

OUTPUT.write_text("\n".join(parts).strip() + "\n", encoding="utf-8")
print(f"Generated {OUTPUT} ({len(sections)} sections)")
