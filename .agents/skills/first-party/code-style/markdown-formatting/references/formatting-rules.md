# Markdown formatting rules

How `format_markdown.py` decides what to rewrite, and why. The script is the source of truth; this page explains it.

## Approach

The formatter does not guess structure from line shapes. It parses the file with markdown-it-py, a CommonMark parser, configured like GitHub: raw HTML on, tables, strikethrough and footnotes enabled. The parser reports the source lines of each paragraph and table. Only those lines are rewritten; every other line is copied unchanged.

After rewriting, the formatter parses the new text and compares the two documents: the block structure and attributes, verbatim content of code and HTML exactly, and inline content with runs of whitespace collapsed, since a soft line break and a space render the same. If any rewrite changes the document, that rewrite is dropped, the others are kept, and the combination is checked again. A second formatting pass must change nothing, or the file is left as written.

## Paragraphs

A paragraph's lines are joined with single spaces. The parser gives the paragraph's text without container prefixes, so each source line is split into its prefix (`> `, `- `, `1. `, indentation, `[^1]: `) and its content. The first line keeps its prefix; continuation lines contribute only their content. If a line's content cannot be found at the end of its source line, the paragraph is left alone.

A line ending in two or more spaces, or an odd number of backslashes, is a hard break and keeps its line ending. An even run of backslashes is an escaped backslash and joins. In a blockquote, a first line that is a GitHub alert marker (`[!NOTE]`, `[!TIP]`, `[!IMPORTANT]`, `[!WARNING]`, `[!CAUTION]`) keeps its line ending, since GitHub only recognizes the marker alone on its line.

Paragraphs are left alone when a line starts or ends with `$$` (display math), starts with box-drawing characters (a file tree written outside a code block), or looks like a table row the parser rejected: a delimiter row such as `|---|---|`, or two or more lines starting with a pipe. Those paragraphs render as one run of text on GitHub, but joining them would bury what the author wrote; `markdown-validation` reports the broken table.

## Tables

A table the parser recognized is rewritten with a pipe at both ends, one space of padding inside each cell, cells padded to the widest cell of their column, and delimiter cells filled with dashes across the column, keeping the alignment colons. Right-aligned cells are padded on the left and centred cells on both sides.

Cells are split the way GitHub splits them: every unescaped pipe separates cells, also inside a code span, and `\|` stays in its cell. Widths count wide and fullwidth characters as two columns and combining marks and zero-width characters as none.

A table is left alone when its rows do not share one container prefix, when its header and delimiter row have a different number of cells than the parser found, or when a body row has more cells than the header. GitHub drops those extra cells, so aligning them would misrepresent the table. Rows with fewer cells get empty ones, which render the same.

## End of file

Trailing blank lines are removed and the file ends with one newline. An HTML block or indented code block at the end of the file is compared without its trailing newline, since a newline is not part of it.

## Files

UTF-8 files are read with their byte order mark and line endings kept: a CRLF file stays CRLF. A file mixing CRLF and LF, or using old Mac CR endings, is reported and left alone, as is a file that is not UTF-8. YAML front matter (`---` to `---` or `...`) and TOML front matter (`+++` to `+++`) at the top of a file are never parsed as Markdown.

## The HTML unwrapper it replaces

The formatter started from the browser tool that unwrapped Markdown line by line with regular expressions. Fed the same inputs, that tool corrupted these cases, each now a regression test:

| Input                                             | HTML unwrapper                                                    | `format_markdown.py`                                     |
|---------------------------------------------------|-------------------------------------------------------------------|----------------------------------------------------------|
| Fenced code inside a blockquote                   | Joined the code into one line                                     | Code block, untouched                                    |
| `> [!NOTE]` followed by text                      | Joined the marker into the text, breaking the alert               | Marker kept on its line                                  |
| `<pre>` block                                     | Joined its lines                                                  | HTML block, untouched                                    |
| Multi-line HTML comment                           | Joined its lines                                                  | HTML block, untouched                                    |
| Indented code containing `- item`                 | Took it for a list and joined the code                            | Code block, untouched                                    |
| Header and delimiter with different column counts | Added cells, turning a non-table into a table                     | Left as written, reported by the validator               |
| Pipe inside a code span in a table                | Kept it in one cell, unlike GitHub                                | Splits like GitHub; `\|` keeps a pipe in its cell        |
| Link reference definition with a title line       | Joined the title with the next paragraph, changing the definition | Definition untouched                                     |
| CRLF file                                         | Converted to LF                                                   | Keeps CRLF                                               |
| File tree outside a code block                    | Joined the tree into one line                                     | Left as written                                          |
| `$$` display math                                 | Joined into one line                                              | Left as written                                          |
| Lines of complete HTML tags                       | Joined them                                                       | HTML block, untouched                                    |
| Tag split across lines at a paragraph start       | (joined)                                                          | Joining would make an HTML block; that paragraph is kept |

It also matched list markers at any indentation, did not know CommonMark's rules for which blocks can interrupt a paragraph, counted combining marks as a column, and had no check that its output meant the same as its input.

## Limits

- The parser is CommonMark with GitHub's tables, strikethrough and footnotes. GitHub features it does not parse, such as math, are protected by the rules above rather than understood. Other renderers' extensions, such as definition lists, admonition blocks or Liquid tags, are treated as ordinary paragraphs, and the structure check is the guard.
- The structure check compares documents as this parser sees them. A renderer that differs from CommonMark, for example one treating a soft line break as a hard break, could render a joined paragraph differently.
- GitHub's heading anchors and autolinks are not changed, so they are not checked here; `markdown-validation` checks anchors.
- Table widths follow Unicode East Asian Width. Some emoji sequences and terminals disagree on width, so such a table can look misaligned in an editor while still being valid.
