#!/usr/bin/env python3
"""Mechanical Markdown formatter: unwraps hard-wrapped paragraphs and aligns GFM tables.

The formatter parses each file with a CommonMark parser (markdown-it-py with GitHub tables and
footnotes), rewrites only the source lines of paragraphs and tables the parser found, and leaves
everything else byte for byte: code, HTML blocks, front matter, headings, link reference
definitions, math blocks and anything it cannot rewrite with certainty. Before returning a
result it parses the new text again and compares the document structure with the original; a
file whose structure would change is left as it was.

Usage:
    python3 format_markdown.py [--check | --diff | --write] [options] PATH [PATH ...]

PATH may be a file, a directory or a repository root. --check is the default and changes
nothing. Exit status: 0 when every file is formatted, 1 when a file would change (--check,
--diff), 2 on usage or read errors.

Requires Python 3.9+ and the packages in requirements.txt.
"""

from __future__ import annotations

import argparse
import difflib
import fnmatch
import os
import re
import subprocess
import sys
import unicodedata
from dataclasses import dataclass, field
from pathlib import Path
from typing import Iterable, List, Optional, Sequence, Tuple

try:
    from markdown_it import MarkdownIt
    from markdown_it.token import Token
    from mdit_py_plugins.footnote import footnote_plugin
except ImportError:  # pragma: no cover - exercised only without dependencies
    sys.stderr.write(
        "format_markdown.py needs markdown-it-py and mdit-py-plugins: "
        "pip install -r requirements.txt\n"
    )
    raise

MARKDOWN_SUFFIXES = (".md", ".markdown")
DEFAULT_EXCLUDED_DIRS = frozenset({".git", ".gradle", ".idea", "build", "node_modules", ".venv", "__pycache__"})

# A GitHub alert marker must stay alone on the first line of its blockquote.
ALERT_RE = re.compile(r"^\[!(?:NOTE|TIP|IMPORTANT|WARNING|CAUTION)\]$", re.IGNORECASE)
# Box-drawing characters that start the lines of a file tree written outside a code block.
TREE_LINE_RE = re.compile(r"^[\s─-╿]*[─-╿]")
DELIMITER_CELL_RE = re.compile(r"^:?-+:?$")
# A line shaped like a GFM delimiter row, such as ``|---|:--:|`` or ``--- | ---``.
DELIMITER_ROW_RE = re.compile(r"^\|?\s*:?-+:?\s*(?:\|\s*:?-+:?\s*)+\|?\s*$|^\|\s*:?-+:?\s*\|\s*$")
CONTAINER_PREFIX_RE = re.compile(r"^((?:[ \t]*>)*[ \t]*)")


@dataclass
class Options:
    """Which rules apply."""

    unwrap: bool = True
    tables: bool = True
    final_newline: bool = True


@dataclass
class Change:
    """One rewrite, with the 1-based source lines it replaced."""

    rule: str
    start_line: int
    end_line: int


@dataclass
class FormatResult:
    """The formatted text, what changed, and why a file was left alone when it was."""

    text: str
    changes: List[Change] = field(default_factory=list)
    skipped: Optional[str] = None

    @property
    def changed(self) -> bool:
        return bool(self.changes)


def build_parser() -> MarkdownIt:
    """CommonMark with raw HTML, plus the GitHub extensions that change block structure."""
    return MarkdownIt("commonmark", {"html": True}).enable(["table", "strikethrough"]).use(footnote_plugin)


_PARSER = build_parser()


# --------------------------------------------------------------------------------------------
# Text width for table alignment
# --------------------------------------------------------------------------------------------


def display_width(text: str) -> int:
    """Monospace columns: wide and fullwidth characters take two, combining marks and
    zero-width characters none."""
    width = 0
    for char in text:
        if unicodedata.combining(char) or unicodedata.category(char) in ("Mn", "Me", "Cf"):
            continue
        width += 2 if unicodedata.east_asian_width(char) in ("W", "F") else 1
    return width


# --------------------------------------------------------------------------------------------
# Front matter
# --------------------------------------------------------------------------------------------


def front_matter_end(lines: Sequence[str]) -> int:
    """The number of leading lines that are YAML (``---``) or TOML (``+++``) front matter, or 0.

    Front matter starts on the first line and runs to its closing delimiter. Without a closing
    delimiter the opening line is ordinary Markdown, such as a thematic break.
    """
    if not lines:
        return 0
    first = lines[0].lstrip("﻿").rstrip()
    if first == "---":
        closers = ("---", "...")
    elif first == "+++":
        closers = ("+++",)
    else:
        return 0
    for index in range(1, len(lines)):
        if lines[index].rstrip() in closers:
            return index + 1
    return 0


# --------------------------------------------------------------------------------------------
# Paragraphs
# --------------------------------------------------------------------------------------------


def _ends_with_hard_break(raw_line: str) -> bool:
    """Two or more trailing spaces, or an odd run of trailing backslashes (an even run is an
    escaped backslash). A backslash inside a code span is not a break, but keeping the line
    break there changes nothing either."""
    if raw_line.endswith("  "):
        return True
    stripped = raw_line.rstrip(" \t")
    trailing = len(stripped) - len(stripped.rstrip("\\"))
    return trailing % 2 == 1


def _unwrap_paragraph(lines: List[str], start: int, end: int, content: str) -> Optional[List[str]]:
    """The paragraph's lines joined into one line per hard-break-separated segment, or None
    when the paragraph should stay as written."""
    count = end - start
    if count < 2:
        return None
    content_lines = content.split("\n")
    if len(content_lines) != count:
        return None

    prefixes: List[str] = []
    bodies: List[str] = []
    for offset in range(count):
        raw = lines[start + offset]
        body = content_lines[offset].rstrip(" \t")
        trimmed = raw.rstrip(" \t")
        if not body or not trimmed.endswith(body):
            return None
        prefixes.append(trimmed[: len(trimmed) - len(body)])
        bodies.append(body)

    for body in bodies:
        # Display math and file trees read line by line in the source; leave them alone.
        if body.startswith("$$") or body.endswith("$$") or TREE_LINE_RE.match(body):
            return None
    # Rows of a table the parser rejected, such as one whose header and delimiter row disagree,
    # are a paragraph to it. Joining them would bury the author's table; the validator reports it.
    if any(DELIMITER_ROW_RE.match(body) for body in bodies) or sum(body.startswith("|") for body in bodies) >= 2:
        return None

    in_blockquote = ">" in prefixes[0]
    output: List[str] = []
    current = prefixes[0] + bodies[0]
    for offset in range(count - 1):
        raw = lines[start + offset]
        keep_break = _ends_with_hard_break(raw) or (
            offset == 0 and in_blockquote and ALERT_RE.match(bodies[0]) is not None
        )
        if keep_break:
            output.append(current + raw[len(raw.rstrip(" \t")):])
            nxt = lines[start + offset + 1]
            current = nxt.rstrip(" \t")
        else:
            current = current + " " + bodies[offset + 1]
    last_raw = lines[end - 1]
    output.append(current + last_raw[len(last_raw.rstrip(" \t")):])

    if output == lines[start:end]:
        return None
    return output


# --------------------------------------------------------------------------------------------
# Tables
# --------------------------------------------------------------------------------------------


def split_table_row(row: str) -> List[str]:
    """GFM cell split: an unescaped pipe always separates cells, also inside code spans, and a
    leading or trailing pipe is dropped. Cells keep their escapes and lose outer whitespace."""
    text = row.strip()
    if text.startswith("|"):
        text = text[1:]
    cells: List[str] = []
    current: List[str] = []
    index = 0
    ended_with_pipe = False
    while index < len(text):
        char = text[index]
        if char == "\\" and index + 1 < len(text):
            current.append(text[index : index + 2])
            index += 2
            ended_with_pipe = False
            continue
        if char == "|":
            cells.append("".join(current))
            current = []
            ended_with_pipe = True
        else:
            current.append(char)
            if not char.isspace():
                ended_with_pipe = False
        index += 1
    if not ended_with_pipe or "".join(current).strip():
        cells.append("".join(current))
    return [cell.strip() for cell in cells]


def _alignment(cell: str) -> Optional[str]:
    if not DELIMITER_CELL_RE.match(cell):
        return None
    left, right = cell.startswith(":"), cell.endswith(":")
    if left and right:
        return "center"
    if left:
        return "left"
    if right:
        return "right"
    return "none"


def _pad(text: str, width: int, align: str) -> str:
    gap = max(0, width - display_width(text))
    if align == "right":
        return " " * gap + text
    if align == "center":
        return " " * (gap // 2) + text + " " * (gap - gap // 2)
    return text + " " * gap


def _align_table(lines: List[str], start: int, end: int, columns: int) -> Optional[List[str]]:
    """The table's lines with aligned pipes, padded cells and full-width delimiter dashes, or None
    when it should stay as written."""
    rows = lines[start:end]
    prefixes = [CONTAINER_PREFIX_RE.match(row).group(1) for row in rows]
    prefix = prefixes[0]
    if any(p != prefix for p in prefixes):
        return None
    bodies = [row[len(prefix):] for row in rows]
    if any("|" not in body for body in bodies[:2]):
        return None

    header = split_table_row(bodies[0])
    alignments = [_alignment(cell) for cell in split_table_row(bodies[1])]
    if len(header) != columns or len(alignments) != columns or None in alignments:
        return None
    body_rows = [split_table_row(body) for body in bodies[2:]]
    if any(len(row) > columns for row in body_rows):
        return None
    body_rows = [row + [""] * (columns - len(row)) for row in body_rows]

    widths = []
    for column in range(columns):
        align = alignments[column]
        minimum = 3 if align == "center" else 2 if align in ("left", "right") else 1
        widths.append(max([minimum] + [display_width(row[column]) for row in [header] + body_rows]))

    def render(cells: List[str]) -> str:
        padded = [" " + _pad(cell, widths[i], alignments[i]) + " " for i, cell in enumerate(cells)]
        return (prefix + "|" + "|".join(padded) + "|").rstrip()

    delimiter_cells = []
    for column, width in enumerate(widths):
        total = width + 2
        align = alignments[column]
        if align == "center":
            delimiter_cells.append(":" + "-" * (total - 2) + ":")
        elif align == "left":
            delimiter_cells.append(":" + "-" * (total - 1))
        elif align == "right":
            delimiter_cells.append("-" * (total - 1) + ":")
        else:
            delimiter_cells.append("-" * total)

    output = [render(header), prefix + "|" + "|".join(delimiter_cells) + "|"]
    output.extend(render(row) for row in body_rows)
    if output == rows:
        return None
    return output


# --------------------------------------------------------------------------------------------
# Structure check
# --------------------------------------------------------------------------------------------

_VERBATIM_TYPES = frozenset({"fence", "code_block", "html_block", "html_inline", "code_inline", "math_block"})
_WHITESPACE_RE = re.compile(r"\s+")


def structure_signature(text: str) -> List[Tuple]:
    """The parsed document as comparable tuples: block structure, attributes and verbatim
    content exactly, inline content with whitespace runs collapsed, since a soft line break and
    a space render the same."""
    signature: List[Tuple] = []

    def visit(tokens: Iterable[Token]) -> None:
        for token in tokens:
            if token.type == "inline":
                rendered = _PARSER.renderer.renderInline(token.children or [], _PARSER.options, {})
                signature.append(("inline", _WHITESPACE_RE.sub(" ", rendered).strip()))
                continue
            content = token.content if token.type in _VERBATIM_TYPES else ""
            if token.type in ("html_block", "code_block"):
                # Both end at a blank line or the end of the file, so a final newline is not content.
                content = content.rstrip("\n")
            attrs = tuple(sorted((token.attrs or {}).items()))
            signature.append((token.type, token.tag, token.nesting, token.info, attrs, content))
            if token.children:
                visit(token.children)

    visit(_PARSER.parse(text, {}))
    return signature


# --------------------------------------------------------------------------------------------
# Formatting
# --------------------------------------------------------------------------------------------


def _detect_newline(text: str) -> Optional[str]:
    """``\\n`` or ``\\r\\n`` when the file uses one consistently, None when line endings are
    mixed or old Mac ``\\r``."""
    crlf = text.count("\r\n")
    lone_cr = text.count("\r") - crlf
    lone_lf = text.count("\n") - crlf
    if lone_cr:
        return None
    if crlf and lone_lf:
        return None
    return "\r\n" if crlf else "\n"


def _format_lf(text: str, options: Options) -> FormatResult:
    """Formats LF-only text without a byte order mark."""
    had_final_newline = text.endswith("\n")
    lines = text.split("\n")
    if had_final_newline:
        lines.pop()

    skip = front_matter_end(lines)
    parse_lines = [""] * skip + lines[skip:]
    tokens = _PARSER.parse("\n".join(parse_lines) + "\n", {})

    edits: List[Tuple[int, int, List[str], str]] = []
    for index, token in enumerate(tokens):
        if not token.map:
            continue
        start, end = token.map
        if start < skip:
            continue
        if options.unwrap and token.type == "paragraph_open":
            inline = tokens[index + 1]
            replacement = _unwrap_paragraph(lines, start, end, inline.content)
            if replacement is not None:
                edits.append((start, end, replacement, "unwrap-paragraph"))
        elif options.tables and token.type == "table_open":
            columns = 0
            for follower in tokens[index + 1 :]:
                if follower.type == "th_open":
                    columns += 1
                elif follower.type == "thead_close":
                    break
            replacement = _align_table(lines, start, end, columns)
            if replacement is not None:
                edits.append((start, end, replacement, "align-table"))

    def render(chosen: Sequence[Tuple[int, int, List[str], str]], final: bool) -> Tuple[str, List[Change]]:
        result_lines = list(lines)
        changes: List[Change] = []
        for start, end, replacement, rule in sorted(chosen, key=lambda edit: edit[0], reverse=True):
            result_lines[start:end] = replacement
            changes.append(Change(rule=rule, start_line=start + 1, end_line=end))
        changes.reverse()
        trimmed = 0
        if final:
            while len(result_lines) > 1 and result_lines[-1].strip() == "":
                result_lines.pop()
                trimmed += 1
        output = "\n".join(result_lines)
        if output and (had_final_newline or final):
            output += "\n"
        if final and output and (trimmed or not had_final_newline):
            changes.append(Change(rule="final-newline", start_line=len(result_lines), end_line=len(lines)))
        return output, changes

    original = structure_signature(text)

    def preserves(output: str) -> bool:
        return structure_signature(output) == original

    output, changes = render(edits, options.final_newline)
    if not changes:
        return FormatResult(text=text)
    if preserves(output):
        return FormatResult(text=output, changes=changes)

    # Some rewrite would change the document. Keep each rewrite that is safe on its own, then
    # check them together; give up on the file if the combination still differs.
    safe_edits = [edit for edit in edits if preserves(render([edit], False)[0])]
    final = options.final_newline and preserves(render([], True)[0])
    output, changes = render(safe_edits, final)
    if not changes:
        return FormatResult(text=text, skipped="formatting would change the parsed document; left as written")
    if preserves(output):
        return FormatResult(text=output, changes=changes)
    return FormatResult(text=text, skipped="formatting would change the parsed document; left as written")


def format_text(text: str, options: Optional[Options] = None) -> FormatResult:
    """Formats Markdown text. Line endings and a byte order mark are kept; text with mixed line
    endings is returned unchanged with a reason."""
    options = options or Options()
    bom = "﻿" if text.startswith("﻿") else ""
    body = text[len(bom):]
    newline = _detect_newline(body)
    if newline is None:
        return FormatResult(text=text, skipped="mixed or old Mac line endings; left as written")
    lf = body.replace("\r\n", "\n") if newline == "\r\n" else body
    first = _format_lf(lf, options)
    if first.skipped or not first.changed:
        return FormatResult(text=text, skipped=first.skipped)
    second = _format_lf(first.text, options)
    if second.changed:
        return FormatResult(text=text, skipped="formatting is not stable for this file; left as written")
    formatted = first.text.replace("\n", "\r\n") if newline == "\r\n" else first.text
    return FormatResult(text=bom + formatted, changes=first.changes)


# --------------------------------------------------------------------------------------------
# Files
# --------------------------------------------------------------------------------------------


def _git_files(directory: Path) -> Optional[List[Path]]:
    """Tracked and untracked, not ignored, files under a Git work tree, or None outside one."""
    try:
        output = subprocess.run(
            ["git", "-C", str(directory), "ls-files", "-z", "--cached", "--others", "--exclude-standard", "--", "."],
            check=True,
            capture_output=True,
        ).stdout
    except (OSError, subprocess.CalledProcessError):
        return None
    return [directory / name for name in output.decode("utf-8", "surrogateescape").split("\0") if name]


def discover_markdown_files(paths: Sequence[str], excludes: Sequence[str] = ()) -> List[Path]:
    """Markdown files named, or found under the directories named. Inside a Git work tree,
    ignored files are skipped; elsewhere, build and tool directories are."""
    found: List[Path] = []
    for raw in paths:
        path = Path(raw)
        if path.is_file():
            found.append(path)
            continue
        if not path.is_dir():
            raise FileNotFoundError(raw)
        candidates = _git_files(path)
        if candidates is None:
            candidates = []
            for root, dirs, files in os.walk(path):
                dirs[:] = sorted(d for d in dirs if d not in DEFAULT_EXCLUDED_DIRS)
                candidates.extend(Path(root) / name for name in files)
        found.extend(c for c in candidates if c.suffix.lower() in MARKDOWN_SUFFIXES and c.is_file())
    unique = sorted({p.resolve(): p for p in found}.values(), key=lambda p: p.as_posix())
    return [p for p in unique if not any(fnmatch.fnmatch(p.as_posix(), pattern) for pattern in excludes)]


@dataclass
class FileResult:
    path: Path
    original: str
    result: Optional[FormatResult]
    error: Optional[str] = None


def format_file(path: Path, options: Optional[Options] = None) -> FileResult:
    """Reads and formats one file without writing it. Files that are not UTF-8 are reported."""
    try:
        data = path.read_bytes()
    except OSError as exc:
        return FileResult(path, "", None, error=f"cannot read: {exc}")
    try:
        text = data.decode("utf-8")
    except UnicodeDecodeError:
        return FileResult(path, "", None, error="not UTF-8; left as written")
    return FileResult(path, text, format_text(text, options))


def _summary(changes: Sequence[Change]) -> str:
    counts = {}
    for change in changes:
        counts[change.rule] = counts.get(change.rule, 0) + 1
    return ", ".join(f"{count} {rule}" for rule, count in sorted(counts.items()))


def main(argv: Optional[Sequence[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Unwrap hard-wrapped Markdown paragraphs and align GFM tables.")
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--check", action="store_true", help="report files that would change (default)")
    mode.add_argument("--diff", action="store_true", help="print a unified diff of the changes")
    mode.add_argument("--write", action="store_true", help="rewrite files in place")
    parser.add_argument("--exclude", action="append", default=[], help="glob of paths to skip; repeatable")
    parser.add_argument("--no-unwrap", action="store_true", help="leave paragraphs as written")
    parser.add_argument("--no-tables", action="store_true", help="leave tables as written")
    parser.add_argument("--no-final-newline", action="store_true", help="leave the end of the file as written")
    parser.add_argument("--quiet", action="store_true", help="print only the summary")
    parser.add_argument("paths", nargs="+", help="files, directories or repository roots")
    args = parser.parse_args(argv)

    options = Options(unwrap=not args.no_unwrap, tables=not args.no_tables, final_newline=not args.no_final_newline)
    try:
        files = discover_markdown_files(args.paths, args.exclude)
    except FileNotFoundError as exc:
        print(f"error: no such file or directory: {exc}", file=sys.stderr)
        return 2

    changed = skipped = errors = 0
    rule_totals: dict = {}
    for path in files:
        outcome = format_file(path, options)
        if outcome.error:
            errors += 1
            print(f"{path}: {outcome.error}", file=sys.stderr)
            continue
        result = outcome.result
        if result.skipped:
            skipped += 1
            if not args.quiet:
                print(f"{path}: skipped: {result.skipped}", file=sys.stderr)
        if not result.changed:
            continue
        changed += 1
        for change in result.changes:
            rule_totals[change.rule] = rule_totals.get(change.rule, 0) + 1
        if args.write:
            with open(path, "w", encoding="utf-8", newline="") as handle:
                handle.write(result.text)
            if not args.quiet:
                print(f"{path}: formatted ({_summary(result.changes)})")
        elif args.diff:
            sys.stdout.writelines(
                difflib.unified_diff(
                    outcome.original.splitlines(keepends=True),
                    result.text.splitlines(keepends=True),
                    fromfile=f"a/{path.as_posix()}",
                    tofile=f"b/{path.as_posix()}",
                )
            )
        elif not args.quiet:
            print(f"{path}: would reformat ({_summary(result.changes)})")

    verb = "formatted" if args.write else "would reformat"
    totals = ", ".join(f"{count} {rule}" for rule, count in sorted(rule_totals.items())) or "no changes"
    print(f"{len(files)} files checked, {changed} {verb}, {skipped} skipped, {errors} errors ({totals})", file=sys.stderr)
    if errors:
        return 2
    return 1 if changed and not args.write else 0


if __name__ == "__main__":
    sys.exit(main())
