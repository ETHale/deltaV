package com.deltav.deltavmod.recipe.crusher;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;

// Output record that combines an ItemStackTemplate with its % chance - float between 0 and 1
// We need a map codec and stream codec for the custom record
public record CrusherOutput(ItemStackTemplate item, float chance) {

    public static final MapCodec<CrusherOutput> CODEC =
        RecordCodecBuilder.mapCodec(instance -> instance.group(
            ItemStackTemplate.CODEC.fieldOf("item")
                .forGetter(CrusherOutput::item),
            Codec.floatRange(0.0F, 1.0F).fieldOf("chance")
                .forGetter(CrusherOutput::chance)
        ).apply(instance, CrusherOutput::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrusherOutput> STREAM_CODEC =
        StreamCodec.composite(
            ItemStackTemplate.STREAM_CODEC, CrusherOutput::item,
            ByteBufCodecs.FLOAT, CrusherOutput::chance,
            CrusherOutput::new
        );
}
