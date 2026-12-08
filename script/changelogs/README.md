# Changelogs

## `changelogs.py` — Fastlane metadata

Parse `CHANGELOG.md` and `app/build.gradle.kts` files, generate the latest version `fastlane changelogs/*.txt` files

| Code      | Markdown                                 | fastlane changelogs/*.txt                                                            |
|-----------|------------------------------------------|--------------------------------------------------------------------------------------|
| **en-US** | [CHANGELOG.md](../../CHANGELOG.md)       | [fastlane/../**en-US**/changelogs](../../fastlane/metadata/android/en-US/changelogs) |
| **zh-CN** | [CHANGELOG_zh.md](../../CHANGELOG_zh.md) | [fastlane/../**zh-CN**/changelogs](../../fastlane/metadata/android/zh-CN/changelogs) |

## Changelog conventions

`CHANGELOG.md` and `CHANGELOG_zh.md` are curated by hand. Keep both files in the same order
and with the same entries.

- Group entries by change type, in the same order as `generate_release_notes.py`
  (`TYPE_ORDER`): new features, bug fixes, performance, refactoring, style, documentation,
  build, chores, removals.
- Append the related issue or PR reference to the end of an entry as a Markdown link, e.g.
  `[#1053](https://github.com/hushenghao/AndroidEasterEggs/issues/1053)`. Separate multiple
  references with a space.
- Keep each entry on one line. `changelogs.py` strips the links, and the generated fastlane
  notes must stay within the Google Play limit of 500 characters.

### Usage

1. Make sure the `versionName` and `versionCode` fields of `app/build.gradle.kts` are correct.

    ```kotlin
    versionCode = 38
    versionName = "2.3.1"
    ```

2. Edit the latest changelog of the `CHANGLOG*.md` files to `versionName`.

    ```markdown
    ### v2.3.1

    - Feat: xxx
    - Fix: xxx
    - ...
    ```

3. Run script.

    ```sh
    python3 ./changelogs.py
    ```

4. Check whether the generated changelog files `versionCode.txt` is correct.

    * fastlane/metadata/android/**en-US**/changelogs/38.txt
    * fastlane/metadata/android/**zh-CN**/changelogs/38.txt

---

## `generate_release_notes.py` — Release notes from git log

Parse Conventional Commits between git refs and generate release notes in Markdown.

### Usage

```sh
# Generate grouped release notes (for GitHub Release)
python3 generate_release_notes.py --current-tag v5.3.0

# Generate CHANGELOG.md draft (flat list, with <DATE> placeholder)
python3 generate_release_notes.py --current-tag v5.3.0 --draft

# Specify ref range explicitly
python3 generate_release_notes.py --from-ref v5.2.0 --to-ref v5.3.0

# Write to file
python3 generate_release_notes.py --current-tag v5.3.0 --output release_notes.md
```

### How it works

- Runs `git log` between `v5.2.0..v5.3.0` (auto-detects previous tag if `--from-ref` omitted)
- Parses Conventional Commits (`feat:`, `fix:`, `chore:`, etc.)
- Groups by type and outputs Markdown
- Deduplicates entries with the same description, merging their PR/issue refs
  (e.g. repeated `New translations from Crowdin` commits become one line: `(#942, #945, ...)`)
- `ci:` and `test:` commits are excluded from the generated output
- `--draft` mode produces a flat list suitable for pasting into `CHANGELOG.md`

### Commit type mapping

| Prefix | Release Notes Section | Usage |
|--------|-----------------------|-------|
| `feat` | ✨ New Features | New features or user-facing capabilities (including new UI styles/layouts) |
| `fix` | 🐛 Bug Fixes | Bug fixes (including UI visual, alignment, or layout fixes) |
| `perf` (`pref`) | ⚡ Performance Improvements | Performance improvements |
| `refactor` | ♻️ Code Refactoring | Code refactoring without changing external behavior |
| `style` | 🎨 Code Style | **Code formatting, whitespace, or lint suppressions only** — do not use for UI visual/layout changes |
| `doc` / `docs` | 📝 Documentation | Documentation updates |
| `build` | 🏗️ Build System | Build scripts, Gradle config, or dependency updates |
| `chore` | 🔧 Chores | Routine maintenance, release prep, or IDE config |
| `del` | 🗑️ Removals | Removing features, modules, or deprecated code |
| `ci` / `test` | _(excluded)_ | CI workflows and test changes |
