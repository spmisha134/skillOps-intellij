# SkillOps 1.0.1

SkillOps 1.0.1 opens new sessions faster, fixes forked sessions in Resume and Fork, cleans up session descriptions, and makes the right-click SkillOps menu match the Tools menu.

### Changed

- Open **New** Codex and Claude Code sessions immediately. Claude no longer scans every past session first. Codex loads its cached model list in the background and keeps the built-in models until it is ready.
- Show the full **SkillOps** menu when you right-click in the Project view, matching **Tools → SkillOps**. This replaces the separate **Create Skill** and **Validate SkillOps** entries.
- Rename **Validate SkillOps** to **Validate Skills** and move it to **SkillOps → Codex**, next to **Create Skill**. **New → Create Skill** is unchanged.
- Label forked Codex sessions **Fork of …**. Label a Claude Code session that starts with another session's messages **Continued from …**. Both open as their own session.
- Hide Codex subagent sessions from Resume and Fork. Open their parent session instead.

### Fixed

- Resume or fork a forked Codex session by its own ID. Previously it opened the parent session.
- List a forked Codex session only under its own project. Previously it also appeared under its parent's project with the parent's ID.
- Leave out text the agent added, not the user, from session titles, prompts, and tasks. For Codex, this covers interrupted-turn notices, injected skill files, internal recovery notes, and image placeholders. For Claude Code, it covers system reminders, task notifications, shell output, interruption notices, and compaction summaries.

## Compatibility

- Supports IntelliJ IDEA 2024.2 and newer releases.
