package com.aetherteam.aether.inventory;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.AetherConfig;
import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.accessories.AccessoryItem;
import com.aetherteam.aether.item.accessories.cape.CapeItem;
import com.aetherteam.aether.item.accessories.cape.InvisibilityCloakItem;
import com.aetherteam.aether.item.accessories.gloves.GlovesItem;
import com.aetherteam.aether.item.accessories.pendant.PendantItem;
import com.aetherteam.aether.item.accessories.ring.RingItem;
import com.aetherteam.aether.item.accessories.miscellaneous.ShieldOfRepulsionItem;
import com.aetherteam.aether.compat.accessories.api.Accessory;
import com.aetherteam.aether.compat.accessories.api.slot.SlotBasedPredicate;
import com.aetherteam.aether.compat.accessories.api.slot.SlotPredicateRegistry;
import com.aetherteam.aether.compat.accessories.api.slot.SlotTypeReference;
import com.aetherteam.aether.compat.accessories.api.slot.UniqueSlotHandling;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class AetherAccessorySlots implements UniqueSlotHandling.RegistrationCallback {
    public static final Identifier GLOVES_PREDICATE = Identifier.fromNamespaceAndPath(Aether.MODID, "gloves_items");
    public static final Identifier RING_PREDICATE = Identifier.fromNamespaceAndPath(Aether.MODID, "ring_items");
    public static final Identifier PENDANT_PREDICATE = Identifier.fromNamespaceAndPath(Aether.MODID, "pendant_items");
    public static final Identifier CAPE_PREDICATE = Identifier.fromNamespaceAndPath(Aether.MODID, "cape_items");
    public static final Identifier SHIELD_PREDICATE = Identifier.fromNamespaceAndPath(Aether.MODID, "shield_items");
    public static final Identifier ACCESSORY_PREDICATE = Identifier.fromNamespaceAndPath(Aether.MODID, "accessory_items");

    public static final Identifier GLOVES_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "gloves_slot");
    public static final Identifier RING_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "ring_slot");
    public static final Identifier PENDANT_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "pendant_slot");
    public static final Identifier CAPE_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "cape_slot");
    public static final Identifier SHIELD_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "shield_slot");
    public static final Identifier ACCESSORY_SLOT_LOCATION = Identifier.fromNamespaceAndPath(Aether.MODID, "accessory_slot");

    public static final SlotTypeReference GLOVES_SLOT_REF = new SlotTypeReference(GLOVES_SLOT_LOCATION);
    public static final SlotTypeReference RING_SLOT_REF = new SlotTypeReference(RING_SLOT_LOCATION);
    public static final SlotTypeReference PENDANT_SLOT_REF = new SlotTypeReference(PENDANT_SLOT_LOCATION);
    public static final SlotTypeReference CAPE_SLOT_REF = new SlotTypeReference(CAPE_SLOT_LOCATION);
    public static final SlotTypeReference SHIELD_SLOT_REF = new SlotTypeReference(SHIELD_SLOT_LOCATION);
    public static final SlotTypeReference ACCESSORY_SLOT_REF = new SlotTypeReference(ACCESSORY_SLOT_LOCATION);

    private static SlotTypeReference GLOVES_SLOT = GLOVES_SLOT_REF;
    private static SlotTypeReference RING_SLOT = RING_SLOT_REF;
    private static SlotTypeReference PENDANT_SLOT = PENDANT_SLOT_REF;
    private static SlotTypeReference CAPE_SLOT = CAPE_SLOT_REF;
    private static SlotTypeReference SHIELD_SLOT = SHIELD_SLOT_REF;
    private static SlotTypeReference ACCESSORY_SLOT = ACCESSORY_SLOT_REF;

    public static final AetherAccessorySlots INSTANCE = new AetherAccessorySlots();

    public static boolean isGloves(ItemStack stack) {
        return stack.is(AetherTags.Items.ACCESSORIES_GLOVES) || stack.getItem() instanceof GlovesItem;
    }

    public static boolean isRing(ItemStack stack) {
        return stack.is(AetherTags.Items.ACCESSORIES_RINGS) || stack.getItem() instanceof RingItem;
    }

    public static boolean isPendant(ItemStack stack) {
        return stack.is(AetherTags.Items.ACCESSORIES_PENDANTS) || stack.getItem() instanceof PendantItem;
    }

    public static boolean isCape(ItemStack stack) {
        return stack.is(AetherTags.Items.ACCESSORIES_CAPES) || stack.getItem() instanceof CapeItem || stack.getItem() instanceof InvisibilityCloakItem;
    }

    public static boolean isShield(ItemStack stack) {
        return stack.is(AetherTags.Items.ACCESSORIES_SHIELDS) || stack.getItem() instanceof ShieldOfRepulsionItem;
    }

    public static boolean isAccessory(ItemStack stack) {
        return isGloves(stack) || isRing(stack) || isPendant(stack) || isCape(stack) || isShield(stack)
                || stack.is(AetherTags.Items.ACCESSORIES_MISCELLANEOUS) || stack.is(AetherTags.Items.ACCESSORIES)
                || stack.getItem() instanceof AccessoryItem || stack.getItem() instanceof Accessory;
    }

    private AetherAccessorySlots() {
        initPredicates();
        registerSlots(UniqueSlotHandling.DEFAULT_FACTORY);
    }

    public static void initPredicates() {
        SlotPredicateRegistry.register(GLOVES_PREDICATE, SlotBasedPredicate.ofStack(AetherAccessorySlots::isGloves));
        SlotPredicateRegistry.register(RING_PREDICATE, SlotBasedPredicate.ofStack(AetherAccessorySlots::isRing));
        SlotPredicateRegistry.register(PENDANT_PREDICATE, SlotBasedPredicate.ofStack(AetherAccessorySlots::isPendant));
        SlotPredicateRegistry.register(CAPE_PREDICATE, SlotBasedPredicate.ofStack(AetherAccessorySlots::isCape));
        SlotPredicateRegistry.register(SHIELD_PREDICATE, SlotBasedPredicate.ofStack(AetherAccessorySlots::isShield));
        SlotPredicateRegistry.register(ACCESSORY_PREDICATE, SlotBasedPredicate.ofStack(AetherAccessorySlots::isAccessory));
    }

    @Override
    public void registerSlots(UniqueSlotHandling.UniqueSlotBuilderFactory factory) {
        boolean useDefault = false;
        try {
            if (AetherConfig.COMMON != null && AetherConfig.COMMON.use_default_accessories_menu != null) {
                useDefault = AetherConfig.COMMON.use_default_accessories_menu.get();
            }
        } catch (Throwable ignored) {
        }
        if (!useDefault) {
            GLOVES_SLOT = factory.create(GLOVES_SLOT_LOCATION, 1).slotPredicates(GLOVES_PREDICATE).validTypes(
                EntityType.PLAYER,
                EntityType.ARMOR_STAND,
                EntityType.ZOMBIE,
                EntityType.ZOMBIE_VILLAGER,
                EntityType.HUSK,
                EntityType.SKELETON,
                EntityType.STRAY,
                EntityType.PIGLIN,
                EntityType.ZOMBIFIED_PIGLIN
            ).allowEquipFromUse(true).build();
            RING_SLOT = factory.create(RING_SLOT_LOCATION, 2).slotPredicates(RING_PREDICATE).validTypes(EntityType.PLAYER).allowEquipFromUse(true).build();
            PENDANT_SLOT = factory.create(PENDANT_SLOT_LOCATION, 1).slotPredicates(PENDANT_PREDICATE).validTypes(
                EntityType.PLAYER,
                EntityType.ARMOR_STAND,
                EntityType.ZOMBIE,
                EntityType.ZOMBIE_VILLAGER,
                EntityType.HUSK,
                EntityType.SKELETON,
                EntityType.STRAY,
                EntityType.PIGLIN,
                EntityType.ZOMBIFIED_PIGLIN
            ).allowEquipFromUse(true).build();
            CAPE_SLOT = factory.create(CAPE_SLOT_LOCATION, 1).slotPredicates(CAPE_PREDICATE).validTypes(EntityType.PLAYER, EntityType.ARMOR_STAND).allowEquipFromUse(true).build();
            SHIELD_SLOT = factory.create(SHIELD_SLOT_LOCATION, 1).slotPredicates(SHIELD_PREDICATE).validTypes(EntityType.PLAYER, EntityType.ARMOR_STAND).allowEquipFromUse(true).build();
            ACCESSORY_SLOT = factory.create(ACCESSORY_SLOT_LOCATION, 2).slotPredicates(ACCESSORY_PREDICATE).validTypes(EntityType.PLAYER, EntityType.ARMOR_STAND).allowEquipFromUse(true).build();
        }
    }

    public static SlotTypeReference getGlovesSlotType() {
        return GLOVES_SLOT != null ? GLOVES_SLOT : GLOVES_SLOT_REF;
    }

    public static SlotTypeReference getRingSlotType() {
        return RING_SLOT != null ? RING_SLOT : RING_SLOT_REF;
    }

    public static SlotTypeReference getPendantSlotType() {
        return PENDANT_SLOT != null ? PENDANT_SLOT : PENDANT_SLOT_REF;
    }

    public static SlotTypeReference getCapeSlotType() {
        return CAPE_SLOT != null ? CAPE_SLOT : CAPE_SLOT_REF;
    }

    public static SlotTypeReference getShieldSlotType() {
        return SHIELD_SLOT != null ? SHIELD_SLOT : SHIELD_SLOT_REF;
    }

    public static SlotTypeReference getAccessorySlotType() {
        return ACCESSORY_SLOT != null ? ACCESSORY_SLOT : ACCESSORY_SLOT_REF;
    }
}
