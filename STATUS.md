# Development status

## Implemented in foundation commit
- Gradle Java project settings (Java 25 toolchain and release target).
- Paper 1.21.11 API dependency declaration.
- Plugin descriptor and configurable root config/messages.
- SQLite JDBC wiring and initial player profile schema/repository.
- Initial `/lintangrpg` help/profile/reload/admin command routing.

## Not yet implemented
- Character selection/preview/evolutions and verified quest completion.
- Level/EXP progression, stats, rank and EX boss hunt.
- Combat, weapon skills, passive traits, and stamina gameplay.
- Equipment, crafting, gathering, familiars, spawn zones, MythicMobs/ModelEngine adapters.
- Dungeon lifecycle, global cooldown and party loot distribution.
- Economy provider adapters, auction, escrow trade.
- Party, guild, collection, mail, notification and player/admin GUIs.
- Database migrations beyond initial schema, offline cache, robust transactional escrow.

## Important constraints
- Do not claim compilation or tests until the owner runs them.
- Do not implement unsettled gameplay numbers as fixed constants; they must remain configurable.
- Verify third-party plugin API versions before implementing integrations.
