# UI Unslop Audit Catalog

Use this catalog as a set of decision probes, not as a style recipe. A named pattern is not automatically wrong. It becomes slop when its treatment lacks a product, content, interaction, or brand reason, or when one treatment is repeated across content with different roles.

Audit the full rendered surface and the source. Check every row that applies.

## Structure and representation

| Probe                         | Keep only when                                                                      | Replace with                                                                                                                 |
|-------------------------------|-------------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|
| Template hero                 | Its alignment, actions, and visual directly serve the page's one job                | A composition led by the most useful content: product UI, result, evidence, image, or concise proposition                    |
| Repeated section opening      | The repeated form communicates a stable document hierarchy                          | Open directly with the content, or use a heading, rule, summary, or visual according to that section's role                  |
| Uniform card grid             | Each item is a self-contained unit, and enclosure improves browsing or clickability | A list for scanning, aligned rows or a table for comparison, prose for explanation, or an unboxed grid for homogeneous items |
| Nested frames                 | Each boundary marks distinct ownership, interaction, or scroll behavior             | Proximity, spacing, headings, or one meaningful container                                                                    |
| Decorative sequence           | Numbers express order, rank, progress, or a stable reference                        | Unnumbered headings or the real grouping dimension                                                                           |
| Generic stat strip            | Each figure is verified, decision-relevant evidence with a clear denominator        | One lead fact, an aligned table, an annotated chart, or no statistic                                                         |
| Borrowed interface convention | The control performs a real available action and belongs in that location           | The product's actual navigation, support, comparison, or disclosure pattern                                                  |

Look for the whole-page fingerprint, not only individual components. Common fingerprints include centered hero plus two calls to action plus equal feature cards, and label plus heading plus subtitle repeated above every section. Changing colors or borders does not change the fingerprint.

## Typography and copy

| Probe                                    | Keep only when                                                                               | Replace with                                                                    |
|------------------------------------------|----------------------------------------------------------------------------------------------|---------------------------------------------------------------------------------|
| Eyebrow, kicker, or pill above a heading | It supplies needed status, category, provenance, or wayfinding that the heading cannot carry | Fold the words into the heading or body, or present them once as plain metadata |
| Display treatment                        | The typeface, size, case, tracking, and emphasis match the content and established voice     | A smaller set of type roles with a clear scale and readable measure             |
| Gradient or multicolor text              | The treatment is an established brand asset and remains legible                              | Solid text with hierarchy from size, weight, placement, or one owned accent     |
| Generic marketing copy                   | The words name a concrete action, capability, constraint, or verified fact                   | Specific product language, or less copy                                         |
| Repeated microcopy                       | Each string adds new guidance at the moment it is needed                                     | One clear label, description, or action                                         |

Generic copy includes unsupported superlatives and interchangeable claims such as "elevate," "seamless," "unleash," "revolutionary," "next-generation," "the future of X," and "X redefined." Treat the list as examples. The test is whether the sentence could move unchanged to another product.

## Color, surfaces, and effects

| Probe                                   | Keep only when                                                                                         | Replace with                                                                   |
|-----------------------------------------|--------------------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------|
| Gradient, glow, blur, glass, or texture | It expresses an owned brand material, a real depth relationship, data, state, or interaction           | A solid surface, whitespace, contrast, or a restrained product-owned treatment |
| Repeated tint                           | Color distinguishes a stable semantic role or hierarchy level                                          | A neutral base, one owned accent, and semantic state colors                    |
| Border plus shadow plus radius          | Each signal contributes necessary grouping, elevation, or clickability                                 | The single weakest sufficient grouping or interaction signal                   |
| Uniform rounded containers              | The enclosed items share the same role and need a boundary                                             | Spacing and alignment, with shape reserved for controls or meaningful groups   |
| Decorative background object            | It carries subject matter, brand identity, data, or useful atmosphere that survives the restraint test | Content, deliberate whitespace, or nothing                                     |

Current second-order defaults need the same scrutiny as older AI tells: warm cream plus high-contrast serif plus terracotta, near-black plus an acid accent, and broadsheet hairlines plus dense editorial columns. Use them only when the subject or existing brand supports them.

## Assets and evidence

| Probe                                                          | Keep only when                                                                   | Replace with                                                           |
|----------------------------------------------------------------|----------------------------------------------------------------------------------|------------------------------------------------------------------------|
| Icon in a colored rounded box                                  | The icon and box encode a real category, state, or control                       | A consistent unboxed icon, a label, or nothing                         |
| Emoji used as product art                                      | Emoji belongs to user content or the product's established voice                 | A coherent asset, domain-specific visual, text, or nothing             |
| Fake browser, phone, terminal, or IDE chrome                   | The surrounding environment is necessary to understand the real captured content | An accurate screenshot or the useful content without redrawn chrome    |
| Empty gradient, particles, abstract SVG, or stock illustration | The asset communicates the subject or brand rather than filling space            | Real product UI, a useful diagram, relevant media, or whitespace       |
| Chart decoration                                               | Each mark helps read the data or its uncertainty                                 | Direct labels, aligned scales, necessary guides, and less non-data ink |
| Claim, metric, testimonial, or logo                            | It is truthful, sourced, and relevant                                            | Verified evidence, an explicit placeholder, or removal                 |

## Motion and interaction

| Probe                                            | Keep only when                                                                    | Replace with                                       |
|--------------------------------------------------|-----------------------------------------------------------------------------------|----------------------------------------------------|
| Entrance or scroll animation                     | It explains order, change, or spatial relationship                                | Immediate stable content                           |
| Hover movement, scale, glow, or shadow           | It provides needed feedback without moving surrounding layout                     | A quiet color, underline, border, or cursor change |
| Ambient loop, pulse, marquee, or particle motion | It represents live activity or an owned focal moment                              | A static treatment                                 |
| Floating or persistent control                   | The action works, stays important across the workflow, and does not cover content | An in-flow action at the point of need             |

Keep interaction states complete even when decoration is removed. Controls still need clear default, hover where relevant, focus-visible, active, disabled, loading, error, and success behavior according to their actual contract. Honor reduced-motion preferences.

## Residual test

For every treatment that remains, finish this sentence with concrete evidence:

> This is here because the product, content, interaction, or brand requires ___.

If the blank can only be filled with "it looks polished," "it adds interest," "it feels premium," or a style name, remove or redesign the treatment. If the same answer could justify the same decorative or brand treatment on an unrelated product, it is still generic. Standard controls and signifiers remain valid when they consistently encode their conventional meaning.
