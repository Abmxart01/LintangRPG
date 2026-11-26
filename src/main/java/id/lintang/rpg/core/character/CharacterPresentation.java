package id.lintang.rpg.core.character;

import id.lintang.rpg.core.player.PlayerProfile;
import java.util.List;

public final class CharacterPresentation {
    private CharacterPresentation() { }
    public static List<String> profileLines(PlayerProfile p) {
        return List.of("Class: "+(p.classId()==null?"Unchosen":p.classId())+" (Evolution "+p.evolution()+")", "Level: "+p.level()+" | EXP: "+p.exp(), "Rank: "+p.rankId(), "Stat points: "+p.statPoints(), "STR "+p.str()+" / VIT "+p.vit()+" / AGI "+p.agi()+" / INT "+p.intelligence()+" / PER "+p.perception());
    }
}
