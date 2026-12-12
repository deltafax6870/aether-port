package com.aetherteam.aether.api.registers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public record MoaType(Holder<Item> eggItem, int maxJumps, float speed, int spawnChance, Identifier moaTexture, Identifier saddleTexture, Optional<Identifier> jumpsTexture) {
    public MoaType(ItemStack egg, int maxJumps, float speed, int spawnChance, Identifier moaTexture, Identifier saddleTexture, Optional<Identifier> jumpsTexture) {
        this(egg.typeHolder(), maxJumps, speed, spawnChance, moaTexture, saddleTexture, jumpsTexture);
    }

    public ItemStack egg() {
        return new ItemStack(this.eggItem);
    }

    private static final Codec<Holder<Item>> EGG_CODEC = Codec.lazyInitialized(() ->
        Codec.either(
            BuiltInRegistries.ITEM.holderByNameCodec(),
            RecordCodecBuilder.<Holder<Item>>create(in -> in.group(
                BuiltInRegistries.ITEM.holderByNameCodec().fieldOf("id").forGetter(h -> h)
            ).apply(in, h -> h))
        ).xmap(
            either -> either.map(h -> h, h -> h),
            com.mojang.datafixers.util.Either::left
        )
    );

    public static final Codec<MoaType> CODEC =
        RecordCodecBuilder.create(in -> in.group(
            EGG_CODEC.fieldOf("egg").forGetter(MoaType::eggItem),
            Codec.INT.fieldOf("max_jumps").forGetter(MoaType::maxJumps),
            Codec.FLOAT.fieldOf("speed").forGetter(MoaType::speed),
            Codec.INT.fieldOf("spawn_chance").forGetter(MoaType::spawnChance),
            Identifier.CODEC.fieldOf("moa_texture").forGetter(MoaType::moaTexture),
            Identifier.CODEC.fieldOf("saddle_texture").forGetter(MoaType::saddleTexture),
            Identifier.CODEC.optionalFieldOf("jumps_texture").forGetter(MoaType::jumpsTexture)
        ).apply(in, MoaType::new));
}
