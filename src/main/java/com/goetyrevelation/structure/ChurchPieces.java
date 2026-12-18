package com.goetyrevelation.structure;

import com.Polarice3.Goety.common.blocks.ModBlocks;
import com.Polarice3.Goety.common.blocks.entities.LoftyChestBlockEntity;
import com.Polarice3.Goety.common.items.ModItems;
import com.goetyrevelation.GoetyRevelation;
import com.goetyrevelation.mixin.DecoratedPotBlockEntityAccessor;
import com.goetyrevelation.structure.protection.ChurchGenerationProtection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePieceAccessor;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.NotNull;

public class ChurchPieces {

    public static void addPieces(StructureTemplateManager manager, BlockPos origin, Rotation rotation,
                                 StructurePieceAccessor pieces, RandomSource random) {
        for (int x = 0; x < ChurchLayout.WIDTH; x += ChurchLayout.SLICE) {
            for (int z = 0; z < ChurchLayout.DEPTH; z += ChurchLayout.SLICE) {
                ResourceLocation template = ResourceLocation.fromNamespaceAndPath(GoetyRevelation.DATA_NAMESPACE,
                        "church/slice_" + x / ChurchLayout.SLICE + "_" + z / ChurchLayout.SLICE);
                BlockPos offset = new BlockPos(ChurchLayout.MIN_X + x, 0, ChurchLayout.MIN_Z + z).rotate(rotation);
                pieces.addPiece(new ChurchPiece(manager, template, origin.offset(offset), rotation));
            }
        }
    }

    public static class ChurchPiece extends TemplateStructurePiece {

        private final ResourceLocation templateId;
        private final Set<Long> processedPositions = new HashSet<>();
        private final Set<String> processedEntities = new HashSet<>();

        public ChurchPiece(StructureTemplateManager manager, ResourceLocation template, BlockPos startPos, Rotation rotation) {
            super(ModStructurePieceTypes.CHURCH.get(), 0, manager, template, template.toString(),
                    makeSettings(rotation), startPos);
            this.templateId = template;
            this.protectProcessedBlocks();
        }

        public ChurchPiece(StructureTemplateManager manager, CompoundTag tag) {
            super(ModStructurePieceTypes.CHURCH.get(), tag, manager,
                    location -> makeSettings(parseRotation(tag.getString("Rot"))));
            this.templateId = this.makeTemplateLocation();
            for (Tag entity : tag.getList("ChurchProcessedEntities", Tag.TAG_STRING)) {
                this.processedEntities.add(entity.getAsString());
            }
            for (long position : tag.getLongArray("ChurchProcessedPositions")) {
                this.processedPositions.add(position);
            }
            this.protectProcessedBlocks();
        }

        /** 非法旋转名回退 NONE，避免损坏存档导致结构加载抛异常。 */
        private static Rotation parseRotation(String name) {
            for (Rotation rotation : Rotation.values()) {
                if (rotation.name().equals(name)) {
                    return rotation;
                }
            }
            return Rotation.NONE;
        }

        private static StructurePlaceSettings makeSettings(Rotation rotation) {
            return new StructurePlaceSettings()
                    .setRotation(rotation)
                    .setMirror(Mirror.NONE)
                    .addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
        }

        private long processedKey(BlockPos position) {
            return position.subtract(this.templatePosition).asLong();
        }

        /** 原作 isLegacyTemplate：仅旧版 church_1..church_8 命中。 */
        private boolean isLegacyTemplate() {
            return this.templateId.getPath().matches("church/church_[1-8]");
        }

        /** 1.20.1 原作者自定义聊天颜色，1.21.1 无对应内容，降级为等效十六进制色。 */
        private static final java.util.Map<String, String> COLOR_FIX = java.util.Map.of(
                "apollyon", "#8B0000",
                "gr_eden", "#55FF55",
                "gr_spider", "#8B4513");

        /** 反制药水已移植到本模组，其余缺失药水降级为原版最接近的效果。 */
        private static final java.util.Map<String, String> POTION_FIX = java.util.Map.of(
                "revelationfix:counterspell", "goety_revelation:counterspell",
                "revelationfix:long_counterspell", "goety_revelation:long_counterspell",
                "revelationfix:strong_counterspell", "goety_revelation:strong_counterspell",
                "revelationfix:frost", "minecraft:slowness",
                "revelationfix:frost_provenance", "minecraft:slowness");

        /**
         * 模板中残留的 1.20.1 物品组件（自定义颜色、自定义药水、旧版属性）在 1.21.1 会整栈失效，
         * 这里在放置时做一次等价降级，避免方块实体物品被丢弃。
         */
        private static CompoundTag sanitizeItemData(CompoundTag tag) {
            if (tag == null) {
                return null;
            }
            CompoundTag copy = tag.copy();
            sanitizeNode(copy);
            return copy;
        }

        private static void sanitizeNode(CompoundTag node) {
            if (node.contains("id", Tag.TAG_STRING)
                    && (node.contains("count", Tag.TAG_INT) || node.contains("Count", Tag.TAG_BYTE))) {
                fixComponents(node.getCompound("components"));
            }
            if (node.contains("attributes", Tag.TAG_LIST)) {
                ListTag attributes = node.getList("attributes", Tag.TAG_COMPOUND);
                ListTag kept = new ListTag();
                for (Tag entry : attributes) {
                    if (entry instanceof CompoundTag attribute) {
                        ResourceLocation id = ResourceLocation.tryParse(attribute.getString("Name"));
                        if (id != null && BuiltInRegistries.ATTRIBUTE.containsKey(id)) {
                            kept.add(attribute);
                        }
                    }
                }
                node.put("attributes", kept);
            }
            for (String key : node.getAllKeys()) {
                Tag child = node.get(key);
                if (child instanceof CompoundTag compound) {
                    sanitizeNode(compound);
                } else if (child instanceof ListTag list) {
                    for (Tag element : list) {
                        if (element instanceof CompoundTag compound) {
                            sanitizeNode(compound);
                        }
                    }
                }
            }
        }

        private static void fixComponents(CompoundTag components) {
            if (components.isEmpty()) {
                return;
            }
            for (String key : List.copyOf(components.getAllKeys())) {
                Tag value = components.get(key);
                if ("minecraft:custom_name".equals(key) && value instanceof StringTag name) {
                    components.putString(key, fixColors(name.getAsString()));
                } else if ("minecraft:lore".equals(key) && value instanceof ListTag lore) {
                    for (int i = 0; i < lore.size(); i++) {
                        if (lore.get(i) instanceof StringTag line) {
                            lore.set(i, StringTag.valueOf(fixColors(line.getAsString())));
                        }
                    }
                } else if ("minecraft:potion_contents".equals(key) && value instanceof CompoundTag potion) {
                    String id = potion.getString("potion");
                    String replacement = POTION_FIX.get(id);
                    if (replacement != null) {
                        potion.putString("potion", replacement);
                    }
                } else if ("minecraft:attribute_modifiers".equals(key) && value instanceof CompoundTag modifiers
                        && modifiers.contains("modifiers", Tag.TAG_LIST)) {
                    ListTag list = modifiers.getList("modifiers", Tag.TAG_COMPOUND);
                    ListTag kept = new ListTag();
                    for (Tag entry : list) {
                        if (entry instanceof CompoundTag modifier) {
                            ResourceLocation attribute = ResourceLocation.tryParse(modifier.getString("type"));
                            if (attribute != null && BuiltInRegistries.ATTRIBUTE.containsKey(attribute)) {
                                kept.add(modifier);
                            }
                        }
                    }
                    modifiers.put("modifiers", kept);
                }
            }
        }

        private static String fixColors(String text) {
            if (text == null || text.isEmpty()) {
                return text;
            }
            String fixed = text;
            for (java.util.Map.Entry<String, String> entry : COLOR_FIX.entrySet()) {
                fixed = fixed.replace("\"color\":\"" + entry.getKey() + "\"", "\"color\":\"" + entry.getValue() + "\"");
            }
            return fixed;
        }

        private static boolean hasContainerData(CompoundTag tag) {
            return tag != null && (tag.contains("LootTable")
                    || tag.contains("LootTableSeed")
                    || !tag.getList("Items", Tag.TAG_COMPOUND).isEmpty());
        }

        /**
         * 原作 {@code prepareContainer}：模板自带容器数据或该位置已存容器数据时保留原状，
         * 否则标记容器已变更，交给调用方写入战利品表。
         */
        private boolean prepareContainer(StructureTemplate.StructureBlockInfo info,
                                         RandomizableContainerBlockEntity container, WorldGenLevel level) {
            if (hasContainerData(info.nbt())
                    || hasContainerData(container.saveWithFullMetadata(level.registryAccess()))) {
                return false;
            }
            container.setChanged();
            return true;
        }

        private void protectProcessedBlocks() {
            this.placeSettings.addProcessor(new BlockIgnoreProcessor(List.of()) {
                @Override
                public StructureTemplate.StructureEntityInfo processEntity(LevelReader level, BlockPos origin,
                                                                            StructureTemplate.StructureEntityInfo original,
                                                                            StructureTemplate.StructureEntityInfo current,
                                                                            StructurePlaceSettings settings,
                                                                            StructureTemplate template) {
                    BoundingBox bounds = settings.getBoundingBox();
                    if (bounds == null || !bounds.isInside(BlockPos.containing(current.pos))) {
                        return null;
                    }
                    CompoundTag tag = current.nbt.copy();
                    String key = tag.contains("ChurchEntityIndex", Tag.TAG_INT)
                            ? "index:" + tag.getInt("ChurchEntityIndex")
                            : (tag.hasUUID("UUID") ? "uuid:" + tag.getUUID("UUID") : null);
                    if (key != null && !processedEntities.add(key)) {
                        return null;
                    }
                    tag.remove("ChurchEntityIndex");
                    if (tag.contains("TileX") && tag.contains("TileY") && tag.contains("TileZ")) {
                        BlockPos anchor = current.blockPos;
                        tag.putInt("TileX", anchor.getX());
                        tag.putInt("TileY", anchor.getY());
                        tag.putInt("TileZ", anchor.getZ());
                    }
                    sanitizeNode(tag);
                    return new StructureTemplate.StructureEntityInfo(current.pos, current.blockPos, tag);
                }

                @Override
                public StructureTemplate.StructureBlockInfo process(LevelReader level, BlockPos position, BlockPos pivot,
                                                                    StructureTemplate.StructureBlockInfo original,
                                                                    StructureTemplate.StructureBlockInfo current,
                                                                    StructurePlaceSettings settings,
                                                                    StructureTemplate template) {
                    BoundingBox bounds = settings.getBoundingBox();
                    if (bounds == null || !bounds.isInside(current.pos())) {
                        return null;
                    }
                    long key = processedKey(current.pos());
                    if (processedPositions.contains(key)) {
                        return null;
                    }
                    if (current.state().is(Blocks.BARREL) || current.state().is(Blocks.CHEST)
                            || current.state().is(ModBlocks.LOFTY_CHEST.get()) || current.state().is(Blocks.DECORATED_POT)) {
                        BlockEntity existing = level.getBlockEntity(current.pos());
                        if (existing instanceof RandomizableContainerBlockEntity container
                                && hasContainerData(container.saveWithFullMetadata(level.registryAccess()))) {
                            processedPositions.add(key);
                            return null;
                        }
                    }
                    return new StructureTemplate.StructureBlockInfo(current.pos(), current.state(),
                            sanitizeItemData(current.nbt()));
                }
            });
        }

        @Override
        protected void addAdditionalSaveData(@NotNull StructurePieceSerializationContext context, @NotNull CompoundTag tag) {
            tag.putString("Rot", this.placeSettings.getRotation().name());
            super.addAdditionalSaveData(context, tag);
            tag.putLongArray("ChurchProcessedPositions",
                    this.processedPositions.stream().mapToLong(Long::longValue).sorted().toArray());
            ListTag entities = new ListTag();
            this.processedEntities.stream().sorted().forEach(key -> entities.add(StringTag.valueOf(key)));
            tag.put("ChurchProcessedEntities", entities);
        }

        @Override
        protected void handleDataMarker(@NotNull String marker, @NotNull BlockPos position,
                                        @NotNull ServerLevelAccessor level, @NotNull RandomSource random,
                                        @NotNull BoundingBox bounds) {
        }

        @Override
        public void postProcess(@NotNull WorldGenLevel level, @NotNull StructureManager structureManager,
                                @NotNull ChunkGenerator generator, @NotNull RandomSource random,
                                @NotNull BoundingBox bounds, @NotNull ChunkPos chunkPos, @NotNull BlockPos position) {
            try (ChurchGenerationProtection.Scope ignored =
                         ChurchGenerationProtection.allowChurchWrites(level)) {
                super.postProcess(level, structureManager, generator, random, bounds, chunkPos, position);
                this.placeChurchLoot(level, random, bounds);
                this.placeChurchPots(level, random, bounds);
            }
        }

        /**
         * 装饰陶罐随机纹饰：与原作一致，仅旧版 church_1..church_8 模板随机纹饰；
         * 切片模板保留 NBT 中自带的纹饰（原作对切片模板从不随机）。
         */
        private void placeChurchPots(WorldGenLevel level, RandomSource random, BoundingBox bounds) {
            for (StructureTemplate.StructureBlockInfo info
                    : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.DECORATED_POT)) {
                BlockPos pos = info.pos();
                if (!bounds.isInside(pos) || this.processedPositions.contains(this.processedKey(pos))) {
                    continue;
                }
                this.processedPositions.add(this.processedKey(pos));
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!(blockEntity instanceof DecoratedPotBlockEntity pot)) {
                    continue;
                }
                if (!this.isLegacyTemplate()) {
                    continue;
                }
                CompoundTag nbt = info.nbt();
                if (nbt != null && !PotDecorations.load(nbt).equals(PotDecorations.EMPTY)) {
                    continue;
                }
                Item[] items = createDecoratedPotItems(random);
                ((DecoratedPotBlockEntityAccessor) pot).setDecorations(
                        new PotDecorations(items[0], items[1], items[2], items[3]));
                pot.setChanged();
                GoetyRevelation.LOGGER.debug("Decorated church pot at {}", pos);
            }
        }

        /**
         * 原作 {@code createDecoratedPotItems}：4 个纹饰槽各随机，
         * 1/6 为核心（4 选 1），其余各 1/6 依次为下界合金碎片、石英、金锭、蜘蛛卵、附魔金苹果。
         */
        private static Item[] createDecoratedPotItems(RandomSource random) {
            Item[] cores = {
                    ModItems.ANIMATION_CORE.get(), ModItems.HUNGER_CORE.get(),
                    ModItems.MYSTIC_CORE.get(), ModItems.WIND_CORE.get()
            };
            Item[] result = new Item[4];
            for (int i = 0; i < 4; i++) {
                int index = random.nextInt(6);
                result[i] = index == 0
                        ? cores[random.nextInt(cores.length)]
                        : (index == 1 ? Items.NETHERITE_SCRAP
                        : (index == 2 ? Items.QUARTZ
                        : (index == 3 ? Items.GOLD_INGOT
                        : (index == 4 ? ModItems.SPIDER_EGG.get() : Items.ENCHANTED_GOLDEN_APPLE))));
            }
            return result;
        }

        private void placeChurchLoot(WorldGenLevel level, RandomSource random, BoundingBox bounds) {
            for (StructureTemplate.StructureBlockInfo info
                    : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.BARREL)) {
                BlockPos pos = info.pos();
                if (!bounds.isInside(pos) || this.processedPositions.contains(this.processedKey(pos))) {
                    continue;
                }
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!(blockEntity instanceof BarrelBlockEntity barrel)) {
                    continue;
                }
                this.processedPositions.add(this.processedKey(pos));
                if (!prepareContainer(info, barrel, level)) {
                    continue;
                }
                if (ChurchLayout.isFoodBarrel(this.templateId, pos, this.templatePosition, this.placeSettings.getRotation())) {
                    barrel.setLootTable(random.nextBoolean()
                            ? RevelationLootTables.CHURCH_FOOD
                            : RevelationLootTables.CHURCH_FOOD_2, random.nextLong());
                    continue;
                }
                if (pos.getY() < 128) {
                    barrel.setLootTable(RevelationLootTables.CHURCH_MATERIALS, random.nextLong());
                    continue;
                }
                int roll = random.nextInt(4);
                ResourceKey<LootTable> table = roll < 2
                        ? RevelationLootTables.CHURCH_BASTION_BRIDGE
                        : (roll == 2
                        ? RevelationLootTables.CHURCH_BASTION_OTHER
                        : RevelationLootTables.CHURCH_BASTION_TREASURE);
                barrel.setLootTable(table, random.nextLong());
            }

            for (StructureTemplate.StructureBlockInfo info
                    : this.template.filterBlocks(this.templatePosition, this.placeSettings, Blocks.CHEST)) {
                BlockPos pos = info.pos();
                if (!bounds.isInside(pos) || this.processedPositions.contains(this.processedKey(pos))) {
                    continue;
                }
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!(blockEntity instanceof ChestBlockEntity chest)) {
                    continue;
                }
                this.processedPositions.add(this.processedKey(pos));
                if (!prepareContainer(info, chest, level)) {
                    continue;
                }
                if (pos.getY() < 128) {
                    chest.setLootTable(random.nextBoolean()
                            ? RevelationLootTables.CHURCH_BASTION_TREASURE
                            : RevelationLootTables.CHURCH_ANCIENT_CITY, random.nextLong());
                } else {
                    chest.setLootTable(RevelationLootTables.CHURCH_NETHER_BRIDGE, random.nextLong());
                }
            }

            for (StructureTemplate.StructureBlockInfo info
                    : this.template.filterBlocks(this.templatePosition, this.placeSettings, ModBlocks.LOFTY_CHEST.get())) {
                BlockPos pos = info.pos();
                if (!bounds.isInside(pos) || this.processedPositions.contains(this.processedKey(pos))) {
                    continue;
                }
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (!(blockEntity instanceof LoftyChestBlockEntity lofty)) {
                    continue;
                }
                this.processedPositions.add(this.processedKey(pos));
                if (pos.getY() <= 128 || !prepareContainer(info, lofty, level)) {
                    continue;
                }
                lofty.setLootTable(random.nextBoolean()
                        ? RevelationLootTables.CHURCH_BASTION_TREASURE
                        : RevelationLootTables.CHURCH_ANCIENT_CITY, random.nextLong());
            }
        }
    }
}
