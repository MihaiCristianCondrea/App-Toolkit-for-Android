#!/usr/bin/env python3
"""Locate TODO and FIXME markers in first-party Kotlin comments."""
import argparse
import os
from pathlib import Path
import re

SKIP_DIRS = {".agents", ".git", ".gradle", "build", "node_modules"}
TOKEN = re.compile(r'''/\*|\*/|//|"""|["']''')
MARKER = re.compile(r"\b(?:TODO|FIXME)\b")


def comments(source: str):
    """Yield the offset and text of each Kotlin comment, skipping literals."""
    position = 0
    while match := TOKEN.search(source, position):
        token = match.group()
        start = match.start()
        position = match.end()
        if token == "//":
            end = source.find("\n", position)
            position = len(source) if end == -1 else end
            yield start, source[start:position]
        elif token == "/*":
            depth = 1
            while depth and (delimiter := TOKEN.search(source, position)):
                position = delimiter.end()
                if delimiter.group() == "/*":
                    depth += 1
                elif delimiter.group() == "*/":
                    depth -= 1
            if depth:
                position = len(source)
            yield start, source[start:position]
        elif token == '"""':
            end = source.find(token, position)
            position = len(source) if end == -1 else end + len(token)
        elif token in {'"', "'"}:
            while position < len(source):
                char = source[position]
                position += 1
                if char == "\\":
                    position += 1
                elif char == token or char == "\n":
                    break


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("root", type=Path, help="Repository or source directory to scan")
    root = parser.parse_args().root
    if not root.is_dir():
        parser.error(f"not a directory: {root}")

    for directory, dirs, files in os.walk(root):
        dirs[:] = sorted(d for d in dirs if d not in SKIP_DIRS)
        for filename in sorted(files):
            path = Path(directory) / filename
            if path.suffix not in {".kt", ".kts"}:
                continue
            source = path.read_text(encoding="utf-8-sig")
            for offset, comment in comments(source):
                for match in MARKER.finditer(comment):
                    line = source.count("\n", 0, offset + match.start()) + 1
                    print(f"{path.relative_to(root)}:{line}: {match.group()}")


if __name__ == "__main__":
    main()
