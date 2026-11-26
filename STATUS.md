## Implemented
- Gradle/Paper Java 25 bootstrap, descriptor, configurable root config/messages.
- SQLite default connection and player profile / initial rank / quest schema.
- First-join class preview/selection GUI and permanent class choice for all 8 configured base classes.
- Configured character EXP formula, level cap and manual stat allocations.
- Quest completion persistence, evolution-stage gate, sequential admin evolution command.
- Rank progress repository and automatic promotion service based on configurable requirements.

## Not yet implemented
- Class evolution ability and optional class weapon reward templates; quest subsystem integration beyond persisted completion API/admin validation.
- EX boss-hunt window/demotion.
- Character profile full GUI, stat formulas, innate bonuses applied to actual combat attributes, Essence of Rebirth.
- Combat resource/weapon skill/passive systems.
- Equipment, crafting, gathering gameplay and item integrations.
- Familiar, zones and MythicMobs/ModelEngine adapters.
- Dungeon lifecycle/reset/reward and party item distribution.
- Economy adapters, auction, safe persistent escrow trade.
- Party, guild, full collection/achievements, mail, notifications, all YAML menus and admin panel.
- MySQL/MariaDB runtime driver dependency and robust schema migration framework.

## Constraints
- No build or tests have been run; owner requested that.
- Validate optional integrations against installed API versions before adapters are added.
- Keep gameplay settings configurable and avoid implying unfinished modules are complete.
