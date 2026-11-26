package id.lintang.rpg.core.items;

import java.util.Arrays;
import java.util.Optional;

public enum EquipmentGrade {
    FRACTURED("Fractured"), DEFECTIVE("Defective"), COMMON("Common"), PERFECT("Perfect"), BLESSED("Blessed"), CALAMITOUS("Calamitous"), GENESIS("Genesis");
    private final String name;
    EquipmentGrade(String name){this.name=name;}
    public String displayName(){return name;}
    public static Optional<EquipmentGrade> parse(String value){return Arrays.stream(values()).filter(g->g.name().equalsIgnoreCase(value)||g.displayName().equalsIgnoreCase(value)).findFirst();}
}
