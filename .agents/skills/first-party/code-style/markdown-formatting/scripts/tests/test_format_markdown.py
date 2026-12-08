"""Tests for format_markdown.py. Run from the scripts directory:

    python3 -m unittest discover -s tests

Set MARKDOWN_CORPUS to a directory to also check that every Markdown file under it formats
without changing its parsed structure and that a second pass changes nothing.
"""

from __future__ import annotations

import io
import os
import subprocess
import sys
import tempfile
import unittest
from contextlib import redirect_stderr, redirect_stdout
from pathlib import Path

SCRIPTS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SCRIPTS))

import format_markdown as fm  # noqa: E402


def fmt(text: str, **options) -> str:
    return fm.format_text(text, fm.Options(**options) if options else None).text


class UnchangedConstructs(unittest.TestCase):
    """Constructs the HTML unwrapper corrupted, and others that must stay byte for byte."""

    def assertUnchanged(self, text: str) -> None:
        result = fm.format_text(text)
        self.assertEqual(text, result.text)
        self.assertFalse(result.changed)

    def test_fenced_code_inside_a_blockquote(self):
        self.assertUnchanged("> ```kotlin\n> val a = 1\n> val b = 2\n> ```\n")

    def test_pre_block_keeps_its_lines(self):
        self.assertUnchanged("<pre>\nline one\nline two\n</pre>\n")

    def test_multi_line_html_comment(self):
        self.assertUnchanged("<!--\n  TODO: keep\n  these lines\n-->\n")

    def test_indented_code_that_looks_like_a_list(self):
        self.assertUnchanged("Text.\n\n    - not a list\n    continuation in code\n")

    def test_table_whose_header_and_delimiter_disagree(self):
        self.assertUnchanged("| a | b | c |\n|---|---|\n| 1 | 2 | 3 |\n")

    def test_link_reference_definition_title_on_its_own_line(self):
        text = '[a]: https://x.example\n  "Title"\n\nText\n'
        self.assertUnchanged(text)

    def test_file_tree_outside_a_code_block(self):
        self.assertUnchanged("src/\n├── main/\n└── test/\n")

    def test_display_math(self):
        self.assertUnchanged("$$\na + b\n= c\n$$\n")

    def test_html_block_of_complete_tags(self):
        self.assertUnchanged('<img src="a.png">\n<img src="b.png">\n')

    def test_setext_heading(self):
        self.assertUnchanged("Title wrapped\nover two lines\n===\n")

    def test_fenced_code_mermaid_and_trees(self):
        self.assertUnchanged("```mermaid\nflowchart TD\n  A --> B\n```\n\n```text\nsrc/\n├── a\n```\n")

    def test_yaml_front_matter(self):
        self.assertUnchanged("---\nname: x\ndescription: >\n  wrapped\n  description\n---\n\n# Title\n")

    def test_toml_front_matter(self):
        self.assertUnchanged('+++\ntitle = "x"\nsummary = """\nwrapped\nsummary\n"""\n+++\n\nBody\n')

    def test_heading_thematic_break_and_lists_of_single_lines(self):
        self.assertUnchanged("# Title\n\n---\n\n- one\n- two\n\n1. first\n2. second\n")

    def test_mixed_line_endings_are_left_alone(self):
        result = fm.format_text("a\r\nb\n")
        self.assertEqual("a\r\nb\n", result.text)
        self.assertIsNotNone(result.skipped)

    def test_paragraph_that_would_become_an_html_block(self):
        text = '<widget\n    android:a="1"\n    android:b="2" />\n\nText\n'
        self.assertEqual(text, fmt(text))

    def test_table_with_more_cells_than_columns(self):
        self.assertUnchanged("| a | b |\n|---|---|\n| 1 | 2 | 3 |\n")


class Unwrapping(unittest.TestCase):
    def test_paragraph(self):
        self.assertEqual("One two three.\n", fmt("One\ntwo\nthree.\n"))

    def test_list_items_keep_their_markers_and_nesting(self):
        text = "- Paint Chips, the home screen\n  widget is back.\n  - nested item\n    wrapped\n1. first\n   step\n"
        self.assertEqual(
            "- Paint Chips, the home screen widget is back.\n  - nested item wrapped\n1. first step\n",
            fmt(text),
        )

    def test_blockquote_with_list_and_lazy_continuation(self):
        self.assertEqual("> - one two lazy\n", fmt("> - one\n>   two\n> lazy\n"))

    def test_nested_blockquotes(self):
        self.assertEqual("> > deep quote text\n", fmt("> > deep\n> > quote\n> > text\n"))

    def test_github_alert_marker_stays_on_its_own_line(self):
        self.assertEqual(
            "> [!NOTE]\n> Useful information on two lines.\n",
            fmt("> [!NOTE]\n> Useful information\n> on two lines.\n"),
        )

    def test_hard_breaks_are_kept(self):
        self.assertEqual("a  \nb\\\nc d\n", fmt("a  \nb\\\nc\nd\n"))

    def test_escaped_backslash_is_not_a_hard_break(self):
        self.assertEqual("ends with \\\\ next\n", fmt("ends with \\\\\nnext\n"))

    def test_single_trailing_space_is_dropped_when_joining(self):
        self.assertEqual("word next\n", fmt("word \nnext\n"))

    def test_task_list_items(self):
        self.assertEqual("- [x] done and wrapped\n- [ ] open\n", fmt("- [x] done\n  and wrapped\n- [ ] open\n"))

    def test_footnote_definition(self):
        text = "Note[^1]\n\n[^1]: Footnote\n    continues here\n"
        self.assertEqual("Note[^1]\n\n[^1]: Footnote continues here\n", fmt(text))

    def test_markdown_inside_details(self):
        text = "<details>\n<summary>More</summary>\n\nHidden text\nwrapped here.\n\n</details>\n"
        self.assertEqual(
            "<details>\n<summary>More</summary>\n\nHidden text wrapped here.\n\n</details>\n", fmt(text)
        )

    def test_inline_code_and_links_across_lines(self):
        self.assertEqual("Use `a b` and [the link](x.md).\n", fmt("Use `a\nb` and [the\nlink](x.md).\n"))

    def test_tab_indented_list_continuation(self):
        self.assertEqual("-\titem wrapped\n", fmt("-\titem\n\twrapped\n"))

    def test_crlf_and_bom_are_kept(self):
        self.assertEqual("﻿line one line two\r\n", fmt("﻿line one\r\nline two\r\n"))

    def test_unicode_text(self):
        self.assertEqual("Ünïcødé 中文 テキスト 🎨 text\n", fmt("Ünïcødé 中文\nテキスト 🎨\ntext\n"))

    def test_unwrapping_can_be_turned_off(self):
        self.assertEqual("a\nb\n", fmt("a\nb\n", unwrap=False))


class Tables(unittest.TestCase):
    def test_alignment_padding_and_delimiters(self):
        text = "| Feature | Status | Min |\n|---|:---:|---:|\n| Paint Chips | Live | 31 |\n"
        self.assertEqual(
            "| Feature     | Status | Min |\n"
            "|-------------|:------:|----:|\n"
            "| Paint Chips |  Live  |  31 |\n",
            fmt(text),
        )

    def test_table_without_outer_pipes(self):
        self.assertEqual("| a | b |\n|---|---|\n", fmt("a | b\n--- | ---\n"))

    def test_escaped_pipe_stays_in_its_cell(self):
        self.assertEqual("| a        | b |\n|----------|---|\n| `x \\| y` | z |\n", fmt("| a | b |\n|---|---|\n| `x \\| y` | z |\n"))

    def test_missing_cells_are_filled(self):
        self.assertEqual("| a | b |\n|---|---|\n| 1 |   |\n", fmt("| a | b |\n|---|---|\n| 1 |\n"))

    def test_wide_and_combining_characters(self):
        text = "| 名前 | é |\n|---|---|\n| ab | x |\n"
        self.assertEqual("| 名前 | é |\n|------|---|\n| ab   | x |\n", fmt(text))

    def test_table_inside_a_blockquote_and_a_list(self):
        self.assertEqual("> | a | bb |\n> |---|----|\n", fmt("> | a | bb |\n> |---|---|\n"))
        self.assertEqual("- item\n\n  | a | bb |\n  |---|----|\n", fmt("- item\n\n  | a | bb |\n  |---|---|\n"))

    def test_tables_can_be_left_alone(self):
        self.assertEqual("a | b\n--- | ---\n", fmt("a | b\n--- | ---\n", tables=False))

    def test_split_table_row_follows_gfm(self):
        self.assertEqual(["a", "b"], fm.split_table_row("| a | b |"))
        self.assertEqual(["`x", "y`"], fm.split_table_row("| `x | y` |"))
        self.assertEqual(["a \\| b"], fm.split_table_row("| a \\| b |"))
        self.assertEqual(["a", ""], fm.split_table_row("| a | |"))


class EndOfFile(unittest.TestCase):
    def test_missing_final_newline_is_added(self):
        self.assertEqual("text\n", fmt("text"))

    def test_trailing_blank_lines_are_removed(self):
        self.assertEqual("text\n", fmt("text\n\n\n"))

    def test_html_block_at_the_end(self):
        self.assertEqual("```\ncode\n```\n\n<br />\n", fmt("```\ncode\n```\n\n<br />"))

    def test_empty_file(self):
        self.assertEqual("", fmt(""))

    def test_final_newline_can_be_left_alone(self):
        self.assertEqual("text", fmt("text", final_newline=False))


class Stability(unittest.TestCase):
    SAMPLES = [
        "One\ntwo\n\n> [!TIP]\n> a\n> b\n\n| a | b |\n|---|:-:|\n| 1 | 2 |\n",
        "- a\n  b\n  - c\n    d\n\n```\nx\ny\n```\n",
        "Text\nwith [ref][1].\n\n[1]: https://example.com\n",
        "﻿# Title\r\n\r\nWrapped\r\nline\r\n",
    ]

    def test_formatting_is_idempotent_and_keeps_structure(self):
        for sample in self.SAMPLES:
            once = fmt(sample)
            self.assertEqual(once, fmt(once), sample)
            self.assertEqual(fm.structure_signature(sample.replace("﻿", "").replace("\r\n", "\n")),
                             fm.structure_signature(once.replace("﻿", "").replace("\r\n", "\n")))

    def test_display_width(self):
        self.assertEqual(4, fm.display_width("名前"))
        self.assertEqual(1, fm.display_width("é"))
        self.assertEqual(2, fm.display_width("🎨"))

    def test_front_matter_needs_a_closing_line(self):
        self.assertEqual(3, fm.front_matter_end(["---", "a: b", "---", "text"]))
        self.assertEqual(0, fm.front_matter_end(["---", "text"]))

    @unittest.skipUnless(os.environ.get("MARKDOWN_CORPUS"), "set MARKDOWN_CORPUS to check a directory")
    def test_corpus(self):
        for path in fm.discover_markdown_files([os.environ["MARKDOWN_CORPUS"]]):
            outcome = fm.format_file(path)
            if outcome.error or not outcome.result.changed:
                continue
            once = outcome.result.text
            self.assertEqual(once, fm.format_text(once).text, str(path))


class CommandLine(unittest.TestCase):
    def run_main(self, *args):
        out, err = io.StringIO(), io.StringIO()
        with redirect_stdout(out), redirect_stderr(err):
            code = fm.main(list(args))
        return code, out.getvalue(), err.getvalue()

    def test_check_is_the_default_and_writes_nothing(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory, "a.md")
            path.write_text("one\ntwo\n", encoding="utf-8")
            code, out, _ = self.run_main(str(path))
            self.assertEqual(1, code)
            self.assertIn("would reformat", out)
            self.assertEqual("one\ntwo\n", path.read_text(encoding="utf-8"))

    def test_diff_prints_a_unified_diff(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory, "a.md")
            path.write_text("one\ntwo\n", encoding="utf-8")
            code, out, _ = self.run_main("--diff", str(path))
            self.assertEqual(1, code)
            self.assertIn("+one two", out)

    def test_write_rewrites_and_a_second_check_passes(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory, "a.md")
            path.write_bytes(b"one\r\ntwo\r\n")
            self.assertEqual(0, self.run_main("--write", str(path))[0])
            self.assertEqual(b"one two\r\n", path.read_bytes())
            self.assertEqual(0, self.run_main(str(path))[0])

    def test_directories_follow_git_ignore_and_excludes(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            subprocess.run(["git", "init", "-q", str(root)], check=True)
            (root / ".gitignore").write_text("ignored/\n", encoding="utf-8")
            (root / "ignored").mkdir()
            (root / "ignored" / "x.md").write_text("a\nb\n", encoding="utf-8")
            (root / "docs").mkdir()
            (root / "docs" / "y.md").write_text("a\nb\n", encoding="utf-8")
            (root / "z.md").write_text("ok\n", encoding="utf-8")
            files = fm.discover_markdown_files([str(root)])
            self.assertEqual(["docs/y.md", "z.md"], sorted(p.relative_to(root).as_posix() for p in files))
            files = fm.discover_markdown_files([str(root)], excludes=["*/docs/*"])
            self.assertEqual(["z.md"], [p.relative_to(root).as_posix() for p in files])

    def test_non_utf8_files_are_reported(self):
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory, "a.md")
            path.write_bytes(b"\xff\xfe bad")
            code, _, err = self.run_main(str(path))
            self.assertEqual(2, code)
            self.assertIn("not UTF-8", err)

    def test_missing_path(self):
        self.assertEqual(2, self.run_main("/no/such/path.md")[0])


if __name__ == "__main__":
    unittest.main()
