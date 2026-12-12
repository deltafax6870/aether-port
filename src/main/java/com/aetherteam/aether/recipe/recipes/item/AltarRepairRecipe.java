package com.aetherteam.aether.recipe.recipes.item;

import com.aetherteam.aether.block.AetherBlocks;
import com.aetherteam.aether.recipe.book.AetherBookCategory;
import com.aetherteam.aether.recipe.AetherRecipeSerializers;
import com.aetherteam.aether.recipe.AetherRecipeTypes;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;

public class AltarRepairRecipe extends AbstractAetherCookingRecipe {
    public final Ingredient ingredient;

    public AltarRepairRecipe(String group, Ingredient ingredient, int repairTime) {
        super(group, AetherBookCategory.ENCHANTING_REPAIR, ingredient, new ItemStackTemplate(ingredient.items().findFirst().map(Holder::value).orElse(Items.AIR)), 0.0F, repairTime);
        this.ingredient = ingredient;
    }

    /**
     * @param inventory The crafting {@link SingleRecipeInput}.
     * @return The original {@link ItemStack} ingredient, because repairing always outputs the same item as the input.
     */
    @Override
    public ItemStack assemble(SingleRecipeInput inventory) {
        return this.ingredient.items().findFirst().map(Holder::value).map(ItemStack::new).orElse(ItemStack.EMPTY);
    }

    @Override
    protected Item furnaceIcon() {
        return AetherBlocks.ALTAR.get().asItem();
    }

    @Override
    public RecipeSerializer<AltarRepairRecipe> getSerializer() {
        return AetherRecipeSerializers.REPAIRING.get();
    }

    @Override
    public RecipeType<? extends AbstractCookingRecipe> getType() {
        return AetherRecipeTypes.ENCHANTING.get();
    }

    public static class Serializer {
        public static final MapCodec<AltarRepairRecipe> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
                Codec.STRING.optionalFieldOf("group", "").forGetter(AbstractCookingRecipe::group),
                Ingredient.CODEC.fieldOf("ingredient").forGetter(SingleItemRecipe::input),
                Codec.INT.fieldOf("repairTime").orElse(500).forGetter(AbstractCookingRecipe::cookingTime)
        ).apply(instance, AltarRepairRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, AltarRepairRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, AbstractCookingRecipe::group,
            Ingredient.CONTENTS_STREAM_CODEC, AbstractCookingRecipe::input,
            ByteBufCodecs.INT, AbstractCookingRecipe::cookingTime,
            AltarRepairRecipe::new
        );

        public static RecipeSerializer<AltarRepairRecipe> create() {
            return new RecipeSerializer<>(CODEC, STREAM_CODEC);
        }
    }
}
