package com.aetherteam.aether.compat.accessories.api;

import com.aetherteam.aether.attachment.AetherAccessoryAttachment;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.inventory.AetherAccessorySlots;
import com.aetherteam.aether.network.packet.clientbound.AetherAccessorySyncPacket;
import com.aetherteam.aether.compat.accessories.api.attributes.AccessoryAttributeBuilder;
import com.aetherteam.aether.compat.accessories.api.equip.EquipAction;
import com.aetherteam.aether.compat.accessories.api.slot.SlotEntryReference;
import com.aetherteam.aether.compat.accessories.api.slot.SlotReference;
import com.aetherteam.aether.compat.accessories.api.slot.SlotType;
import com.aetherteam.aether.compat.accessories.api.slot.SlotTypeReference;
import com.aetherteam.aether.compat.accessories.impl.slot.SlotReferenceImpl;
import it.unimi.dsi.fastutil.Pair;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class AetherAccessoryCapabilityHolder implements AccessoriesCapability {
    private final LivingEntity entity;
    private final Map<String, AccessoriesContainer> containers = new LinkedHashMap<>();
    private final Map<String, AccessoriesContainer> containerView = Collections.unmodifiableMap(containers);
    private final List<AccessoriesContainer> orderedContainers;
    private boolean isUpdating = false;


    public AetherAccessoryCapabilityHolder(LivingEntity entity) {
        this.entity = entity;
        initContainers();
        orderedContainers = List.copyOf(new LinkedHashSet<>(containers.values()));
        loadFromAttachment();
    }

    private void initContainers() {
        AccessoriesContainer pendant = createContainer(AetherAccessorySlots.PENDANT_SLOT_LOCATION.toString(), 1, AetherAccessoryAttachment.PENDANT_SLOT);
        AccessoriesContainer cape = createContainer(AetherAccessorySlots.CAPE_SLOT_LOCATION.toString(), 1, AetherAccessoryAttachment.CAPE_SLOT);
        AccessoriesContainer shield = createContainer(AetherAccessorySlots.SHIELD_SLOT_LOCATION.toString(), 1, AetherAccessoryAttachment.SHIELD_SLOT);
        AccessoriesContainer rings = createContainer(AetherAccessorySlots.RING_SLOT_LOCATION.toString(), 2, AetherAccessoryAttachment.RING_SLOT_1);
        AccessoriesContainer gloves = createContainer(AetherAccessorySlots.GLOVES_SLOT_LOCATION.toString(), 1, AetherAccessoryAttachment.GLOVES_SLOT);
        AccessoriesContainer misc = createContainer(AetherAccessorySlots.ACCESSORY_SLOT_LOCATION.toString(), 2, AetherAccessoryAttachment.MISC_SLOT_1);

        containers.put(AetherAccessorySlots.PENDANT_SLOT_LOCATION.toString(), pendant);
        containers.put(AetherAccessorySlots.CAPE_SLOT_LOCATION.toString(), cape);
        containers.put(AetherAccessorySlots.SHIELD_SLOT_LOCATION.toString(), shield);
        containers.put(AetherAccessorySlots.RING_SLOT_LOCATION.toString(), rings);
        containers.put(AetherAccessorySlots.GLOVES_SLOT_LOCATION.toString(), gloves);
        containers.put(AetherAccessorySlots.ACCESSORY_SLOT_LOCATION.toString(), misc);

        containers.put("pendant", pendant);
        containers.put("cape", cape);
        containers.put("shield", shield);
        containers.put("ring", rings);
        containers.put("gloves", gloves);
        containers.put("accessory", misc);

        containers.put("pendant_slot", pendant);
        containers.put("cape_slot", cape);
        containers.put("shield_slot", shield);
        containers.put("ring_slot", rings);
        containers.put("gloves_slot", gloves);
        containers.put("accessory_slot", misc);
    }

    private AccessoriesContainer createContainer(String slotName, int size, int attachmentBaseIndex) {
        AccessoriesContainer container = new AccessoriesContainer(this, slotName, size);
        container.getAccessories().setChangeCallback((slotIndex, newStack) -> {
            if (this.isUpdating) return;
            int globalIndex = attachmentBaseIndex + slotIndex;
            onSlotChanged(slotName, slotIndex, globalIndex, newStack);
        });
        return container;
    }

    private void onSlotChanged(String slotName, int slotIndex, int globalIndex, ItemStack newStack) {
        AetherAccessoryAttachment attachment = getAttachment();
        if (attachment == null) return;

        ItemStack oldStack = attachment.getItem(globalIndex);
        attachment.setItem(globalIndex, newStack.isEmpty() ? ItemStack.EMPTY : newStack.copy());

        SlotReference ref = new SlotReferenceImpl(this.entity, slotName, slotIndex,
                () -> newStack,
                s -> setContainerSlot(slotName, slotIndex, s));

        // 1. Handle unequip
        if (!oldStack.isEmpty() && !ItemStack.isSameItemSameComponents(oldStack, newStack)) {
            Accessory oldAcc = AccessoryRegistry.getAccessoryOrDefault(oldStack);
            if (oldAcc != null) {
                oldAcc.onUnequip(oldStack, ref);
                removeAttributeModifiers(oldAcc, oldStack, ref);
            }
        }

        // 2. Handle equip
        if (!newStack.isEmpty() && !ItemStack.isSameItemSameComponents(oldStack, newStack)) {
            Accessory newAcc = AccessoryRegistry.getAccessoryOrDefault(newStack);
            if (newAcc != null) {
                newAcc.onEquip(newStack, ref);
                applyAttributeModifiers(newAcc, newStack, ref);
            }
        }

        // 3. Sync to clients
        syncToClients();
    }

    public void applyAttributeModifiers(Accessory acc, ItemStack stack, SlotReference ref) {
        AccessoryAttributeBuilder builder = new AccessoryAttributeBuilder();
        acc.getDynamicModifiers(stack, ref, builder);
        for (Map.Entry<Holder<Attribute>, List<AttributeModifier>> entry : builder.getModifiers().entrySet()) {
            AttributeInstance inst = this.entity.getAttribute(entry.getKey());
            if (inst != null) {
                for (AttributeModifier mod : entry.getValue()) {
                    if (!inst.hasModifier(mod.id())) {
                        inst.addTransientModifier(mod);
                    }
                }
            }
        }
    }

    public void removeAttributeModifiers(Accessory acc, ItemStack stack, SlotReference ref) {
        AccessoryAttributeBuilder builder = new AccessoryAttributeBuilder();
        acc.getDynamicModifiers(stack, ref, builder);
        for (Map.Entry<Holder<Attribute>, List<AttributeModifier>> entry : builder.getModifiers().entrySet()) {
            AttributeInstance inst = this.entity.getAttribute(entry.getKey());
            if (inst != null) {
                for (AttributeModifier mod : entry.getValue()) {
                    if (inst.hasModifier(mod.id())) {
                        inst.removeModifier(mod.id());
                    }
                }
            }
        }
    }

    public void applyAllModifiers() {
        for (SlotEntryReference entry : getAllEquipped()) {
            ItemStack stack = entry.stack();
            if (!stack.isEmpty()) {
                Accessory acc = AccessoryRegistry.getAccessoryOrDefault(stack);
                if (acc != null) {
                    applyAttributeModifiers(acc, stack, entry.reference());
                }
            }
        }
    }

    public void syncToClients() {
        if (!this.entity.level().isClientSide()) {
            AetherAccessoryAttachment attachment = getAttachment();
            if (attachment != null) {
                PacketDistributor.sendToPlayersTrackingEntityAndSelf(this.entity, new AetherAccessorySyncPacket(this.entity.getId(), attachment.getItems()));
            }
        }
    }

    private void loadFromAttachment() {
        AetherAccessoryAttachment attachment = getAttachment();
        if (attachment == null) return;
        this.isUpdating = true;
        try {
            setSlotFromAttachment("pendant", 0, attachment.getItem(AetherAccessoryAttachment.PENDANT_SLOT));
            setSlotFromAttachment("cape", 0, attachment.getItem(AetherAccessoryAttachment.CAPE_SLOT));
            setSlotFromAttachment("shield", 0, attachment.getItem(AetherAccessoryAttachment.SHIELD_SLOT));
            setSlotFromAttachment("ring", 0, attachment.getItem(AetherAccessoryAttachment.RING_SLOT_1));
            setSlotFromAttachment("ring", 1, attachment.getItem(AetherAccessoryAttachment.RING_SLOT_2));
            setSlotFromAttachment("gloves", 0, attachment.getItem(AetherAccessoryAttachment.GLOVES_SLOT));
            setSlotFromAttachment("accessory", 0, attachment.getItem(AetherAccessoryAttachment.MISC_SLOT_1));
            setSlotFromAttachment("accessory", 1, attachment.getItem(AetherAccessoryAttachment.MISC_SLOT_2));
        } finally {
            this.isUpdating = false;
        }
    }

    public void refreshFromAttachment() {
        loadFromAttachment();
    }

    private void setSlotFromAttachment(String slotName, int index, ItemStack stack) {
        AccessoriesContainer c = this.containers.get(slotName);
        if (c != null && index < c.getSize()) {
            c.getAccessories().setItem(index, stack.copy());
        }
    }

    private void setContainerSlot(String slotName, int index, ItemStack stack) {
        AccessoriesContainer c = this.containers.get(slotName);
        if (c != null && index < c.getSize()) {
            c.getAccessories().setItem(index, stack);
        }
    }

    private AetherAccessoryAttachment getAttachment() {
        if (this.entity != null) {
            try {
                return this.entity.getData(AetherDataAttachments.AETHER_ACCESSORIES);
            } catch (Exception ignored) {}
        }
        return null;
    }

    public static AccessoriesCapability get(LivingEntity entity) {
        return entity==null?null:entity.getData(AetherDataAttachments.ACCESSORY_RUNTIME);
    }
    public static void remove(LivingEntity entity) {
        if(entity!=null)entity.removeData(AetherDataAttachments.ACCESSORY_RUNTIME);
    }

    @Override
    public LivingEntity entity() {
        return this.entity;
    }

    @Override
    public Map<String, AccessoriesContainer> getContainers() {
        return this.containerView;
    }

    @Override
    public Collection<AccessoriesContainer> uniqueContainers() {
        return orderedContainers;
    }

    @Override
    public Pair<SlotReference, EquipAction> canEquipAccessory(ItemStack stack, boolean checkEmpty) {
        for (AccessoriesContainer container : this.orderedContainers) {
            SlotType st = container.slotType();
            if (st != null && st.isValid(stack)) {
                for (int i = 0; i < container.getSize(); i++) {
                    ItemStack inSlot = container.getAccessories().getItem(i);
                    if (!checkEmpty || inSlot.isEmpty()) {
                        final int slotIndex = i;
                        final String sName = container.getSlotName();
                        SlotReference ref = new SlotReferenceImpl(this.entity, sName, slotIndex,
                                () -> container.getAccessories().getItem(slotIndex),
                                s -> container.getAccessories().setItem(slotIndex, s));
                        return Pair.of(ref, new EquipAction(ref));
                    }
                }
            }
        }
        return null;
    }

    @Override
    public void reset(boolean clear) {
        if (clear) {
            for(var entry:getAllEquipped()){
                var accessory=AccessoryRegistry.getAccessoryOrDefault(entry.stack());
                if(accessory!=null){accessory.onUnequip(entry.stack(),entry.reference());removeAttributeModifiers(accessory,entry.stack(),entry.reference());}
            }
            this.isUpdating = true;
            try {
                for (AccessoriesContainer container : this.orderedContainers) {
                    for (int i = 0; i < container.getSize(); i++) {
                        container.getAccessories().setItem(i, ItemStack.EMPTY);
                    }
                }
                AetherAccessoryAttachment attachment = getAttachment();
                if (attachment != null) {
                    attachment.clear();
                }
            } finally {
                this.isUpdating = false;
            }
            syncToClients();
        }
    }
}
