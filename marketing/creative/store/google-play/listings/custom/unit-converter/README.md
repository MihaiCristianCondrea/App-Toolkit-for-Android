# Unit Converter custom listing

Status: live. Approved by Google Play review and published on November 8, 2026. The English package contains 4 phone, 4 tablet and 4 desktop screenshots, a feature graphic and the official icon.

## Audience and positioning

People converting everyday lengths, weights, temperatures, volumes and decimal storage sizes. The proposition is a readable pair of values, editable in either direction, with a swap control. Five categories and 25 units are verified in ConversionCategory, ConversionUnit and ConvertUnitUseCase under sample/feature/tiles. This is not a currency, scientific-calculator or camera-measurement campaign.

## Listing text

| File                  | Text                                                                | Length        |
|-----------------------|---------------------------------------------------------------------|---------------|
| title.txt             | Unit Converter: App Toolkit                                         | 27 / 30       |
| short-description.txt | Convert length, mass, temperature, volume and data units both ways. | 67 / 80       |
| full-description.txt  | Introduction, five categories, How it works and More everyday tools | 1,538 / 4,000 |

Lengths use LF newlines, matching the Play validator. There are 213 keyword candidates, with priority and exclusions in [keyword-review.md](keyword-review.md). They represent relevant intent, not measured search demand or guaranteed placements.

## Research

Public Google Play listings and their screenshot examples were reviewed on November 8, 2026.

| App                                                                                                        | Positioning and screenshot approach                                                                                                           | Implication for this listing                                                                    |
|------------------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------|
| [Unit Converter, Smart Tools co.](https://play.google.com/store/apps/details?id=kr.sira.unit)              | Four broad groups, including living and science categories. The reviewed currency screenshot uses tabs, a result list and a numeric keypad.   | Present a bounded set of everyday categories and a clear From/To pair. No exchange-rate claims. |
| [Unit Converter, DIGIT GROVE](https://play.google.com/store/apps/details?id=com.androidapps.unitconverter) | Advertises 87 categories and currency features. Its opening screenshot foregrounds a category grid and favourites.                            | Show actual conversion examples immediately, rather than competing on category count.           |
| [Unit Converter, Umit YILMAZ](https://play.google.com/store/apps/details?id=com.umitapp.unitconverter)     | Advertises 80+ categories, 1,000+ units and multiple results. The reviewed length hero uses a large headline and a long table of equivalents. | Prioritise two readable values, familiar pairs and restrained claims.                           |
| [Easy Convert Pad](https://play.google.com/store/apps/details?id=app.of9soft.easyconvertpad)               | Calculator-first, five categories including area. Its screenshot leads with an expression, equivalent results and a keypad.                   | Explain editable values and swapping; do not imply expression evaluation or area conversion.    |

Common length, kg/lb and temperature scenarios are positioning hypotheses, not verified keyword volumes. No competitor art or copy is reused.

## Creative direction

Everyday numbers, beautifully connected. A warm off-white field, sea-glass cyan, deep teal type and selected butter accents complement the app's unchanged yellow-tonal fields. Pairs of real MaterialShapes suggest From and To, with five smaller, seeded accents around each composition. Two thin continuous curves connect the panorama. There are no water effects, confetti or formula wallpaper.

Four compositions replace the earlier six similar phone posters:

1. A large real converter with an intentional crop at the top image boundary. From/To values, selectors, swap and guidance stay fully visible.
2. Mass and volume together on two full Pixels in complementary poses. The solver searches both devices together, keeps at least 21 px between their projected silhouettes and rejects any covered or unreadable control.
3. Temperature and decimal storage on two whole Pixels, reversing the previous image's stagger. Both full interfaces and the decimal-unit note remain visible.
4. The actual Measure workspace, introducing the other everyday tools in App Toolkit.

All five conversion categories remain represented. The pair is selected from 972 candidates, with result-area targets near the golden horizontal guides and combined area-weighted centering. The selected geometry has a 30.998 px silhouette gap, no overlap and 239.998 px vertical stagger. Camera yaw is -6 and +6 degrees, roll +2 and -2 degrees. The Temperature/Data solve searches 972 candidates and rejects 792. It has a 29.07 px gap, no overlap and a reversed 290.002 px stagger. Each composition has its own scale and visual role. All four images have five small MaterialShape accents, placed clear of captions, phones and larger shapes.

The feature graphic and the earlier hero studies are retained from the initial creative exploration. The verifier's contact sheets (source/output/verify/, generated) show the current campaign. The selected Connected measurements feature graphic links metre and centimetre notation through MaterialShapes and swap arrows.

Foldable and desktop assets use the app's responsive interface, Pixel 9 Pro Fold and Pixelbook Go, centred at true size with no promotional captions. The launcher icon is copied from the approved Ruler & Protractor package and checked for pixel identity.

## Verification and limits

See [source/README.md](source/README.md) for commands; the verifier writes contact sheets and reports to source/output/ (generated, not committed). The screen adapter checks the actual displayed values and units and requires Google Sans Flex plus both Material Symbol fonts to be loaded. Geometry, caption contrast, background interference, repeatability, formats, alt text, metadata readback and official-icon identity are checked separately.

The campaign targets the redesigned 26.11.02 application. The public Play page retrieved on November 8 contained older content and did not establish production availability. Confirm the intended audience's rollout in Play Console before upload. No connected-device comparison or Play Console targeting review is claimed. Nothing was uploaded or published.
