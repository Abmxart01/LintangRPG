package id.lintang.rpg.core.items;

import java.util.List;
import java.util.Map;
import java.util.Set;

public record EquipmentDefinition(String id,String name,String material,int level,EquipmentGrade grade,EquipmentSlot slot,Set<String> allowedClasses,Map<String,Double> stats,List<String> lore) {}
