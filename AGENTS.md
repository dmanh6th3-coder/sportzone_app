# SportZone — AI Agents

This file documents the AI agents available for this project.
It applies to all AI coding assistants (GitHub Copilot, OpenAI Codex, etc.).

## Workflow: Minimal AI Workflow (MAW)

Every coding task follows 3 phases: **CLARIFY → THINK → DO → DONE**

### Core rules
- Never start coding without a written Plan
- Always clarify ambiguous tasks before planning — ask questions in chat, end the turn, wait for reply
- Never mark done until review + QA pass

<!-- FLAGS CANONICAL: when adding/removing flags, only change here -->
### User Flags

Add flag at the end of the request to control Phase 0. **Default is `--auto`.**

| Flag | Action |
|------|--------|
| `--auto` *(default)* | Agent auto-evaluates complexity |
| `--simple` | Skip Phase 0, go to Phase 1 directly |
| `--deep` | Trigger `full_analyze` before planning |
| `--skip-qa` | Skip Phase 2c QA (only for type `docs` / `chore`) |

> Flag goes at the **end** of the request. Example: `fix typo --simple` · `refactor auth module --deep`

## Agents

| Agent | File | Role |
|-------|------|------|
| `sz-coding` | `.github/agents/sz-coding.agent.md` | Orchestrator — runs full MAW flow |
| `sz-review` | `.github/agents/sz-review.agent.md` | Code review, returns severity findings |
| `sz-qa` | `.github/agents/sz-qa.agent.md` | QA from user perspective, test matrix |

## Communication

- **Language:** Vietnamese
- Agents respond in Vietnamese; keep technical terms (function, class, API, PR...) in English

## Stack

- **Tech:** Android, Java, Gradle (Kotlin DSL)
- **Source:** app/src/main/
- **Test:** `./gradlew test`
- **Build:** `./gradlew assembleDebug`
- **Conventions:** Follow existing code style

## Skills

Agents may read skill files in `.github/skills/` for specialized tasks:

| Skill | Path | When to use |
|-------|------|-------------|
| Analyze Lite | `.github/skills/analyze/analyze_lite/SKILL.md` | Medium-complexity task analysis |
| Full Analyze | `.github/skills/analyze/full_analyze/SKILL.md` | Large refactors, unknown root cause |
| Codebase Scan | `.github/skills/codebase/codebase-scan/SKILL.md` | Map project structure |
| Commit Prep | `.github/skills/vcs/commit-prep/SKILL.md` | Prepare commits |
