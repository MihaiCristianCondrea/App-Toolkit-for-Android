# Code review

Trace the normal entry point through graph and DI, screen, event, ViewModel, repository and tests.
Compare a peer with the same operation type, such as Changelog for a one-shot load and Theme or
Developer Options for preference observation. Differences should have a reason grounded in the
feature's behavior.

- Apply the [declaration review checklist](../../layered-tree-review/references/android-tree-rules.md#review)
  to every reviewed Kotlin file. Point out redundant wrappers and existing core APIs the feature
  can reuse. Check the [screen contracts](screen-contracts.md) against peer destinations.
- Check concrete ViewModel visibility, exposed types, declaration order and operation names.
  Verify the exhaustive type-based branches in [ViewModel conventions](viewmodel-conventions.md)
  and that private methods carry out substantial work. Look for dropped
  interactions, cancelled saves, overlapping observers, and flows that stop on failure with no
  way to resume.
- Check first load, empty content, usable state after a failure, retry, and the distinction
  between write success and a tap. Check that diagnostics use stable names and bounded context.
- Check eligible Kotlin call sites against the named-argument rules in `traceable-code`.
- Scan first-party code and configuration for `TODO` and `FIXME` comments. Check whether each
  comment still applies and report any open work with its file location.
  From the project root, run `python3 .agents/skills/first-party/layered-tree-review/scripts/review_markers.py .`
  for Kotlin comments, then review the matching lines in context.
- Apply `writing-style` to new and inherited documentation. Review public KDoc coverage and
  meaningful internal operations, then check the owning README and Mermaid diagram against the
  implementation. Resolve stale identifiers and links. Use the project's Dokka checks where
  configured.
- For a public declaration move, compare the released and proposed package and JVM owner.
  Check host bindings, migration imports, KDoc links, package-based boundary rules and
  profile descriptors that name the old declaration.
- Check feature string ownership. Load the relevant specialist guidance when needed.

Report concrete findings with code locations, user or consumer impact, and the smallest correction.
Separate defects from optional cleanup. State which behavior was verified and what needs a check.
