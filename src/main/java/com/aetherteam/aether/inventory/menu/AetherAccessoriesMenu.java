package com.aetherteam.aether.inventory.menu;

import com.aetherteam.aether.attachment.AetherAccessoryAttachment;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.inventory.AetherAccessorySlots;
import com.aetherteam.aether.mixin.mixins.common.accessor.CraftingMenuAccessor;
import com.aetherteam.aether.network.packet.clientbound.AetherAccessorySyncPacket;
import com.aetherteam.aether.compat.accessories.api.menu.AccessoriesSlotGenerator;
import com.aetherteam.aether.compat.accessories.api.slot.SlotPredicateRegistry;
import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class AetherAccessoriesMenu extends AbstractCraftingMenu {
    private static final Map<EquipmentSlot, Identifier> TEXTURE_EMPTY_SLOTS = Map.of(
        EquipmentSlot.FEET,
        InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS,
        EquipmentSlot.LEGS,
        InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS,
        EquipmentSlot.CHEST,
        InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE,
        EquipmentSlot.HEAD,
        InventoryMenu.EMPTY_ARMOR_SLOT_HELMET
    );
    private static final EquipmentSlot[] SLOT_IDS = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private final Player owner;
    public final boolean hasButton;

    public AetherAccessoriesMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, true);
    }

    public AetherAccessoriesMenu(int containerId, Inventory playerInventory, boolean hasButton) {
        super(AetherMenuTypes.ACCESSORIES.get(), containerId, 2, 2);
        this.owner = playerInventory.player;
        this.hasButton = hasButton;

        // Slot 0: Crafting result
        this.addSlot(new ResultSlot(playerInventory.player, this.craftSlots, this.resultSlots, 0, 154, 28));

        // Slots 1-4: 2x2 Crafting matrix
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                this.addSlot(new Slot(this.craftSlots, j + i * 2, 116 + j * 18, 18 + i * 18));
            }
        }

        int x = 77, y = 8;

        com.aetherteam.aether.compat.accessories.api.AccessoriesCapability cap = com.aetherteam.aether.compat.accessories.api.AccessoriesCapability.get(this.owner);
        if (cap instanceof com.aetherteam.aether.compat.accessories.api.AetherAccessoryCapabilityHolder holder) {
            holder.refreshFromAttachment();
        }

        // Slots 5-12: Aether Accessories (8 slots)
        // Column 1: Pendant (5), Cape (6), Shield (7)
        AccessoriesSlotGenerator.of(this::addSlot, x, y, this.owner, AetherAccessorySlots.getPendantSlotType(), AetherAccessorySlots.getCapeSlotType(), AetherAccessorySlots.getShieldSlotType()).column();
        // Column 2: Ring 1 (8), Ring 2 (9), Gloves (10)
        AccessoriesSlotGenerator.of(this::addSlot, x + 18, y, this.owner, AetherAccessorySlots.getRingSlotType(), AetherAccessorySlots.getGlovesSlotType()).column();
        // Row bottom: Misc 1 (11), Misc 2 (12)
        AccessoriesSlotGenerator.of(this::addSlot, x, y + (3 * 18), this.owner, AetherAccessorySlots.getAccessorySlotType()).row();

        // Slots 13-16: Armor (Helmet, Chestplate, Leggings, Boots)
        for (int k = 0; k < 4; k++) {
            EquipmentSlot equipmentslot = SLOT_IDS[k];
            Identifier resourcelocation = TEXTURE_EMPTY_SLOTS.get(equipmentslot);
            this.addSlot(new ArmorSlot(playerInventory, this.owner, equipmentslot, 36 + (3 - k), 59, 8 + k * 18, resourcelocation));
        }

        // Slots 17-43: Main player inventory (27 slots)
        for (int l = 0; l < 3; l++) {
            for (int j1 = 0; j1 < 9; j1++) {
                this.addSlot(new Slot(playerInventory, j1 + (l + 1) * 9, 8 + j1 * 18, 84 + l * 18));
            }
        }

        // Slots 44-52: Hotbar (9 slots)
        for (int i1 = 0; i1 < 9; i1++) {
            this.addSlot(new Slot(playerInventory, i1, 8 + i1 * 18, 142));
        }

        // Slot 53: Offhand (1 slot)
        this.addSlot(new Slot(playerInventory, 40, 116, 62) {
            @Override
            public void setByPlayer(ItemStack p_270969_, ItemStack p_299918_) {
                AetherAccessoriesMenu.this.owner.onEquipItem(EquipmentSlot.OFFHAND, p_299918_, p_270969_);
                super.setByPlayer(p_270969_, p_299918_);
            }

            @Override
            public Identifier getNoItemIcon() {
                return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
            }
        });
    }

    @Override
    public Slot getResultSlot() {
        return this.slots.get(0);
    }

    @Override
    public List<Slot> getInputGridSlots() {
        return this.slots.subList(1, 5);
    }

    public CraftingContainer getCraftSlots() {
        return this.craftSlots;
    }

    @Override
    public RecipeBookType getRecipeBookType() {
        return RecipeBookType.CRAFTING;
    }

    @Override
    protected Player owner() {
        return this.owner;
    }

    /**
     * Callback for when the crafting matrix is changed.
     */
    @Override
    public void slotsChanged(Container inventory) {
        if (this.owner.level() instanceof ServerLevel serverLevel) {
            CraftingMenuAccessor.callSlotChangedCraftingGrid(this, serverLevel, this.owner, this.craftSlots, this.resultSlots, null);
        }
    }

    /**
     * Called when the container is closed.
     */
    @Override
    public void removed(Player player) {
        super.removed(player);
        this.resultSlots.clearContent();
        if (!player.level().isClientSide()) {
            this.clearContainer(player, this.craftSlots);
            if (player instanceof ServerPlayer serverPlayer) {
                AetherAccessoryAttachment attachment = player.getData(AetherDataAttachments.AETHER_ACCESSORIES);
                if (attachment != null) {
                    PacketDistributor.sendToPlayer(serverPlayer, new AetherAccessorySyncPacket(player.getId(), attachment.getItems()));
                }
            }
        }
    }

    /**
     * Determines whether supplied player can use this container
     */
    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /**
     * Handle when the stack in slot {@code index} is shift-clicked.
     */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack1 = slot.getItem();
            itemStack = itemStack1.copy();
            EquipmentSlot equipmentSlot = player.getEquipmentSlotForItem(itemStack);
            Collection<SlotType> accessorySlots = SlotPredicateRegistry.getValidSlotTypes(player, itemStack);

            if (index == 0) {
                // Result slot: move to main inventory or hotbar
                if (!this.moveItemStackTo(itemStack1, 17, 53, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(itemStack1, itemStack);
            } else if (index >= 1 && index < 5) {
                // Crafting grid: move to main inventory or hotbar
                if (!this.moveItemStackTo(itemStack1, 17, 53, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 5 && index < 13) {
                // Accessory slots (5..12): unequip into hotbar first, then main inventory
                if (!this.moveItemStackTo(itemStack1, 44, 53, false) && !this.moveItemStackTo(itemStack1, 17, 44, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 13 && index < 17) {
                // Armor slots (13..16): unequip into hotbar first, then main inventory
                if (!this.moveItemStackTo(itemStack1, 44, 53, false) && !this.moveItemStackTo(itemStack1, 17, 44, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR && !this.slots.get(16 - equipmentSlot.getIndex()).hasItem()) {
                // Shift-clicked armor from inventory: move to armor slot
                int i = 16 - equipmentSlot.getIndex();
                if (!this.moveItemStackTo(itemStack1, i, i + 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (!accessorySlots.isEmpty() && !this.getEmptyAccessorySlots(accessorySlots).isEmpty()) {
                // Shift-clicked accessory from inventory: move to first valid empty accessory slot
                boolean moved = false;
                for (int i : this.getEmptyAccessorySlots(accessorySlots)) {
                    if (this.moveItemStackTo(itemStack1, i, i + 1, false)) {
                        moved = true;
                        break;
                    }
                }
                if (!moved) {
                    // Valid accessory slots full: toggle between main inventory and hotbar
                    if (index >= 17 && index < 44) {
                        if (!this.moveItemStackTo(itemStack1, 44, 53, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else if (index >= 44 && index < 53) {
                        if (!this.moveItemStackTo(itemStack1, 17, 44, false)) {
                            return ItemStack.EMPTY;
                        }
                    } else {
                        return ItemStack.EMPTY;
                    }
                }
            } else if (equipmentSlot == EquipmentSlot.OFFHAND && !this.slots.get(53).hasItem()) {
                // Shift-clicked shield/offhand item: move to offhand slot
                if (!this.moveItemStackTo(itemStack1, 53, 54, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 17 && index < 44) {
                // Normal item in main inventory: move to hotbar
                if (!this.moveItemStackTo(itemStack1, 44, 53, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index >= 44 && index < 53) {
                // Normal item in hotbar: move to main inventory
                if (!this.moveItemStackTo(itemStack1, 17, 44, false)) {
                    return ItemStack.EMPTY;
                }
            } else if (index == 53) {
                // Item in offhand: move to hotbar then main inventory
                if (!this.moveItemStackTo(itemStack1, 44, 53, false) && !this.moveItemStackTo(itemStack1, 17, 44, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                return ItemStack.EMPTY;
            }

            if (itemStack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY, itemStack);
            } else {
                slot.setChanged();
            }

            if (itemStack1.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack);
            if (index == 0) {
                player.drop(itemStack1, false);
            }
        }
        return itemStack;
    }

    private List<Integer> getEmptyAccessorySlots(Collection<SlotType> slotData) {
        List<Integer> slots = new ArrayList<>();
        for (SlotType identifier : slotData) {
            switch (identifier.name()) {
                case "aether:pendant_slot" -> slots.add(5);
                case "aether:cape_slot" -> slots.add(6);
                case "aether:shield_slot" -> slots.add(7);
                case "aether:ring_slot" -> {
                    slots.add(8);
                    slots.add(9);
                }
                case "aether:gloves_slot" -> slots.add(10);
            }
        }
        // General accessory slots accept ANY Aether accessory
        for (SlotType identifier : slotData) {
            if ("aether:accessory_slot".equals(identifier.name())) {
                slots.add(11);
                slots.add(12);
            }
        }
        slots.removeIf(index -> this.slots.get(index).hasItem());
        return slots;
    }

    /**
     * Called to determine if the current slot is valid for the stack merging (double-click) code.
     */
    @Override
    public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
        return slot.container != this.resultSlots && super.canTakeItemForPickAll(stack, slot);
    }
}
