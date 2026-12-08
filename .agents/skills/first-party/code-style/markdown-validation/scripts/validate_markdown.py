#!/usr/bin/env python3
"""Read-only Markdown validator: formatting compliance, structure, local references and skill
frontmatter.

Formatting compliance is whatever the markdown-formatting skill's format_markdown.py would
change; this script imports it rather than repeating its rules. Skill discovery, manifest
registration and skill bundle paths (``$SKILL_ROOT/...``, ``references/...``,
``.agents/skills/...`` mentions and file links inside skills) stay with the repository's
skills_manifest.py.

Usage:
    python3 validate_markdown.py [options] PATH [PATH ...]

PATH may be a file, a directory or a repository root. Nothing is ever written. Exit status: 0
when no errors are found (warnings allowed unless --strict), 1 when errors are found, 2 on usage
or setup errors.

Requires Python 3.9+ and the packages in requirements.txt.
"""

from __future__ import annotations

import argparse
import datetime as dt
import json
import re
import subprocess
import sys
import unicodedata
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Dict, List, Optional, Sequence, Set
from urllib.parse import unquote

FORMATTER_DIR = Path(__file__).resolve().parents[2] / "markdown-formatting" / "scripts"
sys.path.insert(0, str(FORMATTER_DIR))

try:
    import format_markdown as fm  # noqa: E402
    import yaml  # noqa: E402
except ImportError as exc:  # pragma: no cover - exercised only without dependencies
    sys.stderr.write(
        f"validate_markdown.py needs the markdown-formatting skill beside it and PyYAML ({exc}); "
        "pip install -r requirements.txt\n"
    )
    raise

FIRST_PARTY_AUTHOR = "Mihai-Cristian Condrea"
SKILL_NAME_RE = re.compile(r"^[a-z0-9]+(?:-[a-z0-9]+)*$")
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
URL_SCHEME_RE = re.compile(r"^[A-Za-z][A-Za-z0-9+.-]*:")
HTML_ANCHOR_RE = re.compile(r"""<[^>]*\s(?:id|name)\s*=\s*["']([^"']+)["']""", re.IGNORECASE)
PLACEHOLDER_RE = re.compile(r"[<>{}$*]|\.\.\.")
FRONT_MATTER_RE = re.compile(r"\A﻿?---[ \t]*\n(.*?)\n(?:---|\.\.\.)[ \t]*(?:\n|\Z)", re.DOTALL)


@dataclass
class Finding:
    path: str
    line: int
    severity: str  # "error" or "warning"
    rule: str
    message: str

    def text(self) -> str:
        return f"{self.path}:{self.line}: {self.severity}: [{self.rule}] {self.message}"


def classification(path: Path) -> str:
    """first-party, official or third-party for skill files, project for everything else."""
    parts = path.as_posix().split("/")
    for label in ("first-party", "official", "third-party"):
        if label in parts:
            return label
    return "project"


def owner_severity(path: Path) -> str:
    """Official and third-party skills are kept as published: their structure and link problems
    are reported, not failed."""
    return "warning" if classification(path) in ("official", "third-party") else "error"


# --------------------------------------------------------------------------------------------
# Headings and anchors
# --------------------------------------------------------------------------------------------


def github_slug(text: str) -> str:
    """GitHub's heading anchor: lower case, punctuation removed except hyphens and underscores,
    spaces turned into hyphens."""
    lowered = text.strip().lower()
    kept = []
    for char in lowered:
        if char in ("-", "_", " "):
            kept.append(char)
        elif unicodedata.category(char)[0] in ("L", "N", "M"):
            kept.append(char)
    return "".join(kept).replace(" ", "-")


def _inline_text(token) -> str:
    parts: List[str] = []
    for child in token.children or []:
        if child.type in ("text", "code_inline"):
            parts.append(child.content)
        elif child.type in ("softbreak", "hardbreak"):
            parts.append(" ")
    return "".join(parts)


class Document:
    """One parsed Markdown file with its anchors, links and source lines."""

    def __init__(self, path: Path, text: str):
        self.path = path
        self.text = text
        lf = text.lstrip("﻿").replace("\r\n", "\n")
        self.lines = lf.split("\n")
        skip = fm.front_matter_end(self.lines)
        self.tokens = fm._PARSER.parse("\n".join([""] * skip + self.lines[skip:]), {})
        self._anchors: Optional[Set[str]] = None

    @property
    def anchors(self) -> Set[str]:
        if self._anchors is None:
            anchors: Set[str] = set()
            seen: Dict[str, int] = {}
            for index, token in enumerate(self.tokens):
                if token.type == "heading_open":
                    slug = github_slug(_inline_text(self.tokens[index + 1]))
                    count = seen.get(slug, 0)
                    anchors.add(slug if count == 0 else f"{slug}-{count}")
                    seen[slug] = count + 1
            anchors.update(match.group(1) for match in HTML_ANCHOR_RE.finditer(self.text))
            self._anchors = anchors
        return self._anchors

    def links(self):
        """(line, target) for every link and image the parser found, in code or not."""
        for token in self.tokens:
            if token.type != "inline":
                continue
            line = token.map[0] + 1 if token.map else 1
            for child in token.children or []:
                if child.type == "link_open":
                    yield line, child.attrs.get("href", "")
                elif child.type == "image":
                    yield line, child.attrs.get("src", "")


# --------------------------------------------------------------------------------------------
# Checks
# --------------------------------------------------------------------------------------------


def check_formatting(path: Path, rel: str, text: str) -> List[Finding]:
    result = fm.format_text(text)
    if result.skipped:
        return [Finding(rel, 1, "warning", "format/skipped", result.skipped)]
    return [
        Finding(rel, change.start_line, "error", f"format/{change.rule}",
                "not formatted; run format_markdown.py --write")
        for change in result.changes
    ]


def check_structure(doc: Document, rel: str) -> List[Finding]:
    severity = owner_severity(doc.path)
    findings: List[Finding] = []
    previous_level = 0
    for index, token in enumerate(doc.tokens):
        line = token.map[0] + 1 if token.map else 1
        if token.type == "fence" and token.map:
            last = doc.lines[token.map[1] - 1] if token.map[1] - 1 < len(doc.lines) else ""
            closing = fm.CONTAINER_PREFIX_RE.sub("", last, count=1).strip()
            marker = token.markup
            closed = token.map[1] - token.map[0] >= 2 and closing.startswith(marker[0] * len(marker)) and set(closing) <= {marker[0]}
            if not closed:
                findings.append(Finding(rel, line, severity, "structure/unclosed-fence",
                                        f"code block opened with {marker} is never closed"))
        elif token.type == "html_block" and token.content.lstrip().startswith("<!--") and "-->" not in token.content:
            findings.append(Finding(rel, line, severity, "structure/unclosed-comment", "HTML comment is never closed"))
        elif token.type == "heading_open":
            level = int(token.tag[1])
            if previous_level and level > previous_level + 1:
                findings.append(Finding(rel, line, "warning", "structure/heading-skip",
                                        f"heading level jumps from {previous_level} to {level}"))
            previous_level = level
        elif token.type == "paragraph_open" and token.map:
            start, end = token.map
            body_lines = [fm.CONTAINER_PREFIX_RE.sub("", doc.lines[i], count=1) for i in range(start, end)]
            for offset, body in enumerate(body_lines):
                if offset > 0 and fm.DELIMITER_ROW_RE.match(body.strip()) and "|" in body_lines[offset - 1]:
                    findings.append(Finding(rel, start + offset, severity, "structure/table-shape",
                                            "table header and delimiter row have different numbers of columns"))
        elif token.type == "table_open" and token.map:
            columns = 0
            for follower in doc.tokens[index + 1:]:
                if follower.type == "th_open":
                    columns += 1
                elif follower.type == "thead_close":
                    break
            for offset in range(token.map[0] + 2, token.map[1]):
                cells = fm.split_table_row(fm.CONTAINER_PREFIX_RE.sub("", doc.lines[offset], count=1))
                if len(cells) > columns:
                    findings.append(Finding(rel, offset + 1, "warning", "structure/table-shape",
                                            f"row has {len(cells)} cells; the table has {columns} columns"))
    return findings


def _repo_root(path: Path) -> Optional[Path]:
    try:
        out = subprocess.run(["git", "-C", str(path.parent), "rev-parse", "--show-toplevel"],
                             check=True, capture_output=True, text=True).stdout.strip()
        return Path(out)
    except (OSError, subprocess.CalledProcessError):
        return None


def check_links(doc: Document, rel: str, documents: Dict[Path, "Document"], repo_root: Optional[Path]) -> List[Finding]:
    """Relative links and images point at files that exist, and fragments at headings or
    anchors that exist. File links inside skill directories are skills_manifest.py's."""
    findings: List[Finding] = []
    severity = owner_severity(doc.path)
    # skills_manifest.py checks file links under the repository's own .agents/skills/.
    in_manifest_scope = False
    if repo_root is not None:
        try:
            in_manifest_scope = doc.path.resolve().relative_to(repo_root.resolve()).as_posix().startswith(".agents/skills/")
        except ValueError:
            pass
    for line, target in doc.links():
        target = target.strip()
        if not target or URL_SCHEME_RE.match(target) or target.startswith("//") or PLACEHOLDER_RE.search(target):
            continue
        path_part, _, fragment = target.partition("#")
        path_part = unquote(path_part.split("?", 1)[0])
        if path_part:
            if path_part.startswith("/"):
                if repo_root is None:
                    continue
                resolved = (repo_root / path_part.lstrip("/")).resolve()
            else:
                resolved = (doc.path.parent / path_part).resolve()
            if not resolved.exists():
                if not in_manifest_scope:
                    findings.append(Finding(rel, line, severity, "links/missing-file", f"link target {path_part!r} does not exist"))
                continue
        else:
            resolved = doc.path.resolve()
        if fragment and resolved.suffix.lower() in fm.MARKDOWN_SUFFIXES and resolved.is_file():
            target_doc = documents.get(resolved)
            if target_doc is None:
                try:
                    target_doc = Document(resolved, resolved.read_text(encoding="utf-8"))
                except (OSError, UnicodeDecodeError):
                    continue
                documents[resolved] = target_doc
            anchor = unquote(fragment)
            if anchor not in target_doc.anchors and anchor.lower() not in target_doc.anchors:
                findings.append(Finding(rel, line, severity, "links/missing-anchor",
                                        f"no heading or anchor #{anchor} in {resolved.name}"))
    return findings


def check_skill_frontmatter(path: Path, rel: str, text: str) -> List[Finding]:
    """Agent Skills fields for every SKILL.md, and the project's metadata for first-party ones.
    Whether name and description exist at all is skills_manifest.py's check."""
    party = classification(path)
    match = FRONT_MATTER_RE.match(text.replace("\r\n", "\n"))
    if not match:
        return [Finding(rel, 1, "error" if party == "first-party" else "warning", "skill/frontmatter",
                        "SKILL.md has no YAML front matter")]
    try:
        data = yaml.safe_load(match.group(1)) or {}
    except yaml.YAMLError as exc:
        return [Finding(rel, 1, "error", "skill/frontmatter", f"front matter is not valid YAML: {exc}")]
    if not isinstance(data, dict):
        return [Finding(rel, 1, "error", "skill/frontmatter", "front matter is not a mapping")]

    severity = "error" if party == "first-party" else "warning"
    findings: List[Finding] = []
    name = data.get("name")
    if isinstance(name, str) and name:
        if not SKILL_NAME_RE.match(name) or len(name) > 64:
            findings.append(Finding(rel, 1, severity, "skill/name",
                                    f"name {name!r} must be lower-case letters, digits and hyphens, at most 64 characters"))
        if name != path.parent.name:
            findings.append(Finding(rel, 1, severity, "skill/name", f"name {name!r} differs from its directory {path.parent.name!r}"))
    description = data.get("description")
    if isinstance(description, str) and len(description) > 1024:
        findings.append(Finding(rel, 1, severity, "skill/description",
                                f"description is {len(description)} characters; the limit is 1024"))

    if party != "first-party":
        return findings
    metadata = data.get("metadata")
    if not isinstance(metadata, dict):
        return findings + [Finding(rel, 1, "error", "skill/metadata", "first-party skills need a metadata mapping")]
    if metadata.get("author") != FIRST_PARTY_AUTHOR:
        findings.append(Finding(rel, 1, "error", "skill/metadata", f"metadata.author must be {FIRST_PARTY_AUTHOR!r}"))
    updated = metadata.get("last-updated")
    if not isinstance(updated, str) or not DATE_RE.match(updated):
        findings.append(Finding(rel, 1, "error", "skill/metadata",
                                "metadata.last-updated must be a quoted 'YYYY-MM-DD' date"))
    else:
        try:
            when = dt.date.fromisoformat(updated)
        except ValueError:
            findings.append(Finding(rel, 1, "error", "skill/metadata", f"metadata.last-updated {updated!r} is not a date"))
        else:
            if when > dt.date.today():
                findings.append(Finding(rel, 1, "error", "skill/metadata", f"metadata.last-updated {updated} is in the future"))
    keywords = metadata.get("keywords")
    if not isinstance(keywords, list) or not keywords or not all(isinstance(k, str) and k.strip() for k in keywords):
        findings.append(Finding(rel, 1, "error", "skill/metadata", "metadata.keywords must be a non-empty list of strings"))
    elif len({k.strip().lower() for k in keywords}) != len(keywords):
        findings.append(Finding(rel, 1, "error", "skill/metadata", "metadata.keywords has duplicates"))
    return findings


# --------------------------------------------------------------------------------------------
# Entry point
# --------------------------------------------------------------------------------------------

ALL_CHECKS = ("format", "structure", "links", "skill")


def validate(paths: Sequence[str], excludes: Sequence[str] = (), checks: Sequence[str] = ALL_CHECKS) -> List[Finding]:
    files = fm.discover_markdown_files(paths, excludes)
    documents: Dict[Path, Document] = {}
    findings: List[Finding] = []
    cwd = Path.cwd()
    for path in files:
        try:
            rel = path.resolve().relative_to(cwd).as_posix()
        except ValueError:
            rel = path.as_posix()
        try:
            text = path.read_bytes().decode("utf-8")
        except UnicodeDecodeError:
            findings.append(Finding(rel, 1, "error", "encoding", "file is not UTF-8"))
            continue
        except OSError as exc:
            findings.append(Finding(rel, 1, "error", "encoding", f"cannot read: {exc}"))
            continue
        doc = Document(path, text)
        documents[path.resolve()] = doc
        if "format" in checks:
            findings.extend(check_formatting(path, rel, text))
        if "structure" in checks:
            findings.extend(check_structure(doc, rel))
        if "links" in checks:
            findings.extend(check_links(doc, rel, documents, _repo_root(path)))
        if "skill" in checks and path.name == "SKILL.md":
            findings.extend(check_skill_frontmatter(path, rel, text))
    return findings


def main(argv: Optional[Sequence[str]] = None) -> int:
    parser = argparse.ArgumentParser(description="Validate Markdown formatting, structure, local references and skill frontmatter.")
    parser.add_argument("paths", nargs="+", help="files, directories or repository roots")
    parser.add_argument("--exclude", action="append", default=[], help="glob of paths to skip; repeatable")
    parser.add_argument("--only", action="append", choices=ALL_CHECKS, help="run only these checks; repeatable")
    parser.add_argument("--strict", action="store_true", help="fail on warnings too")
    parser.add_argument("--json", action="store_true", help="print findings as JSON")
    parser.add_argument("--quiet", action="store_true", help="print only errors and the summary")
    args = parser.parse_args(argv)

    try:
        findings = validate(args.paths, args.exclude, args.only or ALL_CHECKS)
    except FileNotFoundError as exc:
        print(f"error: no such file or directory: {exc}", file=sys.stderr)
        return 2

    errors = [f for f in findings if f.severity == "error"]
    warnings = [f for f in findings if f.severity == "warning"]
    if args.json:
        print(json.dumps([asdict(f) for f in findings], indent=2))
    else:
        for finding in findings:
            if args.quiet and finding.severity != "error":
                continue
            print(finding.text())
    print(f"{len(errors)} errors, {len(warnings)} warnings", file=sys.stderr)
    if errors or (args.strict and warnings):
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())
