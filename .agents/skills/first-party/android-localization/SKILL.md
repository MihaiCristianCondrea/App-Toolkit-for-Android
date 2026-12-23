---
name: android-localization
description: >
  Translate and maintain Android XML string resources safely across supported
  locales. Use for strings.xml, plurals.xml, errors.xml, and other localized
  resource files.
metadata:
  author: Mihai-Cristian Condrea
  last-updated: '2026-12-23'
  keywords:
  - android
  - localization
  - translation
  - strings.xml
  - plurals.xml
  - arrays.xml
  - errors.xml
  - resources
  - i18n
  - l10n
---

# Android Localization

Translate Android XML resources while preserving the existing resource structure.

## Before changing translations

Inspect the target module first:

- Determine supported locales from the existing `res/values-*` directories and Gradle/resource configuration.
- Do not invent locales or create new locale directories unless explicitly requested.
- Check which resource file owns each entry.

Common files include:

```text
strings.xml   general strings
plurals.xml   plurals
errors.xml    errors
arrays.xml    arrays, in values/ only
```

Keep translations in the corresponding file. Do not move entries between resource files.

## Rules

Preserve exactly:

* resource names and attributes
* the order of the entries
* placeholders such as `%1$s`, `%2$d`
* plural quantities
* HTML/XML markup
* `\n`, escaped quotes, apostrophes, and other escapes
* intentional whitespace

Remove a string resource that duplicates one already defined under the same name in the same file.

Escape Android XML correctly:

```text
&  -> &amp;
<  -> &lt;
>  -> &gt;
'  -> \'
```

Do not translate:

* app and brand names
* file paths
* placeholders
* code/API names
* technical abbreviations such as API, URL, QR, Wi-Fi (mark them `translatable="false"` in `strings.xml`, or place them in `untranslatable_strings.xml` when the project uses one)

Folders keep their real names in every language. A file manager may show `Download` as “Descărcări”, but the folder on the device is still `Download`. Keep a path in a constant and pass it to the text as an argument (`%1$s`), so no translation can change it. A label that names a category, such as “Downloads”, is translated.

Translations must be natural and context-aware, not literal.

Use appropriate UX tone for the target language.

Every supported locale needs every translatable string: lint's `MissingTranslation` check is an error, so a skipped locale fails the build. When a string's meaning is uncertain, ask before translating it rather than leaving the locale out.

## Existing translations

When touching localized resources:

* Fix clearly incorrect or outdated translations encountered in the affected entries.
* Preserve good existing translations.
* Do not rewrite unrelated strings.
* Do not reorder or reformat the file unnecessarily.
* Keep translations length similar to original strings written in English if possible.

## Arrays

Keep `arrays.xml` in `values/` only, and never translate it. Each item points to a string, and the string is what gets translated:

```xml
<string-array name="file_types">
    <item>@string/images</item>
    <item>@string/videos</item>
</string-array>
```

Code may rely on the order of the items, so do not change it.

## Plurals

Preserve every existing `<item quantity="...">`.

Translate only the text and keep placeholders intact.

Do not assume plural categories are identical between languages. Each language defines the quantities it uses, and lint's `MissingQuantity` and `UnusedQuantity` checks report the difference:

```text
one, other                          English, German, Swedish, Hindi, Turkish
one, many, other                    Spanish, French, Italian, Portuguese
one, few, other                     Romanian
one, few, many, other               Polish, Russian, Ukrainian
zero, one, two, few, many, other    Arabic
other                               Chinese, Japanese, Korean, Thai, Vietnamese, Indonesian
```

Always write `many` for Spanish, French, Italian and Portuguese, in every module. Android uses it for round millions, with a preposition when a noun follows the number: `%1$d de archivos`, `%1$d de fichiers`, `%1$d di file`, `%1$d de arquivos`. When a verb or an adjective follows, `many` is the same as `other`.

Lint asks for `many` once the target SDK is 31 or later. A library has no target SDK in Android Studio, so the editor would call `many` not relevant there. Turn `UnusedQuantity` off for the editor only, in the library convention plugin; Gradle still checks it.

Keep one `plurals.xml` in each locale. Do not replace them with a single file in `values/` whose items point to strings, as `arrays.xml` does. Android resolves such references, but lint does not accept the result: every locale must then define all six forms (`MissingTranslation` is an error), and each form is reported as a string that should be a plural (`PluralsCandidate`). Smart Cleaner would have needed about 10,900 texts instead of 5,400.

## Output

When asked only for translations, return valid Android XML ready to place in the corresponding:

```text
values-<locale>/strings.xml
values-<locale>/plurals.xml
values-<locale>/errors.xml
```

Do not add explanations, signatures, metadata comments, or placeholder translations unless explicitly requested.
