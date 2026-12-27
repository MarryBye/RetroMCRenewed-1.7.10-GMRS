---
name: mod-release-workflow
description: >-
  Standard versioning, tagging, and GitHub Release workflow for any 1.7.10-GMRS
  Minecraft mod. Use when setting up or updating CI release workflows, deciding
  semantic version bumps (MAJOR.MINOR.PATCH), or verifying release jar naming.
---

# 1.7.10-GMRS Mod Release Workflow

## Release Only on Explicit User Request

- **Local commits are encouraged** as work progresses — make clean, descriptive commits locally (e.g., `feat:`, `fix:`, `refactor:`, `chore:`) after completing and verifying a logical step.
- **Never** push, create a tag, or publish a release on your own. Keep everything local until the user explicitly asks to release (e.g., "делаем релиз", "release", "publish").
- **Zero-token handoff to GitHub Actions:** Once the user approves a release, do not build/upload release artifacts locally or poll CI endlessly. Simply make a final commit (or amend the head commit message) containing `[release]`, run `git push`, and stop — GitHub Actions finishes the entire release automatically.
  - For normal non-release pushes to `main`, omit `[release]` (so no accidental tag/release is created).
  - You can also trigger a release directly via `git push origin <MAJOR.MINOR.PATCH>` or the `workflow_dispatch` button in GitHub Actions.

## Version Format & Automatic Bump Rules

All 1.7.10-GMRS mods use strict Semantic Versioning (`MAJOR.MINOR.PATCH`, no `v` prefix, e.g., `1.5.1`, `1.6.0`, `2.0.0`).

When publishing changes on `main`, the next version increments the previous latest tag by `+1`:
- **MAJOR (`(X+1).0.0`)**: Breaking API, world-save, or compatibility changes (`BREAKING CHANGE:` in commit body or `feat!:` / `fix!:` prefix).
- **MINOR (`X.(Y+1).0`)**: New features, content, or ports (`feat:` or `feat(...):` commits since the last tag).
- **PATCH (`X.Y.(Z+1)`)**: Bug fixes, refactors, balances, or maintenance (`fix:`, `refactor:`, `chore:`, etc.).

## Required Release Artifacts

Every GitHub Release must publish jars matching:

```text
<MODNAME>-<MODVERSION>-1.7.10-GMRS.jar
<MODNAME>-<MODVERSION>-1.7.10-GMRS-dev.jar
<MODNAME>-<MODVERSION>-1.7.10-GMRS-api.jar
<MODNAME>-<MODVERSION>-1.7.10-GMRS-source.jar
```

(Plus any optional mod-specific companion jar configured in `addon.gradle`.)

### Standard `addon.gradle` Jar Naming Block

```groovy
tasks.withType(org.gradle.jvm.tasks.Jar).configureEach {
    if (name in ["jar", "devJar", "sourcesJar", "apiJar"]) {
        archiveBaseName.set("<MODNAME>")
        archiveVersion.set("${project.version}-1.7.10-GMRS")
        if (name == "sourcesJar") archiveClassifier.set("source")
    }
}
```

### Universal GitHub Actions Template

Copy [references/release-tags.yml](./references/release-tags.yml) directly into `.github/workflows/release-tags.yml` of any 1.7.10-GMRS mod repository — it works without hardcoding `<MODNAME>`!

## Verification Checklist Before Publishing

1. Confirm `addon.gradle` produces `<MODNAME>-<MODVERSION>-1.7.10-GMRS{,-dev,-api,-source}.jar`.
2. Run `./gradlew spotlessApply check build` locally and inspect `build/libs/` to verify all 4 required jars exist.
3. Confirm `.github/workflows/release-tags.yml`:
   - Triggers **only** when a pushed commit on `main` contains `[release]`, when a `MAJOR.MINOR.PATCH` tag is pushed, or when run manually via `workflow_dispatch`.
   - Runs `./gradlew check` **before** creating any tag (never tag a failing build).
   - Skips tagging on `push` if `HEAD` is already tagged.
   - Computes the next `MAJOR.MINOR.PATCH` version, creates & pushes the tag, builds with that exact tag version, verifies all 4 jar suffixes exist, and publishes a GitHub Release with auto-generated notes (or `.changelogs/<VERSION>.md` if present).
4. Remember: the AI agent never pushes, tags, or releases unless the user explicitly asks.
