package com.king_tajin.winter_workers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.fml.event.config.ModConfigEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<List<? extends String>> NATURAL_GROUND_BLOCKS = BUILDER
            .comment("Blocks that snow layers can rest on without being cleared by workers.")
            .defineListAllowEmpty(
                    "natural_ground_blocks",
                    List.of(
                            "minecraft:grass_block",
                            "minecraft:dirt",
                            "minecraft:coarse_dirt",
                            "minecraft:podzol",
                            "minecraft:mycelium",
                            "minecraft:rooted_dirt",
                            "minecraft:dirt_path",
                            "minecraft:farmland",
                            "minecraft:mud",
                            "minecraft:moss_block"
                    ),
                    () -> "minecraft:dirt",
                    WorkerConfig::isValidBlockId
            );

    public static final ModConfigSpec SPEC = BUILDER.build();

    private static volatile Set<Block> naturalGround = Set.of();

    private static boolean isValidBlockId(Object value) {
        return value instanceof String string && Identifier.tryParse(string) != null;
    }

    public static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        Set<Block> resolved = new HashSet<>();

        for (String entry : NATURAL_GROUND_BLOCKS.get()) {
            Identifier id = Identifier.tryParse(entry);

            if (id != null && BuiltInRegistries.BLOCK.containsKey(id)) {
                resolved.add(BuiltInRegistries.BLOCK.getValue(id));
            }
        }

        naturalGround = Set.copyOf(resolved);
    }

    public static boolean isNaturalGround(BlockState state) {
        return naturalGround.contains(state.getBlock());
    }
}
