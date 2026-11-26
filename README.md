# LintangRPG

Modular medieval-fantasy MMORPG plugin for Lintang Univers, targeting Paper 1.21.11 and Java 25.

## Current implemented slice
- Gradle Java project, Paper API declaration, SQLite-backed player profiles.
- Configurable eight class definitions and first-join class selection chest GUI.
- Permanent one-time class selection, configurable EXP progression, manual stat allocation.
- Persisted quest-completion records and sequential evolution gates; admin grant command.
- Persisted rank counters and automatic configured promotion service.

This remains an incremental implementation, not a finished MMORPG. No build or tests have been run as requested.

## Commands
- `/lintangrpg help`, `/lintangrpg profile`
- `/lintangrpg class choose <class>`
- `/lintangrpg stats add <str|vit|agi|int|per> <points>`
- `/lintangrpg reload` (`lintangrpg.admin`)
- `/lintangrpg admin evolution <online-player> <1|2>`
- `/lintangrpg admin quest-complete <online-player> <quest-id>`

Use a compatible Gradle 9.1+ installation and Java 25. Owner performs all builds and tests. See `STATUS.md` for remaining systems.
