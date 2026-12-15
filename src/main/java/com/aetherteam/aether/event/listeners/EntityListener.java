package com.aetherteam.aether.event.listeners;

import com.aetherteam.aether.Aether;
import com.aetherteam.aether.attachment.AetherAccessoryAttachment;
import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.event.hooks.EntityHooks;
import com.aetherteam.aether.network.packet.clientbound.AetherAccessorySyncPacket;
import com.aetherteam.aether.compat.accessories.api.AccessoriesAPI;
import com.aetherteam.aether.compat.accessories.api.AccessoriesCapability;
import com.aetherteam.aether.compat.accessories.api.Accessory;
import com.aetherteam.aether.compat.accessories.api.AccessoryRegistry;
import com.aetherteam.aether.compat.accessories.api.AetherAccessoryCapabilityHolder;
import com.aetherteam.aether.compat.accessories.api.events.OnDeathCallback;
import com.aetherteam.aether.compat.accessories.api.slot.SlotEntryReference;
import com.aetherteam.aether.compat.util.TriState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class EntityListener {
    /**
     * @see Aether#eventSetup(IEventBus)
     */
    public static void listen(IEventBus bus) {
        bus.addListener(EntityListener::onEntityJoin);
        bus.addListener(EntityListener::onMountEntity);
        bus.addListener(EntityListener::onRiderTick);
        bus.addListener(EntityListener::onPlayerTick);
        bus.addListener(EntityListener::onPlayerClone);
        bus.addListener(EntityListener::onPlayerLoggedIn);
        bus.addListener(EntityListener::onPlayerLoggedOut);
        bus.addListener(EntityListener::onStartTracking);
        bus.addListener(EntityListener::onInteractWithEntity);
        bus.addListener(EntityListener::onProjectileHitEntity);
        bus.addListener(EntityListener::onShieldBlock);
        bus.addListener(EntityListener::onLightningStrike);
        bus.addListener(EntityListener::onPlayerDrops);
        bus.addListener(EntityListener::onDropExperience);
        bus.addListener(EntityListener::onEffectApply);
        bus.addListener(EntityListener::onEntitySplit);
        bus.addListener(EntityListener::onLoadPlayerFile);

        OnDeathCallback.EVENT.register((currentState, entity, capability, damageSource, droppedStacks) -> {
            List<ItemStack> droppedStacksCopy = new ArrayList<>(droppedStacks);
            boolean recentlyHit = entity.hurtMarked;
            int looting = EnchantmentHelper.getEnchantmentLevel(entity.level().registryAccess().holderOrThrow(Enchantments.LOOTING), entity);
            droppedStacks.clear();
            droppedStacks.addAll(EntityHooks.handleEntityAccessoryDrops(entity, droppedStacksCopy, recentlyHit, looting));
            return TriState.DEFAULT;
        });
    }

    /**
     * @see EntityHooks#addGoals(Entity)
     * @see EntityHooks#canMobSpawnWithAccessories(Entity)
     */
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Entity entity = event.getEntity();
        EntityHooks.addGoals(entity);
    }

    /**
     * @see EntityHooks#dismountPrevention(Entity, Entity, boolean)
     */
    public static void onMountEntity(EntityMountEvent event) {
        Entity riderEntity = event.getEntityMounting();
        Entity mountEntity = event.getEntityBeingMounted();
        boolean isDismounting = event.isDismounting();
        if (EntityHooks.dismountPrevention(riderEntity, mountEntity, isDismounting)) {
            event.setCanceled(true);
        } else {
            EntityHooks.trackMount(mountEntity, isDismounting);
        }
    }

    /**
     * @see EntityHooks#launchMount(Player)
     */
    public static void onRiderTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        EntityHooks.launchMount(player);
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap != null) {
            for (SlotEntryReference entry : cap.getAllEquipped()) {
                ItemStack stack = entry.stack();
                if (!stack.isEmpty()) {
                    Accessory acc = AccessoryRegistry.getAccessoryOrDefault(stack);
                    if (acc != null) {
                        acc.tick(stack, entry.reference());
                    }
                }
            }
        }
    }

    public static void onPlayerClone(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        Player newPlayer = event.getEntity();
        if (original.hasData(AetherDataAttachments.AETHER_ACCESSORIES)) {
            AetherAccessoryAttachment oldAtt = original.getData(AetherDataAttachments.AETHER_ACCESSORIES);
            AetherAccessoryAttachment newAtt = newPlayer.getData(AetherDataAttachments.AETHER_ACCESSORIES);
            boolean keepInventory = original.level() instanceof ServerLevel sl && sl.getGameRules().get(GameRules.KEEP_INVENTORY);
            if (!event.isWasDeath() || keepInventory) {
                newAtt.copyFrom(oldAtt);
            }
        }
        AccessoriesCapability cap = AccessoriesCapability.get(newPlayer);
        if (cap instanceof AetherAccessoryCapabilityHolder holder) {
            holder.refreshFromAttachment();
            holder.applyAllModifiers();
            holder.syncToClients();
        }
    }

    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        AccessoriesCapability cap = AccessoriesCapability.get(player);
        if (cap instanceof AetherAccessoryCapabilityHolder holder) {
            holder.refreshFromAttachment();
            holder.applyAllModifiers();
            holder.syncToClients();
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        AetherAccessoryCapabilityHolder.remove(event.getEntity());
    }

    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof Player trackedPlayer && event.getEntity() instanceof ServerPlayer trackingPlayer) {
            if (trackedPlayer.hasData(AetherDataAttachments.AETHER_ACCESSORIES)) {
                AetherAccessoryAttachment attachment = trackedPlayer.getData(AetherDataAttachments.AETHER_ACCESSORIES);
                PacketDistributor.sendToPlayer(trackingPlayer, new AetherAccessorySyncPacket(trackedPlayer.getId(), attachment.getItems()));
            }
        }
    }

    /**
     * @see EntityHooks#skyrootBucketMilking(Entity, Player, InteractionHand)
     * @see EntityHooks#pickupBucketable(Entity, Player, InteractionHand)
     * @see EntityHooks#interactWithArmorStand(Entity, Player, ItemStack, Vec3, InteractionHand)
     */
    public static void onInteractWithEntity(PlayerInteractEvent.EntityInteractSpecific event) {
        Entity targetEntity = event.getTarget();
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();
        Vec3 position = event.getLocalPos();
        InteractionHand interactionHand = event.getHand();
        EntityHooks.skyrootBucketMilking(targetEntity, player, interactionHand);
        Optional<InteractionResult> result = EntityHooks.pickupBucketable(targetEntity, player, interactionHand);
        if (result.isEmpty()) {
            result = EntityHooks.interactWithArmorStand(targetEntity, player, itemStack, position, interactionHand);
        }
        result.ifPresent(event::setCancellationResult);
        event.setCanceled(result.isPresent());
    }

    /**
     * @see EntityHooks#preventEntityHooked(Entity, HitResult)
     */
    public static void onProjectileHitEntity(ProjectileImpactEvent event) {
        Entity projectileEntity = event.getEntity();
        HitResult rayTraceResult = event.getRayTraceResult();
        if (EntityHooks.preventEntityHooked(projectileEntity, rayTraceResult)) event.setCanceled(true);
    }

    /**
     * @see EntityHooks#preventSliderShieldBlock(DamageSource)
     */
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (EntityHooks.preventSliderShieldBlock(event.getDamageSource())) {
            event.setBlocked(false);
            event.setBlockedDamage(0.0F);
        }
    }

    /**
     * @see EntityHooks#lightningHitKeys(Entity)
     */
    public static void onLightningStrike(EntityStruckByLightningEvent event) {
        Entity entity = event.getEntity();
        LightningBolt lightningBolt = event.getLightning();
        if (EntityHooks.lightningHitKeys(entity) || EntityHooks.thunderCrystalHitItems(entity, lightningBolt)) {
            event.setCanceled(true);
        }
    }

    /**
     * @see EntityHooks#trackDrops(LivingEntity, Collection)
     */
    public static void onPlayerDrops(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        Collection<ItemEntity> itemDrops = event.getDrops();
        EntityHooks.trackDrops(entity, itemDrops);

        if (entity instanceof Player player && !player.level().isClientSide() && player.level() instanceof ServerLevel serverLevel) {
            boolean keepInventory = serverLevel.getGameRules().get(GameRules.KEEP_INVENTORY);
            if (!keepInventory && player.hasData(AetherDataAttachments.AETHER_ACCESSORIES)) {
                AetherAccessoryAttachment attachment = player.getData(AetherDataAttachments.AETHER_ACCESSORIES);
                for (int i = 0; i < AetherAccessoryAttachment.SIZE; i++) {
                    ItemStack stack = attachment.getItem(i);
                    if (!stack.isEmpty()) {
                        ItemEntity itemEntity = new ItemEntity(player.level(), player.getX(), player.getY() + 0.5, player.getZ(), stack.copy());
                        itemEntity.setDefaultPickUpDelay();
                        itemDrops.add(itemEntity);
                        attachment.setItem(i, ItemStack.EMPTY);
                    }
                }
                AccessoriesCapability cap = AccessoriesCapability.get(player);
                if (cap instanceof AetherAccessoryCapabilityHolder holder) {
                    holder.reset(true);
                }
            }
        }
    }

    /**
     * @see EntityHooks#modifyExperience(LivingEntity, int)
     */
    public static void onDropExperience(LivingExperienceDropEvent event) {
        LivingEntity livingEntity = event.getEntity();
        int experience = event.getDroppedExperience();
        int newExperience = EntityHooks.modifyExperience(livingEntity, experience);
        event.setDroppedExperience(newExperience);
    }

    /**
     * @see EntityHooks#preventInebriation(LivingEntity, MobEffectInstance)
     */
    public static void onEffectApply(MobEffectEvent.Applicable event) {
        LivingEntity livingEntity = event.getEntity();
        MobEffectInstance effectInstance = event.getEffectInstance();
        if (EntityHooks.preventInebriation(livingEntity, effectInstance)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    /**
     * @see EntityHooks#preventSplit(Mob)
     */
    public static void onEntitySplit(MobSplitEvent event) {
        Mob mob = event.getParent();
        if (EntityHooks.preventSplit(mob)) {
            event.setCanceled(true);
        }
    }

    public static void onLoadPlayerFile(PlayerEvent.LoadFromFile event) {
        // Curios to Accessories migration from 1.20 - no-op in 26.1
    }
}
