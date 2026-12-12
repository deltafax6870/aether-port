package com.aetherteam.aether.item.combat;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.client.AetherSoundEvents;
import com.aetherteam.aether.data.resources.registries.AetherEquipmentModels;
import com.google.common.collect.Maps;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;

import java.util.Map;

public class AetherArmorMaterials {
    public static final ArmorMaterial ZANITE = new ArmorMaterial(
        15, makeDefense(2, 5, 6, 2, 5), 9, AetherSoundEvents.ITEM_ARMOR_EQUIP_ZANITE, 0.0F, 0.0F, AetherTags.Items.ZANITE_REPAIRING, AetherEquipmentModels.ZANITE
    );
    public static final ArmorMaterial GRAVITITE = new ArmorMaterial(
        33, makeDefense(3, 6, 8, 3, 11), 10, AetherSoundEvents.ITEM_ARMOR_EQUIP_GRAVITITE, 2.0F, 0.0F, AetherTags.Items.GRAVITITE_REPAIRING, AetherEquipmentModels.GRAVITITE
    );
    public static final ArmorMaterial NEPTUNE = new ArmorMaterial(
        15, makeDefense(2, 5, 6, 2, 5), 10, AetherSoundEvents.ITEM_ARMOR_EQUIP_NEPTUNE, 1.0F, 0.0F, AetherTags.Items.NEPTUNE_REPAIRING, AetherEquipmentModels.NEPTUNE
    );
    public static final ArmorMaterial VALKYRIE = new ArmorMaterial(
        33, makeDefense(3, 6, 8, 3, 11), 10, AetherSoundEvents.ITEM_ARMOR_EQUIP_VALKYRIE, 2.0F, 0.0F, AetherTags.Items.VALKYRIE_REPAIRING, AetherEquipmentModels.VALKYRIE
    );
    public static final ArmorMaterial PHOENIX = new ArmorMaterial(
        33, makeDefense(3, 6, 8, 3, 11), 10, AetherSoundEvents.ITEM_ARMOR_EQUIP_PHOENIX, 2.0F, 0.0F, AetherTags.Items.PHOENIX_REPAIRING, AetherEquipmentModels.PHOENIX
    );
    public static final ArmorMaterial OBSIDIAN = new ArmorMaterial(
        37, makeDefense(3, 6, 8, 3, 19), 15, AetherSoundEvents.ITEM_ARMOR_EQUIP_OBSIDIAN, 3.0F, 0.0F, AetherTags.Items.OBSIDIAN_REPAIRING, AetherEquipmentModels.OBSIDIAN
    );
    public static final ArmorMaterial SENTRY = new ArmorMaterial(
        15, makeDefense(2, 5, 6, 2, 5), 9, AetherSoundEvents.ITEM_ARMOR_EQUIP_SENTRY, 0.0F, 0.0F, AetherTags.Items.SENTRY_REPAIRING, AetherEquipmentModels.SENTRY
    );

    private static Map<ArmorType, Integer> makeDefense(int boots, int legs, int chest, int helm, int body) {
        return Maps.newEnumMap(
            Map.of(ArmorType.BOOTS, boots, ArmorType.LEGGINGS, legs, ArmorType.CHESTPLATE, chest, ArmorType.HELMET, helm, ArmorType.BODY, body)
        );
    }
}
