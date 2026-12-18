package com.king_tajin.winter_workers;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WorkerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    private static final ModConfigSpec.ConfigValue<List<? extends String>> NATURAL_GROUND_BLOCKS = BUILDER
            .comment("Blocks that snow layers can rest on without being cleared by workers.",
                    "Entries starting with # are block tags, for example #minecraft:dirt.")
            .translation("winter_workers.configuration.natural_ground_blocks")
            .defineListAllowEmpty(
                    "natural_ground_blocks",
                    List.of(
                            "#minecraft:dirt",
                            "#minecraft:sand",
                            "#minecraft:terracotta",
                            "#minecraft:base_stone_overworld",
                            "#minecraft:leaves",
                            "#minecraft:ice",
                            "minecraft:grass_block",
                            "minecraft:snow_block",
                            "minecraft:farmland",
                            "minecraft:dirt_path",
                            "minecraft:gravel",
                            "minecraft:clay"
                    ),
                    () -> "#minecraft:dirt",
                    WorkerConfig::isValidEntry
            );

    public static final ModConfigSpec SPEC = BUILDER.build();

    private record GroundRules(Set<Block> blocks, List<TagKey<Block>> tags) {
    }

    private static volatile GroundRules groundRules = new GroundRules(Set.of(), List.of());

    private static boolean isValidEntry(Object value) {
        return value instanceof String string && parseId(string) != null;
    }

    private static Identifier parseId(String entry) {
        return Identifier.tryParse(entry.startsWith("#") ? entry.substring(1) : entry);
    }

    public static void onConfigEvent(ModConfigEvent event) {
        if (event.getConfig().getSpec() != SPEC) {
            return;
        }

        Set<Block> blocks = new HashSet<>();
        List<TagKey<Block>> tags = new ArrayList<>();

        for (String entry : NATURAL_GROUND_BLOCKS.get()) {
            Identifier id = parseId(entry);

            if (id == null) {
                continue;
            }

            if (entry.startsWith("#")) {
                tags.add(TagKey.create(Registries.BLOCK, id));
            } else if (BuiltInRegistries.BLOCK.containsKey(id)) {
                blocks.add(BuiltInRegistries.BLOCK.getValue(id));
            }
        }

        groundRules = new GroundRules(Set.copyOf(blocks), List.copyOf(tags));
    }

    public static boolean isNaturalGround(BlockState state) {
        if (state.is(Blocks.SNOW)) {
            return true;
        }

        GroundRules rules = groundRules;

        if (rules.blocks.contains(state.getBlock())) {
            return true;
        }

        for (TagKey<Block> tag : rules.tags) {
            if (state.is(tag)) {
                return true;
            }
        }

        return false;
    }
}
