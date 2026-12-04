# Cat Editor

Compose cat editor for the Neko Easter eggs: a cat is fully determined by its
`seed`, so the same seed must render the same cat here and in the Neko
galleries (`eggs/Nougat`, `eggs/R`, `eggs/S`, `eggs/Tiramisu`).

## Neko cat surfaces in this repository

Seed-generated cats (the parity contract below applies to all of them):

| Surface | Module | Notes |
|---|---|---|
| Neko gallery, QS tile, notifications | `eggs/Nougat` | Android 7.0-7.1, original AOSP implementation, `n_` resources |
| Cat Controls device controls, gallery, notifications, shortcuts | `eggs/R` | Android 11, `r_` resources |
| Cat Controls device controls, gallery, notifications, shortcuts | `eggs/S` | Android 12-12L, `s_` resources |
| Cat Controls device controls, gallery, notifications, shortcuts | `eggs/Tiramisu` | Android 13, `t_` resources |
| Cat editor | `feature/cat-editor` | Compose renderer, editable color list |
| Cat gallery | `feature/cat-editor` | Unified search/filter gallery combining editor favorites (`remember_cats`, supports delete) and all four read-only `*_mPrefs` files, reusing `CatPainter` |
| `generateRandomCat` App Function | `app` | Produces a seed and opens the Cat Editor; renders nothing itself |

Other Neko-themed surfaces that do **not** generate a cat from a seed and are
outside this contract:

- `feature/neko-controls-widget` — home-screen widget that shows the static
  `neko_ic_cat` vector; it does not render seeded cats.
- `core/basic` — `CatRandom` (seed generation for the eggs) and
  `ShareCatUtils` (saving/sharing an already rendered cat bitmap).
- `core/icons` `Icons.Rounded.Cat` — the Material icon used by the settings
  entry; it is not a Neko cat.

## Where the appearance comes from

- `model/CatPartColors.kt` — `colors(seed): Array<Color>` fills a 27-slot color
  array from a seeded `java.util.Random`, using the same probability tables as
  the AOSP `Cat` constructor (`eggs/*/src/main/java/com/android_*/egg/neko/Cat.java`).
- `model/CatParts.kt` — Compose `Path` data for each body part (ported from the
  egg vector drawables) and the `drawOrders` list.
- `editor/CatPainter.kt` — draws the paths with the colors from `CatPartColors`;
  cached per size.
- `CatRepository.kt` — Room `remember_cats` stores the full color list, so a
  favorited cat keeps any per-part edits and is no longer seed-reproducible.

The four egg `Cat` implementations are copies of the same AOSP algorithm and
generate identical colors for a given seed; only `eggs/Nougat` lacks the
first-message RNG that `R`/`S`/`Tiramisu` consume after the colors.

## Seed parity contract

`CatPartColors.colors(seed)` and the egg `Cat(Context, seed)` constructor consume
the same random numbers in the same order:

1. body color — `chooseP(P_BODY_COLORS)`; a transparent hit is replaced by a
   random HSV color (`nextFloat` + two `frandrange` calls)
2. belly — `chooseP(P_BELLY_COLORS)`
3. **back — `chooseP(P_BELLY_COLORS)`** (see below)
4. face spot — `chooseP(P_BELLY_COLORS)`
5. feet pattern — up to four `nextFloat` threshold checks
6. tail cap — one `nextFloat`
7. cap — `chooseP(P_LIGHT_SPOT_COLORS)` for a dark body, else `P_DARK_SPOT_COLORS`
8. collar — `chooseP(P_COLLAR_COLORS)`
9. bow tie — one `nextFloat`

Any added or removed random draw breaks the seed → appearance mapping. In
`R`/`S`/`Tiramisu` the message selection is consumed after all of the above and
does not affect colors.

### The invisible `back` draw

Every egg `Cat` constructor also tints an unused `back` drawable:

```java
tint(chooseP(nsr, P_BELLY_COLORS), D.back); // back is never in drawingOrder
```

The drawable is never drawn, but the random draw must still be consumed. The
editor had no `back` part; `CatPartColors.colors()` therefore has to call
`chooseP(nsr, P_BELLY_COLORS)` and discard the result at step 3 to stay aligned.

### Color tables

The editor tables are the same ARGB values as AOSP, written as negative
Kotlin ints (`-0xdededf` is `0xFF212121`). `isDark` is also identical:
`(r + g + b) < 0x80`, ignoring alpha.

### Transparency

AOSP tints a part with `0` to make it invisible. The editor stores
`Color.Transparent`. Both render nothing; `belly` keeps the body color when the
drawn color is transparent, which is visually equivalent because the belly path
sits inside the body.

### Rendering differences (not color)

- Both draw the same parts, but `drawOrders` renders `mouth` before `nose`,
  while AOSP `drawingOrder` renders `nose` before `mouth`; the overlap is
  negligible.
- `mouth` and `tail` are round strokes (widths `1.2` and `5`) as in the egg
  vector drawables, not filled paths.
- AOSP `Cat` is a `Drawable` that renders into a bitmap and also uses the body
  color for the notification icon background; the editor draws directly on the
  Compose canvas and has no notification icon.

### Seed sources

Random seeds use the same generator on both sides: the eggs call
`CatRandom.nextSeed()` directly and the editor's `Utilities.randomSeed()`
delegates to it, so a random cat here is drawn from the same seed distribution
as a random egg cat. Text input still uses `Utilities.string2Seed()` (numeric
strings are parsed as the seed, other text is hashed), which has no egg
counterpart.

### Seed stability across editor versions

A seed is a stable identifier, but its appearance depends on the generation
algorithm. Any algorithm drift (such as the missing `back` draw fixed on
2026-12-03) changes what an existing seed renders: a seed recorded under the
old mapping produces a different — now correctly aligned — cat.

What is and is not affected:

- Favorites are unaffected. `remember_cats` stores the full color list and
  restoring a favorite reuses the stored colors
  (`CatEditorScreen.kt` `updateCatSeed(cat.seed, cat.colors)`), so its
  appearance never depends on the current generator.
- New random cats, seed input, `egg://easter_egg/cat_editor/<seed>` deep links
  and the `generateRandomCat` App Function interpret the seed with the current
  algorithm, so they match the galleries after the alignment.
- No data migration is needed: no persisted `seed -> appearance` mapping exists,
  only favorited color arrays.
- Favorites are keyed by `seed + colors` (`CatRepository.kt` `isFavorite`), so
  an old favorite with the same seed is not confused with a newly generated cat.

Consequence for seed sharing: seeds exchanged between two builds that use the
same algorithm (and the galleries) are stable; seeds captured from an older,
misaligned editor build render a different cat after the update.

## Changing the cat generation

- Treat the egg `Cat` constructors as the source of truth. If a color table or a
  random draw changes, change it in all four eggs and in `CatPartColors`;
  otherwise the same seed renders differently in the gallery and the editor.
- Do not insert or remove a `chooseP`/`nextFloat` call without checking every
  later decision — all parts after it shift.
- Verify by replaying both sequences over a few thousand random seeds and
  comparing body/belly/back/face/feet/tail cap/cap/collar/bow tie values.
- Build check: `./gradlew :feature:cat-editor:compileDebugKotlin`.