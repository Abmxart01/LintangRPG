package id.lintang.rpg.core.player;

import java.util.UUID;

/** Immutable persisted character snapshot. Innate class bonuses are intentionally separate from allocated points. */
public record PlayerProfile(UUID uuid, String lastName, String classId, int evolution, int level, long exp, String rankId,
                            int statPoints, int str, int vit, int agi, int intelligence, int perception) { }
