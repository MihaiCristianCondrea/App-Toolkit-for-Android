---
name: markdown-validation
description: >
  Validates every Markdown file in a project without changing it: formatting compliance with the markdown-formatting skill, structure such as unclosed code blocks and broken tables, local links and heading anchors, and SKILL.md front matter including first-party metadata. Use before committing documentation or skills, after importing skill updates, and in CI.
metadata:
  author: Mihai-Cristian Condrea
  last-updated: '2026-12-08'
  keywords:
  - markdown
  - validation
  - lint
  - links
  - anchors
  - skill metadata
  - frontmatter
  - ci
---

# Markdown validation

`scripts/validate_markdown.py` reports what is wrong with a project's Markdown and never writes. It covers every Markdown file: READMEs, changelogs, agent instructions, documentation, marketing files, templates and all skills.

```bash
pip install -r scripts/requirements.txt
python3 scripts/validate_markdown.py .                 # whole repository
python3 scripts/validate_markdown.py --only links docs/
python3 scripts/validate_markdown.py --strict --json .agents/skills
```

Paths may be files, directories or a repository root; ignored files in a Git work tree are skipped. Exit status is 1 when an error is found, and with `--strict` also for a warning. `--only` selects checks (`format`, `structure`, `links`, `skill`) and `--exclude GLOB` skips paths.

## Checks

- **Formatting**: every change [`markdown-formatting`](../markdown-formatting/SKILL.md) would make is an error. The validator imports that skill's formatter instead of repeating its rules, so fix these with `format_markdown.py --write`.
- **Structure**: code blocks that are never closed, HTML comments that are never closed, tables whose header and delimiter rows disagree, table rows wider than their header, and headings that skip a level.
- **Links**: relative links and images that point at missing files, and `#fragment` links to headings or anchors that do not exist, using GitHub's anchor rules. Links in code are ignored.
- **Skill front matter**: every `SKILL.md` needs valid YAML; a `name` of lower-case letters, digits and hyphens that matches its directory; and a `description` of at most 1024 characters. First-party skills also need `metadata.author`, a quoted `metadata.last-updated` date that is not in the future, and a non-empty `metadata.keywords` list without duplicates.

Problems in official and third-party skills are warnings: those files are kept as their publishers wrote them. Formatting them is still required, since only their line layout changes.

The rule catalogue, severities, and how this validator divides the work with a repository's `skills_manifest.py` are in [references/validation-rules.md](references/validation-rules.md).

## When it fails

Fix formatting with the formatter, not by hand. For structure and link errors, correct the source. For first-party metadata, keep the author, and recover `last-updated` from the file's Git history rather than inventing a date: use the date of the last commit that changed the skill's guidance. Never change the authorship or metadata of an official or third-party skill to satisfy a warning.
