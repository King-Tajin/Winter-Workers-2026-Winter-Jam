package com.king_tajin.winter_workers;

import com.mojang.serialization.Codec;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, WinterWorkers.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Boolean>> WORKER = ATTACHMENT_TYPES.register("worker", () -> AttachmentType.builder(() -> false)
            .serialize(Codec.BOOL.fieldOf("worker"))
            .sync(ByteBufCodecs.BOOL)
            .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<ItemStack>> STATUE_TOOL = ATTACHMENT_TYPES.register("statue_tool", () -> AttachmentType.builder(() -> ItemStack.EMPTY)
            .serialize(ItemStack.OPTIONAL_CODEC.fieldOf("statue_tool"))
            .sync(ItemStack.OPTIONAL_STREAM_CODEC)
            .build());
}
