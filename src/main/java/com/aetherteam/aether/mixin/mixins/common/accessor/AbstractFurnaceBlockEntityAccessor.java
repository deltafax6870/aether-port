package com.aetherteam.aether.mixin.mixins.common.accessor;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(AbstractFurnaceBlockEntity.class)
public interface AbstractFurnaceBlockEntityAccessor {
    @Accessor("quickCheck")
    RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> aether$getQuickCheck();

    @Invoker
    static boolean callCanBurn(NonNullList<ItemStack> stacks, int stackSize, ItemStack resultStack) {
        throw new AssertionError();
    }

    @Accessor("litTimeRemaining")
    int aether$getLitTime();

    @Accessor("litTimeRemaining")
    void aether$setLitTime(int litTime);

    @Accessor("litTotalTime")
    void aether$setLitDuration(int litDuration);

    @Accessor("cookingTimer")
    int aether$getCookingProgress();

    @Accessor("cookingTimer")
    void aether$setCookingProgress(int cookingProgress);

    @Accessor("cookingTotalTime")
    int aether$getCookingTotalTime();

    @Accessor("cookingTotalTime")
    void aether$setCookingTotalTime(int cookingTotalTime);

    @Invoker
    static int callGetTotalCookTime(ServerLevel level, AbstractFurnaceBlockEntity blockEntity) {
        throw new AssertionError();
    }

    @Accessor("items")
    NonNullList<ItemStack> aether$getItems();

    @Invoker
    int callGetBurnDuration(FuelValues fuelValues, ItemStack fuel);
}
