package com.github.teamfossilsarcheology.fossil.mixin;

import com.github.teamfossilsarcheology.fossil.world.chunk.AnuLairChunkGenerator;
import com.github.teamfossilsarcheology.fossil.world.chunk.TreasureChunkGenerator;
import net.minecraft.server.level.GenerationChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StaticCache2D;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.status.ChunkStatusTasks;
import net.minecraft.world.level.chunk.status.ChunkStep;
import net.minecraft.world.level.chunk.status.WorldGenContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

/**
 * The Anu lair and treasure room dimensions consist of a single structure, so it must generate even in worlds
 * created with "Generate Structures" off. Vanilla skips structure starts in that case.
 * <p>
 * Upstream injected into the STRUCTURE_STARTS lambda of ChunkStatus by its Fabric intermediary name. In 1.21 that
 * step moved to ChunkStatusTasks.generateStructureStarts, which runs only for chunks that have not reached that
 * status yet, so upstream's status check is not needed.
 */
@Mixin(ChunkStatusTasks.class)
public class ChunkStatusMixin {

    @Inject(method = "generateStructureStarts", at = @At("HEAD"))
    private static void generateFossilDimensionStructures(WorldGenContext context, ChunkStep step, StaticCache2D<GenerationChunkHolder> cache, ChunkAccess chunk, CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
        ChunkGenerator generator = context.generator();
        if (generator instanceof TreasureChunkGenerator || generator instanceof AnuLairChunkGenerator) {
            ServerLevel level = context.level();
            if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
                generator.createStructures(level.registryAccess(), level.getChunkSource().getGeneratorState(), level.structureManager(), chunk, context.structureManager());
            }
        }
    }
}
