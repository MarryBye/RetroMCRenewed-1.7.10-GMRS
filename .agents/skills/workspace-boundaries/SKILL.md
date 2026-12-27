---
name: workspace-boundaries
description: >-
  Strict workspace isolation and dependency hygiene rules for 1.7.10-GMRS
  Minecraft mod repositories. Always follow this skill to keep all work inside
  the current repository folder, never touch or search other mods/folders on the
  PC without explicit user permission, keep all test clients inside `run/`, and
  connect external mod dependencies strictly via JitPack or Maven.
---

# Workspace Isolation & Dependency Policy

## Hard Rules (Always Active)

1. **Do ALL work strictly inside the current repository / mod folder.**
   - Do **not** leave the current workspace to search, read, create, modify, copy, or build files elsewhere on the computer (other mod repos, launcher instances, modpacks, Desktop, parent directories, temp folders outside the repo, etc.).
   - The **only** exception is when the user explicitly requests and authorizes touching a specific external path in the current task. Without explicit user permission, stay 100% inside this folder.
2. **Connect external dependencies strictly via JitPack or Maven.**
   - Never link local jars, sibling folders, or hardcoded filesystem paths on the PC.
   - Whenever a mod legitimately requires another mod as a dependency, declare it exclusively via **JitPack** (`com.github.<org>:<repo>:<tag>`) or a **Maven** repository in `repositories.gradle` / `dependencies.gradle`.
   - Always honor the current repository's `AGENTS.md` dependency rules (for standalone mods that forbid extra dependencies, use reflection, `Loader.isModLoaded`, or `@Pseudo` mixins instead).
3. **Keep all test clients and servers inside this repository (`run/`).**
   - Never scatter duplicate test clients or modpacks across the computer.
   - Use `run/client` and `run/server` inside this workspace. If a second client configuration or profile is ever genuinely needed, create it strictly inside `run/` of this repository (which is gitignored).
   - For multiplayer tests (2+ players), launch multiple clients directly from this same workspace using `./gradlew runClient --username=PlayerA`, `--username=PlayerB`, etc.
4. **Commit locally freely; never push, tag, or release without explicit user instruction.**
   - Making descriptive local commits as work progresses is normal and encouraged.
   - Keep everything local until the user explicitly asks to release. Automated versioning, tagging, and GitHub Releases are handled by `.github/workflows/release-tags.yml` when a release is requested and pushed.
