# AGENTS.md — STEPPYBARA Workspace Rules (Google Antigravity)

> Read `SPEC.md` and `.agents/skills/steppybara-builder/SKILL.md` completely before planning or writing any code.

## 1. Token-Saving & Phase-Gated Rules (STRICT)
- **Phase 0 = Plan Only:** Output architecture, folder tree, dependencies, and risks as an Implementation Plan, then **STOP** for approval.
- **One Phase Per Turn:** Execute only the approved phase (`Phase 1` through `Phase 7`). Never touch future phases early.
- **Targeted File Reads:** Never dump large files or `node_modules` into context. Read only the specific files relevant to the current phase.
- **End-of-Phase Verification:** Run and report:
  1. `npx tsc --noEmit` (0 errors)
  2. `npm run lint` (0 errors)
  3. `npm test -- --watchAll=false` (100% pass)
- **Low-RAM Hardware Constraint:** Never launch Android Studio or the Android Emulator. Use Jest CLI, USB physical device (`npx expo start --dev-client`), or EAS cloud builds.

## 2. Scope Guardrails
- **No Bloat:** No backend, no auth, no cloud sync, no analytics SDK, no virtual coins, no streak penalties, no GPS tracking, no paywall UI (`isPro` boolean stub in SQLite `settings` only).
- **Design & i18n:** All colors from `src/theme/tokens.ts`. All strings from `src/i18n/en.json` and `ar.json` using `{{name}}` (never hardcoded `"Mochi"`). Logical layout props (`marginStart`/`paddingEnd`) everywhere.
