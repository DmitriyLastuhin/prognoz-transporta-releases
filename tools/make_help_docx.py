"""Собирает Справка_Прогноз_транспорта.docx из docs/HELP.md."""

import re
from pathlib import Path

from docx import Document

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "docs" / "HELP.md"
TARGET = ROOT / "Справка_Прогноз_транспорта.docx"

text = SOURCE.read_text(encoding="utf-8")
document = Document()
title_done = False
paragraph_lines = []


def add_text_runs(paragraph, value):
    # Простая поддержка **жирного** и *курсива*.
    token = re.split(r"(\*\*.*?\*\*|\*.*?\*)", value)
    for part in token:
        if not part:
            continue
        if part.startswith("**") and part.endswith("**"):
            paragraph.add_run(part[2:-2]).bold = True
        elif part.startswith("*") and part.endswith("*"):
            paragraph.add_run(part[1:-1]).italic = True
        else:
            paragraph.add_run(part)


def flush_paragraph():
    if not paragraph_lines:
        return
    value = " ".join(line.strip() for line in paragraph_lines).strip()
    paragraph_lines.clear()
    if not value:
        return
    value = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", r"\1 (\2)", value)
    add_text_runs(document.add_paragraph(), value)


for raw_line in text.splitlines():
    line = raw_line.rstrip()
    if line.startswith("# ") and not title_done:
        flush_paragraph()
        document.add_heading(line[2:].strip(), level=0)
        title_done = True
    elif line.startswith("## "):
        flush_paragraph()
        document.add_heading(line[3:].strip(), level=1)
    elif line.startswith("### "):
        flush_paragraph()
        document.add_heading(line[4:].strip(), level=2)
    elif line.strip() == "":
        flush_paragraph()
    else:
        paragraph_lines.append(line)

flush_paragraph()
document.save(TARGET)

check = Document(TARGET)
print(f"Saved {TARGET}; paragraphs={len(check.paragraphs)}; headings={sum(1 for p in check.paragraphs if p.style.name.startswith('Heading') or p.style.name == 'Title')}")
