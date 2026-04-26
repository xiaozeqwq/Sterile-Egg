package com.xiaoze_qwq_.sterile.egg.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.recipe.Ingredient;
import net.minecraft.recipe.RecipeSerializer;
import net.minecraft.util.Identifier;
import net.minecraft.util.dynamic.Codecs;

public class SterilizingRecipeSerializer implements RecipeSerializer<SterilizingRecipeImpl> {
    // JSON 反序列化：增加 time 字段，默认为 20 tick
    public static final MapCodec<SterilizingRecipeImpl> CODEC = RecordCodecBuilder.mapCodec(instance ->
        instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(SterilizingRecipeImpl::getId),
            Ingredient.DISALLOW_EMPTY_CODEC.fieldOf("input").forGetter(SterilizingRecipeImpl::getInput),
            ItemStack.CODEC.fieldOf("output").forGetter(SterilizingRecipeImpl::getOutput),
            Codecs.POSITIVE_INT.optionalFieldOf("time", 20).forGetter(SterilizingRecipeImpl::getTime)
        ).apply(instance, SterilizingRecipeImpl::new)
    );

    // 网络同步
    public static final PacketCodec<RegistryByteBuf, SterilizingRecipeImpl> PACKET_CODEC = PacketCodec.of(
        (value, buf) -> {
            buf.writeIdentifier(value.getId());
            Ingredient.PACKET_CODEC.encode(buf, value.getInput());
            ItemStack.PACKET_CODEC.encode(buf, value.getOutput());
            buf.writeInt(value.getTime());
        },
        buf -> {
            Identifier id = buf.readIdentifier();
            Ingredient input = Ingredient.PACKET_CODEC.decode(buf);
            ItemStack output = ItemStack.PACKET_CODEC.decode(buf);
            int time = buf.readInt();
            return new SterilizingRecipeImpl(id, input, output, time);
        }
    );

    @Override
    public MapCodec<SterilizingRecipeImpl> codec() {
        return CODEC;
    }

    @Override
    public PacketCodec<RegistryByteBuf, SterilizingRecipeImpl> packetCodec() {
        return PACKET_CODEC;
    }
}