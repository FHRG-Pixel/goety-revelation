package com.goetyrevelation.network;

import com.goetyrevelation.puzzle.PuzzleContext;
import com.goetyrevelation.puzzle.TheEndPuzzleItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 把当前世界的四个谜题物品与终末合成物同步到客户端。
 */
public record TheEndPuzzlePayload(ResourceLocation puzzle1, ResourceLocation puzzle2,
                                  ResourceLocation puzzle3, ResourceLocation puzzle4,
                                  ResourceLocation theEndCraft) implements CustomPacketPayload {

    public static final Type<TheEndPuzzlePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("goety_revelation", "the_end_puzzle"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TheEndPuzzlePayload> STREAM_CODEC =
            StreamCodec.of((buf, payload) -> {
                buf.writeResourceLocation(payload.puzzle1);
                buf.writeResourceLocation(payload.puzzle2);
                buf.writeResourceLocation(payload.puzzle3);
                buf.writeResourceLocation(payload.puzzle4);
                buf.writeResourceLocation(payload.theEndCraft);
            }, buf -> new TheEndPuzzlePayload(
                    buf.readResourceLocation(), buf.readResourceLocation(),
                    buf.readResourceLocation(), buf.readResourceLocation(),
                    buf.readResourceLocation()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TheEndPuzzlePayload payload, IPayloadContext context) {
        TheEndPuzzleItems.bake();
        PuzzleContext.set(item(payload.puzzle1), item(payload.puzzle2), item(payload.puzzle3),
                item(payload.puzzle4), item(payload.theEndCraft));
    }

    private static Item item(ResourceLocation id) {
        return id == null ? null : BuiltInRegistries.ITEM.get(id);
    }
}
