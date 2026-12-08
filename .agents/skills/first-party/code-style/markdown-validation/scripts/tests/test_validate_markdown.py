"""Tests for validate_markdown.py. Run from the scripts directory:

    python3 -m unittest discover -s tests
"""

from __future__ import annotations

import datetime as dt
import io
import subprocess
import sys
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))

import validate_markdown as vm  # noqa: E402

GOOD_SKILL = """---
name: sample-skill
description: Use when testing the validator.
metadata:
  author: Mihai-Cristian Condrea
  last-updated: '2026-01-02'
  keywords:
  - testing
  - markdown
---

# Sample skill
"""


class Workspace:
    """A temporary Git repository holding the given files."""

    def __init__(self, files):
        self._dir = tempfile.TemporaryDirectory()
        self.root = Path(self._dir.name)
        subprocess.run(["git", "init", "-q", str(self.root)], check=True)
        for name, text in files.items():
            path = self.root / name
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_text(text, encoding="utf-8")

    def findings(self, *checks):
        return vm.validate([str(self.root)], checks=checks or vm.ALL_CHECKS)

    def close(self):
        self._dir.cleanup()


def rules(findings):
    return sorted((f.rule, f.severity) for f in findings)


class Formatting(unittest.TestCase):
    def test_formatter_changes_are_errors_with_their_rule(self):
        ws = Workspace({"a.md": "one\ntwo\n\n| aa | b |\n|-|-|\n"})
        try:
            self.assertEqual([("format/align-table", "error"), ("format/unwrap-paragraph", "error")], rules(ws.findings("format")))
        finally:
            ws.close()

    def test_formatted_file_passes(self):
        ws = Workspace({"a.md": "one two\n\n| a | b |\n|---|---|\n"})
        try:
            self.assertEqual([], ws.findings())
        finally:
            ws.close()

    def test_mixed_line_endings_are_a_warning(self):
        ws = Workspace({})
        (ws.root / "a.md").write_bytes(b"a\r\nb\n")
        try:
            self.assertEqual([("format/skipped", "warning")], rules(ws.findings("format")))
        finally:
            ws.close()

    def test_non_utf8_is_an_error(self):
        ws = Workspace({})
        (ws.root / "a.md").write_bytes(b"\xff\xfe")
        try:
            self.assertEqual([("encoding", "error")], rules(ws.findings()))
        finally:
            ws.close()


class Structure(unittest.TestCase):
    def check(self, text, path="doc.md"):
        ws = Workspace({path: text})
        try:
            return rules(ws.findings("structure"))
        finally:
            ws.close()

    def test_unclosed_fence(self):
        self.assertEqual([("structure/unclosed-fence", "error")], self.check("```kotlin\nval a = 1\n"))

    def test_closed_fences_including_in_blockquotes_and_lists(self):
        self.assertEqual([], self.check("```\na\n```\n\n> ```\n> b\n> ```\n\n- item\n\n  ~~~~\n  c\n  ~~~~\n"))

    def test_unclosed_html_comment(self):
        self.assertEqual([("structure/unclosed-comment", "error")], self.check("<!-- never closed\n\ntext\n"))

    def test_heading_skip_is_a_warning(self):
        self.assertEqual([("structure/heading-skip", "warning")], self.check("# A\n\n### C\n"))

    def test_table_with_mismatched_delimiter(self):
        self.assertEqual([("structure/table-shape", "error")], self.check("| a | b | c |\n|---|---|\n"))

    def test_row_with_extra_cells(self):
        self.assertEqual([("structure/table-shape", "warning")], self.check("| a | b |\n|---|---|\n| 1 | 2 | 3 |\n"))

    def test_official_skill_problems_are_warnings(self):
        self.assertEqual([("structure/unclosed-fence", "warning")],
                         self.check("```\nx\n", path=".agents/skills/official/vendor/x/notes.md"))


class Links(unittest.TestCase):
    def test_missing_file_and_anchor(self):
        ws = Workspace({
            "docs/a.md": "# Title\n\n## Second part\n\n[ok](b.md) [ok](b.md#target-heading) [ok](#second-part)\n"
                         "[missing](nope.md) [bad anchor](b.md#nope) [bad self](#nope)\n",
            "docs/b.md": "# Target heading\n",
        })
        try:
            found = ws.findings("links")
            self.assertEqual(
                [("links/missing-anchor", "error"), ("links/missing-anchor", "error"), ("links/missing-file", "error")],
                rules(found),
            )
        finally:
            ws.close()

    def test_github_anchor_rules(self):
        ws = Workspace({
            "a.md": "# Hello, World!\n\n## Hello, World!\n\n### `code` and _emphasis_\n\n<a name=\"custom\"></a>\n\n"
                    "[a](#hello-world) [b](#hello-world-1) [c](#code-and-emphasis) [d](#custom)\n",
        })
        try:
            self.assertEqual([], ws.findings("links"))
        finally:
            ws.close()

    def test_urls_code_placeholders_and_repo_root_links(self):
        ws = Workspace({
            "README.md": "x\n",
            "docs/a.md": "[web](https://example.com) [mail](mailto:a@b.c) `[code](missing.md)` [p](<path>/x.md)\n"
                         "[root](/README.md)\n\n```\n[fenced](missing.md)\n```\n",
        })
        try:
            self.assertEqual([], ws.findings("links"))
        finally:
            ws.close()

    def test_skill_file_links_are_left_to_the_manifest(self):
        ws = Workspace({".agents/skills/first-party/x/notes.md": "[gone](references/gone.md)\n"})
        try:
            self.assertEqual([], ws.findings("links"))
        finally:
            ws.close()

    def test_github_slug(self):
        self.assertEqual("hello-world", vm.github_slug("Hello, World!"))
        self.assertEqual("snake_case-and-émoji-", vm.github_slug("snake_case and émoji 🎨"))


class SkillFrontmatter(unittest.TestCase):
    def check(self, text, path=".agents/skills/first-party/sample-skill/SKILL.md"):
        ws = Workspace({path: text})
        try:
            return [(f.rule, f.severity, f.message) for f in ws.findings("skill")]
        finally:
            ws.close()

    def test_complete_first_party_metadata(self):
        self.assertEqual([], self.check(GOOD_SKILL))

    def test_missing_metadata(self):
        text = "---\nname: sample-skill\ndescription: x\n---\n"
        self.assertEqual([("skill/metadata", "error", "first-party skills need a metadata mapping")], self.check(text))

    def test_each_metadata_field(self):
        text = GOOD_SKILL.replace("Mihai-Cristian Condrea", "Someone").replace("'2026-01-02'", "2026-01-02")
        text = text.replace("  - markdown\n", "  - Testing\n")
        messages = [m for _, _, m in self.check(text)]
        self.assertIn("metadata.author must be 'Mihai-Cristian Condrea'", messages)
        self.assertIn("metadata.last-updated must be a quoted 'YYYY-MM-DD' date", messages)
        self.assertIn("metadata.keywords has duplicates", messages)

    def test_future_date(self):
        future = (dt.date.today() + dt.timedelta(days=2)).isoformat()
        messages = [m for _, _, m in self.check(GOOD_SKILL.replace("2026-01-02", future))]
        self.assertTrue(any("in the future" in m for m in messages))

    def test_name_must_match_directory(self):
        messages = [m for _, _, m in self.check(GOOD_SKILL, path=".agents/skills/first-party/other/SKILL.md")]
        self.assertTrue(any("differs from its directory" in m for m in messages))

    def test_invalid_yaml(self):
        self.assertEqual("skill/frontmatter", self.check("---\nname: [unclosed\n---\n")[0][0])

    def test_official_skills_only_get_spec_warnings(self):
        text = "---\nname: Wrong_Name\ndescription: x\nmetadata:\n  author: Google LLC\n---\n"
        found = self.check(text, path=".agents/skills/official/google/wrong-name/SKILL.md")
        self.assertTrue(found)
        self.assertTrue(all(severity == "warning" for _, severity, _ in found))


class CommandLine(unittest.TestCase):
    def run_main(self, *args):
        out, err = io.StringIO(), io.StringIO()
        with redirect_stdout(out), redirect_stderr(err):
            code = vm.main(list(args))
        return code, out.getvalue(), err.getvalue()

    def test_exit_codes_and_strict(self):
        ws = Workspace({"a.md": "# A\n\n### C\n"})
        try:
            self.assertEqual(0, self.run_main(str(ws.root))[0])
            self.assertEqual(1, self.run_main("--strict", str(ws.root))[0])
        finally:
            ws.close()

    def test_json_output_and_read_only(self):
        ws = Workspace({"a.md": "one\ntwo\n"})
        try:
            code, out, _ = self.run_main("--json", str(ws.root))
            self.assertEqual(1, code)
            self.assertIn('"rule": "format/unwrap-paragraph"', out)
            self.assertEqual("one\ntwo\n", (ws.root / "a.md").read_text(encoding="utf-8"))
        finally:
            ws.close()


if __name__ == "__main__":
    unittest.main()
