package dev.jurrejelle.spatialingredients.api.recipe.ingredient;

import com.gregtechceu.gtceu.api.recipe.content.IContentSerializer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A cuboid of block states, indexed {@code [x][y][z]} in world axes.
 */
public class SpatialIngredient {

    public static final SpatialIngredient EMPTY = new SpatialIngredient(Blocks.AIR.defaultBlockState());

    public static final String ALLOW_OVERLAP_TAG = "allow_spatial_overlap";

    public static final Codec<SpatialIngredient> CODEC = Codec.list(Codec.list(Codec.list(BlockState.CODEC)))
            .fieldOf("blocks").codec()
            .comapFlatMap(SpatialIngredient::fromLists, SpatialIngredient::toLists);

    private final BlockState[][][] blocks;
    private final Vec3i size;
    private List<SpatialIngredient> orientations;

    public SpatialIngredient(BlockState state) {
        this(new BlockState[][][] { { { state } } });
    }

    public SpatialIngredient(BlockState[][][] blocks) {
        int sx = blocks.length;
        int sy = sx == 0 ? 0 : blocks[0].length;
        int sz = sy == 0 ? 0 : blocks[0][0].length;
        if (sx == 0 || sy == 0 || sz == 0) {
            throw new IllegalArgumentException("SpatialIngredient must be at least 1x1x1");
        }
        this.blocks = new BlockState[sx][sy][sz];
        for (int x = 0; x < sx; x++) {
            if (blocks[x].length != sy) throw new IllegalArgumentException("SpatialIngredient is not rectangular");
            for (int y = 0; y < sy; y++) {
                if (blocks[x][y].length != sz) {
                    throw new IllegalArgumentException("SpatialIngredient is not rectangular");
                }
                for (int z = 0; z < sz; z++) {
                    BlockState state = blocks[x][y][z];
                    this.blocks[x][y][z] = state == null ? Blocks.AIR.defaultBlockState() : state;
                }
            }
        }
        this.size = new Vec3i(sx, sy, sz);
    }

    public static SpatialIngredient filled(Vec3i size, BlockState state) {
        BlockState[][][] blocks = new BlockState[size.getX()][size.getY()][size.getZ()];
        for (BlockState[][] plane : blocks) {
            for (BlockState[] row : plane) {
                Arrays.fill(row, state);
            }
        }
        return new SpatialIngredient(blocks);
    }

    /** Reads the cuboid of {@code size} whose minimum corner is {@code origin}. */
    public static SpatialIngredient fromLevel(Level level, BlockPos origin, Vec3i size) {
        BlockState[][][] blocks = new BlockState[size.getX()][size.getY()][size.getZ()];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    blocks[x][y][z] = level.getBlockState(pos.setWithOffset(origin, x, y, z));
                }
            }
        }
        return new SpatialIngredient(blocks);
    }

    public Vec3i getSize() {
        return size;
    }

    public BlockState get(int x, int y, int z) {
        return blocks[x][y][z];
    }

    public BlockState[][][] toArray() {
        BlockState[][][] copy = new BlockState[size.getX()][size.getY()][];
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                copy[x][y] = blocks[x][y].clone();
            }
        }
        return copy;
    }

    /** How many there are of each block, without air. */
    public Map<Block, Integer> getBlockCounts() {
        Map<Block, Integer> counts = new LinkedHashMap<>();
        for (BlockState[][] plane : blocks) {
            for (BlockState[] row : plane) {
                for (BlockState state : row) {
                    if (!state.isAir()) counts.merge(state.getBlock(), 1, Integer::sum);
                }
            }
        }
        return counts;
    }

    public List<Map.Entry<Block, Integer>> getSortedBlockCounts() {
        Map<Block, Integer> counts = getBlockCounts();
        List<Map.Entry<Block, Integer>> sorted = new ArrayList<>(counts.entrySet());
        sorted.sort(Map.Entry.comparingByValue((a, b) -> -Integer.compare(a, b)));
        return sorted;
    }

    public int getMaxDimension() {
        int maxSize = getSize().getX();
        maxSize = Math.max(maxSize, getSize().getY());
        maxSize = Math.max(maxSize, getSize().getZ());
        return maxSize;
    }

    /** This ingredient in each different way it can be rotated around the Y axis and mirrored, starting with itself. */
    public List<SpatialIngredient> getOrientations() {
        if (orientations == null) {
            Set<SpatialIngredient> distinct = new LinkedHashSet<>();
            SpatialIngredient rotated = this;
            for (int i = 0; i < 4; i++) {
                distinct.add(rotated);
                distinct.add(rotated.mirror());
                rotated = rotated.rotateClockwise();
            }
            orientations = List.copyOf(distinct);
        }
        return orientations;
    }

    private SpatialIngredient rotateClockwise() {
        int sx = size.getX(), sy = size.getY(), sz = size.getZ();
        BlockState[][][] rotated = new BlockState[sz][sy][sx];
        for (int x = 0; x < sx; x++) {
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    rotated[sz - 1 - z][y][x] = blocks[x][y][z].rotate(Rotation.CLOCKWISE_90);
                }
            }
        }
        return new SpatialIngredient(rotated);
    }

    private SpatialIngredient mirror() {
        int sx = size.getX(), sy = size.getY(), sz = size.getZ();
        BlockState[][][] mirrored = new BlockState[sx][sy][sz];
        for (int x = 0; x < sx; x++) {
            for (int y = 0; y < sy; y++) {
                for (int z = 0; z < sz; z++) {
                    mirrored[sx - 1 - x][y][z] = blocks[x][y][z].mirror(Mirror.FRONT_BACK);
                }
            }
        }
        return new SpatialIngredient(mirrored);
    }

    public SpatialIngredient copy() {
        return this;
    }

    public boolean matches(Level level, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (!level.getBlockState(pos.setWithOffset(origin, x, y, z)).equals(blocks[x][y][z])) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public boolean canPlace(Level level, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (blocks[x][y][z].isAir()) continue;
                    if (!level.getBlockState(pos.setWithOffset(origin, x, y, z)).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public void place(Level level, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (blocks[x][y][z].isAir()) continue;
                    level.setBlockAndUpdate(pos.setWithOffset(origin, x, y, z), blocks[x][y][z]);
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 0.5,
                                pos.getZ() + 0.5, 20, 0.5, 0.5, 0.5, 1);
                    }
                }
            }
        }
    }

    public void remove(Level level, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int x = 0; x < size.getX(); x++) {
            for (int y = 0; y < size.getY(); y++) {
                for (int z = 0; z < size.getZ(); z++) {
                    if (blocks[x][y][z].isAir()) continue;
                    level.setBlockAndUpdate(pos.setWithOffset(origin, x, y, z), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    // Slop serialization helpers
    private static DataResult<SpatialIngredient> fromLists(List<List<List<BlockState>>> lists) {
        try {
            BlockState[][][] blocks = new BlockState[lists.size()][][];
            for (int x = 0; x < lists.size(); x++) {
                List<List<BlockState>> plane = lists.get(x);
                blocks[x] = new BlockState[plane.size()][];
                for (int y = 0; y < plane.size(); y++) {
                    blocks[x][y] = plane.get(y).toArray(BlockState[]::new);
                }
            }
            return DataResult.success(new SpatialIngredient(blocks));
        } catch (IllegalArgumentException e) {
            return DataResult.error(e::getMessage);
        }
    }

    private List<List<List<BlockState>>> toLists() {
        List<List<List<BlockState>>> lists = new ArrayList<>(size.getX());
        for (BlockState[][] plane : blocks) {
            List<List<BlockState>> planeList = new ArrayList<>(size.getY());
            for (BlockState[] row : plane) {
                planeList.add(List.of(row));
            }
            lists.add(planeList);
        }
        return lists;
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof SpatialIngredient other)) return false;
        return Arrays.deepEquals(blocks, other.blocks);
    }

    @Override
    public int hashCode() {
        return Arrays.deepHashCode(blocks);
    }

    @Override
    public String toString() {
        return "SpatialIngredient{" + size.getX() + "x" + size.getY() + "x" + size.getZ() + "}";
    }

    public static final class Serializer implements IContentSerializer<SpatialIngredient> {

        public static final Serializer INSTANCE = new Serializer();

        @Override
        public SpatialIngredient of(Object o) {
            if (o instanceof BlockState state) {
                return new SpatialIngredient(state);
            } else if (o instanceof BlockState[][][] blocks) {
                return new SpatialIngredient(blocks);
            } else if (o instanceof SpatialIngredient spatialIngredient) {
                return spatialIngredient;
            }
            return SpatialIngredient.EMPTY;
        }

        @Override
        public SpatialIngredient defaultValue() {
            return SpatialIngredient.EMPTY;
        }

        @Override
        public Class<SpatialIngredient> contentClass() {
            return SpatialIngredient.class;
        }

        @Override
        public Codec<SpatialIngredient> codec() {
            return CODEC;
        }
    }
}
