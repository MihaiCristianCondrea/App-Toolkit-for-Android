# Markdown validation rules

The findings `validate_markdown.py` reports. Each has a rule name, shown in brackets in the output and as `rule` in `--json`.

## Severity

An error fails the run. A warning is reported and fails only with `--strict`. Structure and link problems in official and third-party skills (paths containing `official/` or `third-party/`) are warnings, because those files are kept as their publishers wrote them. Formatting is an error everywhere.

## Rules

| Rule                         | Severity                                 | Finds                                                                                                                                                            |
|------------------------------|------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `format/unwrap-paragraph`    | error                                    | A paragraph, list item or blockquote paragraph written on more than one line                                                                                     |
| `format/align-table`         | error                                    | A table whose pipes, padding or delimiter dashes are not aligned                                                                                                 |
| `format/final-newline`       | error                                    | A file that does not end with exactly one newline                                                                                                                |
| `format/skipped`             | warning                                  | A file the formatter leaves alone: mixed line endings, or formatting that would change the parsed document                                                       |
| `encoding`                   | error                                    | A file that is not UTF-8, or cannot be read                                                                                                                      |
| `structure/unclosed-fence`   | error; warning for official, third-party | A fenced code block without a closing fence before the end of the file or its container                                                                          |
| `structure/unclosed-comment` | error; warning for official, third-party | An HTML comment without `-->`                                                                                                                                    |
| `structure/table-shape`      | error; warning for official, third-party | A table header and delimiter row with different numbers of cells, so GitHub renders no table                                                                     |
| `structure/table-shape`      | warning                                  | A table row with more cells than the header; GitHub drops the extra cells                                                                                        |
| `structure/heading-skip`     | warning                                  | A heading more than one level deeper than the heading before it                                                                                                  |
| `links/missing-file`         | error; warning for official, third-party | A relative link or image whose target does not exist                                                                                                             |
| `links/missing-anchor`       | error; warning for official, third-party | A `#fragment` link to a heading or `id`/`name` anchor that does not exist in the target Markdown file                                                            |
| `skill/frontmatter`          | error                                    | A `SKILL.md` without front matter, or with front matter that is not a YAML mapping                                                                               |
| `skill/name`                 | error; warning for official, third-party | A `name` that is not lower-case letters, digits and hyphens, is longer than 64 characters, or differs from its directory                                         |
| `skill/description`          | error; warning for official, third-party | A `description` longer than 1024 characters                                                                                                                      |
| `skill/metadata`             | error, first-party only                  | Missing `metadata`, an author other than Mihai-Cristian Condrea, a `last-updated` that is not a quoted past `YYYY-MM-DD` date, or empty or duplicated `keywords` |

## Anchors

Heading anchors follow GitHub: the heading's text, lower-cased, with everything except letters, digits, marks, spaces, hyphens and underscores removed, and spaces turned into hyphens. A repeated heading gets `-1`, `-2` and so on. `id` and `name` attributes in HTML count as anchors too. A link to `/path` resolves from the repository root, as on GitHub. URLs, links in code, and targets that are placeholders (containing `<`, `>`, `{`, `}`, `$`, `*` or `...`) are not checked.

## What skills_manifest.py checks instead

A repository that carries `skills_manifest.py` in its root `scripts` directory, such as `android-skills`, uses it for skill discovery, `skills.json` registration, the historical baseline, whether `name` and `description` exist at all, and references inside skill bundles: `$SKILL_ROOT/...` paths, backticked `references/`, `scripts/` and `templates/` paths, `.agents/skills/...` mentions, and file links in `.agents/skills/`. The validator does not repeat those. It checks file links everywhere else, including `marketing/.agents/skills/`, and heading anchors and front matter quality everywhere.

## Limits

- Anchors are computed from the heading text the parser sees. Headings built from HTML, emoji shortcodes or Liquid tags can produce anchors GitHub computes differently.
- Links are checked only for Markdown files and images that exist locally; links to directories are accepted when the directory exists.
- `last-updated` is checked for format and against today's date, not against Git history.
