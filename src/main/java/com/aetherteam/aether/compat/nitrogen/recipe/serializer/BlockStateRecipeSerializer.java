package com.aetherteam.aether.compat.nitrogen.recipe.serializer;

import com.aetherteam.nitrogen.recipe.recipes.AbstractBlockStateRecipe;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class BlockStateRecipeSerializer<T extends AbstractBlockStateRecipe> {
    private final MapCodec<T> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, T> streamCodec;

    public BlockStateRecipeSerializer(AbstractBlockStateRecipe.Factory<T> factory) {
        this.codec = AbstractBlockStateRecipe.codec(factory);
        this.streamCodec = AbstractBlockStateRecipe.streamCodec(factory);
    }

    public MapCodec<T> codec() {
        return this.codec;
    }

    public StreamCodec<RegistryFriendlyByteBuf, T> streamCodec() {
        return this.streamCodec;
    }

    public void toNetwork(RegistryFriendlyByteBuf buffer, T recipe) {
        this.streamCodec.encode(buffer, recipe);
    }

    public T fromNetwork(RegistryFriendlyByteBuf buffer) {
        return this.streamCodec.decode(buffer);
    }

    public RecipeSerializer<T> create() {
        return new RecipeSerializer<>(this.codec, this.streamCodec);
    }
}
