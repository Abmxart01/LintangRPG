# LintangRPG

Modular medieval-fantasy MMORPG plugin for the Lintang Univers Paper server.

## Build environment
- Paper API: `1.21.11-R0.1-SNAPSHOT`
- Java toolchain/release: 25
- Gradle Wrapper: generate with a Gradle 9.1+ installation (`gradle wrapper --gradle-version 9.1.0`) on the maintainer's machine.
- Default storage: SQLite; optional MySQL/MariaDB settings are in `config.yml`.

## Current implementation status
This repository is being built incrementally. The current commit contains project bootstrap, plugin lifecycle, configurable messages, SQLite JDBC storage, an initial player profile repository, and basic `/lintangrpg` commands. It is **not a complete MMORPG implementation and is not claimed to compile or be production-ready**. Per the project request, no build or tests have been run.

## Initial commands
- `/lintangrpg help`
- `/lintangrpg profile [online-player]`
- `/lintangrpg reload` (`lintangrpg.admin`)

## Data and safety notes
SQLite data is written below the plugin data folder. Back up `plugins/LintangRPG/data` before upgrades. Optional integration adapters and gameplay modules remain to be implemented and verified against their installed plugin APIs.
