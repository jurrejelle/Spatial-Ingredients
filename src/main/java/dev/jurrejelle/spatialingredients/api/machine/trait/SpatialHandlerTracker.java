package dev.jurrejelle.spatialingredients.api.machine.trait;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SpatialHandlerTracker extends SavedData {

    private final Long2ObjectMap<Set<NotifiableSpatialHandler>> handlersByChunk = new Long2ObjectOpenHashMap<>();
    private final Map<NotifiableSpatialHandler, LongSet> chunksByHandler = new HashMap<>();

    private SpatialHandlerTracker() {}

    public static SpatialHandlerTracker get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(tag -> new SpatialHandlerTracker(), SpatialHandlerTracker::new,
                "spatialingredients_handlers");
    }

    /** Starts tracking the handler's current working area, replacing the area it was tracked with before. */
    public void track(NotifiableSpatialHandler handler) {
        BoundingBox area = handler.getWorkingArea();
        LongSet chunks = new LongOpenHashSet();
        for (int x = SectionPos.blockToSectionCoord(area.minX()); x <=
                SectionPos.blockToSectionCoord(area.maxX()); x++) {
            for (int z = SectionPos.blockToSectionCoord(area.minZ()); z <=
                    SectionPos.blockToSectionCoord(area.maxZ()); z++) {
                chunks.add(ChunkPos.asLong(x, z));
            }
        }
        if (chunks.equals(chunksByHandler.get(handler))) return;

        untrack(handler);
        chunksByHandler.put(handler, chunks);
        for (long chunk : chunks) {
            handlersByChunk.computeIfAbsent(chunk, c -> new HashSet<>()).add(handler);
        }
    }

    public void untrack(NotifiableSpatialHandler handler) {
        LongSet chunks = chunksByHandler.remove(handler);
        if (chunks == null) return;
        for (long chunk : chunks) {
            Set<NotifiableSpatialHandler> handlers = handlersByChunk.get(chunk);
            handlers.remove(handler);
            if (handlers.isEmpty()) handlersByChunk.remove(chunk);
        }
    }

    public void onBlockChanged(BlockPos pos) {
        Set<NotifiableSpatialHandler> handlers = handlersByChunk.get(ChunkPos.asLong(pos));
        if (handlers == null) return;
        // scheduling is deferred, so this can't modify the set while iterating
        for (NotifiableSpatialHandler handler : handlers) {
            if (handler.getWorkingArea().isInside(pos)) handler.scheduleUpdate();
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return tag;
    }
}
