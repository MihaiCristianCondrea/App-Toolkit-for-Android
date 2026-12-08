---
name: markdown-formatting
description: >
  Formats every Markdown file in a project mechanically: unwraps hard-wrapped paragraphs, list items and blockquotes onto one line each, aligns GitHub tables, and ends files with one newline, without changing the parsed document. Use after writing or editing Markdown, after importing official or third-party skills, and before committing documentation, READMEs, changelogs, agent instructions, templates or skills.
metadata:
  author: Mihai-Cristian Condrea
  last-updated: '2026-12-08'
  keywords:
  - markdown
  - formatting
  - line wrapping
  - unwrap
  - tables
  - commonmark
  - gfm
  - documentation
  - skills
---

# Markdown formatting

Markdown in these projects is not hard-wrapped. A paragraph, list item or blockquote paragraph is one source line, however long, and editors wrap it on screen. Tables are aligned so their columns read in the source. This applies to every Markdown file in the repository: READMEs, changelogs, `AGENTS.md`, documentation, marketing files, templates, and first-party, official and third-party skills.

This skill owns that mechanical layout. What the text says, and how, is [`writing-style`](../../writing-style/SKILL.md). Whether a file complies, and whether its structure, links and skill metadata are correct, is [`markdown-validation`](../markdown-validation/SKILL.md).

## Format files

`scripts/format_markdown.py` parses each file as CommonMark with GitHub tables and footnotes, rewrites only the paragraphs and tables the parser found, and checks the result: if the parsed document would change, that rewrite is dropped and the rest of the file is still formatted.

```bash
pip install -r scripts/requirements.txt
python3 scripts/format_markdown.py --check .        # report files that would change (default)
python3 scripts/format_markdown.py --diff docs/     # show the changes
python3 scripts/format_markdown.py --write README.md .agents/skills
```

Paths may be files, directories or a repository root. Inside a Git work tree, ignored files are skipped. `--check` and `--diff` never write and exit with 1 when a file would change. `--write` rewrites files in place. `--exclude GLOB` skips paths, and `--no-unwrap`, `--no-tables` and `--no-final-newline` turn rules off.

Run the formatter on the files you changed before committing. After importing an official or third-party skill update, run it on the imported directory and review the diff: the guidance, authorship, metadata, attribution and code examples must read exactly as published, only their line layout changes.

## What changes

- Lines of one paragraph are joined with single spaces, inside list items, nested lists, blockquotes and footnotes, keeping each line's container prefix. Lazy continuation lines join the paragraph they belong to.
- A hard line break, two trailing spaces or a trailing backslash, stays a line break.
- A GitHub alert marker such as `> [!NOTE]` stays alone on its line.
- Table pipes are aligned, cells padded to the widest cell (wide characters count twice, combining marks not at all), and delimiter rows filled with dashes, keeping column alignment colons. Missing trailing cells are added empty.
- A file ends with exactly one newline.

## What never changes

Code blocks, fenced or indented, including Mermaid and file trees; HTML blocks and comments; YAML and TOML front matter; headings; link reference definitions; thematic breaks; display math; paragraphs that are file trees or rows of a table the parser rejected; tables with a row wider than the header; line endings and a byte order mark. Files with mixed line endings or not in UTF-8 are reported and left alone.

The rules, the reasons behind them, and the cases the earlier HTML unwrapper got wrong are in [references/formatting-rules.md](references/formatting-rules.md).

## Writing new Markdown

Write each paragraph and list item as one line from the start, and let the formatter align tables. Do not wrap prose to a column width, and do not reflow code blocks, trees or diagrams.
