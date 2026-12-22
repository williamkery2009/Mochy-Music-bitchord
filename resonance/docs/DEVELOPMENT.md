# Collaborative Development Workflow

Resonance Prism is developed in parallel by **ChatGPT Codex** and **Google Antigravity**, with GitHub (`williamkery2009/Resonance-Prism`) as the shared source of truth.

## Branch Strategy

| Branch | Purpose |
| --- | --- |
| `main` | Repository landing page & upstream Mochy Music base |
| `resonance-prism` | Shared integration branch for Resonance Prism |
| `antigravity/development` | Antigravity's local integration/dev branch (tracks `origin/resonance-prism`) |
| `antigravity/feature-*` | Scoped feature branches |
| `antigravity/fix-*` | Scoped bug-fix branches |

## Pre-Task Checklist

1. `git fetch origin --tags`
2. `git status` (never discard or overwrite uncommitted work)
3. `git log -n 10 --oneline origin/resonance-prism`
4. `gh pr list --state open`
5. Check whether recent commits modified the same patches or upstream files.
6. Safely update your branch before starting work.

## Rules

- **Never** force-push, reset uncommitted work, or push directly to `main` or `resonance-prism`.
- **Never** delete remote branches, change signing keys, change `applicationId`, publish releases, or modify production Render infra without explicit maintainer approval.
- **Never** commit secrets, tokens, keystores, session cookies, or YouTube credentials.
- **Never** apply historical patches (`android.patch`, `preview.patch`, `live.patch`, `motion.patch`, `studio.patch`, `atmos.patch`, `decoder.patch`, `space.patch`, `flow.patch`, `pulse.patch`, `pulsefix.patch`, `prism.patch`).
- **Always** keep changes minimal, verify with builds/tests, preserve credits & `AGENTS.md`, and submit PRs targeting `resonance-prism` only after maintainer review.
- **Docs location**: All shared engineering docs live under `resonance/docs/` (tracked by Git without modifying `.gitignore`).

## Responsibility Boundaries

| Owner | Areas |
| --- | --- |
| **ChatGPT Codex** | Audio engine & DSP, spatial audio, AutoMix, backend infrastructure, Listen Together networking, room chat, GitHub releases, final integration |
| **Google Antigravity** | UI rendering, animation engineering, performance profiling, memory optimization, UI testing, Android debugging, development documentation |

Do not modify the other assistant's active areas without coordinating through `resonance/docs/AI_HANDOFF.md` and maintainer approval.
