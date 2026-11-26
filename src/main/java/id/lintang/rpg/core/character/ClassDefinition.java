package id.lintang.rpg.core.character;

import java.util.List;

public record ClassDefinition(String id, String displayName, String description, String combatStyle,
                              int innateStr, int innateVit, int innateAgi, int innateInt, int innatePer,
                              List<String> skillPreview, String evolutionOne, String evolutionTwo) { }
