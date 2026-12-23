package com.goetyrevelation.mixin;

import com.goetyrevelation.structure.ChurchLocator;
import com.goetyrevelation.structure.ChurchStructure;
import com.goetyrevelation.structure.FrostyardStructure;
import com.goetyrevelation.structure.protection.ChurchGenerationProtection;
import com.goetyrevelation.structure.protection.ChurchStructureProtection;
import com.goetyrevelation.structure.protection.FrostyardGenerationProtection;
import com.goetyrevelation.structure.protection.FrostyardStructureProtection;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.datafixers.util.Pair;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 原作 {@code ChurchChunkGeneratorMixin} / {@code FrostyardChunkGeneratorMixin}：
 * 装饰阶段开启写保护，并在结构生成阶段拒绝与教堂/霜原重叠的其它结构。
 */
@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorProtectionMixin {

    @Shadow
    @Nullable
    private static Pair<BlockPos, Holder<Structure>> getStructureGeneratingAt(
            Set<Holder<Structure>> targets, LevelReader level, StructureManager manager,
            boolean skipExistingChunks, StructurePlacement placement, ChunkPos chunk) {
        throw new AssertionError("Mixin shadow");
    }

    /**
     * 原版 {@code findNearestMapStructure} 不处理自定义 {@link com.goetyrevelation.structure.ChurchPlacement}，
     * 这里按原作 {@code ChurchChunkGeneratorMixin#revelationfix$locateChurch} 补回教堂定位。
     */
    @Inject(
            method = "findNearestMapStructure(Lnet/minecraft/server/level/ServerLevel;"
                    + "Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)"
                    + "Lcom/mojang/datafixers/util/Pair;",
            at = @At("RETURN"),
            cancellable = true,
            require = 1)
    private void revelation$locateChurch(ServerLevel level, HolderSet<Structure> targets, BlockPos origin,
                                         int radius, boolean skipExistingChunks,
                                         CallbackInfoReturnable<Pair<BlockPos, Holder<Structure>>> cir) {
        Pair<BlockPos, Holder<Structure>> vanilla = cir.getReturnValue();
        Pair<BlockPos, Holder<Structure>> result = ChurchLocator.findNearest(
                level, targets, origin, radius, skipExistingChunks, vanilla,
                ChunkGeneratorProtectionMixin::getStructureGeneratingAt);
        if (result != vanilla) {
            cir.setReturnValue(result);
        }
    }

    @WrapMethod(method = "applyBiomeDecoration")
    private void revelation$protectDecoration(WorldGenLevel level, ChunkAccess chunk, StructureManager manager,
                                              Operation<Void> original) {
        try (ChurchGenerationProtection.Scope church =
                     ChurchGenerationProtection.decorate(level, chunk, (ChunkGenerator) (Object) this, manager);
             FrostyardGenerationProtection.Scope frostyard =
                     FrostyardGenerationProtection.decorate(level, chunk, manager)) {
            original.call(level, chunk, manager);
        }
    }

    @WrapOperation(method = "tryGenerateStructure", at = @org.spongepowered.asm.mixin.injection.At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/levelgen/structure/Structure;generate(Lnet/minecraft/core/RegistryAccess;Lnet/minecraft/world/level/chunk/ChunkGenerator;Lnet/minecraft/world/level/biome/BiomeSource;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/levelgen/structure/templatesystem/StructureTemplateManager;JLnet/minecraft/world/level/ChunkPos;ILnet/minecraft/world/level/LevelHeightAccessor;Ljava/util/function/Predicate;)Lnet/minecraft/world/level/levelgen/structure/StructureStart;"))
    private StructureStart revelation$structureGenerationRules(Structure structure, RegistryAccess registries,
                                                               ChunkGenerator generator, BiomeSource biomes,
                                                               RandomState randomState,
                                                               StructureTemplateManager templates, long seed,
                                                               ChunkPos chunk, int references,
                                                               LevelHeightAccessor heightAccessor,
                                                               Predicate<Holder<Biome>> validBiome,
                                                               Operation<StructureStart> original,
                                                               @Local(argsOnly = true) StructureManager manager,
                                                               @Local(argsOnly = true) ChunkAccess generatingChunk) {
        LevelAccessor level = ((StructureManagerAccessor) manager).revelation$level();
        // 原作：霜原只在下界以外（主世界）生成。
        if (structure instanceof FrostyardStructure
                && !(level instanceof ServerLevelAccessor server
                && Level.OVERWORLD.equals(server.getLevel().dimension()))) {
            return StructureStart.INVALID_START;
        }
        StructureStart start = original.call(structure, registries, generator, biomes, randomState, templates,
                seed, chunk, references, heightAccessor, validBiome);
        if (!(structure instanceof ChurchStructure) && start.isValid()
                && level instanceof ServerLevelAccessor server
                && Level.NETHER.equals(server.getLevel().dimension())
                && ChurchStructureProtection.overlapsChurch(start,
                server.getLevel().getChunkSource().getGeneratorState(), registries, generator, biomes,
                randomState, templates, seed, heightAccessor, level, generatingChunk)) {
            return StructureStart.INVALID_START;
        }
        if (!(structure instanceof FrostyardStructure) && start.isValid()
                && level instanceof ServerLevelAccessor server
                && Level.OVERWORLD.equals(server.getLevel().dimension())
                && FrostyardStructureProtection.overlapsArena(start,
                server.getLevel().getChunkSource().getGeneratorState(), registries, generator, biomes,
                randomState, templates, seed, heightAccessor)) {
            return StructureStart.INVALID_START;
        }
        return start;
    }
}
