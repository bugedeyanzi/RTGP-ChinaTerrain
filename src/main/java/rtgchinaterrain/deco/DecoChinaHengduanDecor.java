package rtgchinaterrain.deco;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirt;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import rtg.api.util.ChunkInfo;
import rtg.api.world.RTGWorld;
import rtg.api.world.biome.IRealisticBiome;
import rtg.api.world.deco.DecoBase;

/**
 * T01 横断山脉 · 0.1.15 山上装饰 deco（点缀、整座山都放）。
 *
 * <ul>
 *   <li><b>BOP 灌木</b>：biomesoplenty:plant_0 的 shrub（软联动 BOP，没装就不放）</li>
 *   <li><b>巨石</b>：圆石 / 苔石（25%）小球，稀疏</li>
 *   <li><b>灰化土</b>：撒单块（把草方块换成 podzol）</li>
 * </ul>
 */
public class DecoChinaHengduanDecor extends DecoBase {

    /** BOP 灌木：每区块尝试次数 + 单次概率 */
    private static final int SHRUB_ATTEMPTS = 2;
    private static final float SHRUB_CHANCE = 0.30f;

    /** 灰化土单块：每区块尝试次数 + 单次概率 */
    private static final int PODZOL_ATTEMPTS = 6;
    private static final float PODZOL_CHANCE = 0.30f;

    /** 巨石：每区块概率 */
    private static final float BOULDER_CHANCE = 0.125f;

    private static volatile boolean bopInit = false;
    private static final Map<String, IBlockState> BOP_PLANTS = new HashMap<String, IBlockState>();

    @Override
    public void generate(final IRealisticBiome biome, final RTGWorld rtgWorld, final Random rand,
                         final ChunkPos chunkPos, final float river, final boolean hasVillage, final ChunkInfo chunkInfo) {

        final World world = rtgWorld.world();
        final boolean bop = Loader.isModLoaded("biomesoplenty");
        if (bop && !bopInit) {
            initBop();
        }

        // ---- BOP 灌木 ----
        if (bop) {
            final IBlockState shrub = BOP_PLANTS.get("shrub");
            if (shrub != null) {
                for (int i = 0; i < SHRUB_ATTEMPTS; i++) {
                    if (rand.nextFloat() >= SHRUB_CHANCE) {
                        continue;
                    }
                    final BlockPos pos = surfacePos(world, chunkPos, rand);
                    if (pos == null) {
                        continue;
                    }
                    if (world.getBlockState(pos.down()).getBlock() != Blocks.GRASS) {
                        continue;
                    }
                    if (world.isAirBlock(pos)) {
                        world.setBlockState(pos, shrub, 2);
                    }
                }
            }
        }

        // ---- 灰化土（单块）----
        final IBlockState podzol = Blocks.DIRT.getDefaultState()
            .withProperty(BlockDirt.VARIANT, BlockDirt.DirtType.PODZOL);
        for (int i = 0; i < PODZOL_ATTEMPTS; i++) {
            if (rand.nextFloat() >= PODZOL_CHANCE) {
                continue;
            }
            final BlockPos pos = surfacePos(world, chunkPos, rand);
            if (pos == null) {
                continue;
            }
            if (world.getBlockState(pos.down()).getBlock() == Blocks.GRASS) {
                world.setBlockState(pos.down(), podzol, 2);
            }
        }

        // ---- 巨石 ----
        if (rand.nextFloat() < BOULDER_CHANCE) {
            final BlockPos pos = surfacePos(world, chunkPos, rand);
            if (pos != null && world.getBlockState(pos.down()).getBlock() == Blocks.GRASS) {
                placeBoulder(world, rand, pos);
            }
        }
    }

    /** 区块内随机一列的地表（getHeight 返回的就是“地面以上第一格”） */
    private static BlockPos surfacePos(World world, ChunkPos chunkPos, Random rand) {
        final int x = chunkPos.x * 16 + rand.nextInt(16);
        final int z = chunkPos.z * 16 + rand.nextInt(16);
        final BlockPos pos = world.getHeight(new BlockPos(x, 0, z));
        if (pos.getY() < 63 || pos.getY() > 250) {
            return null;
        }
        return pos;
    }

    private static void placeBoulder(World world, Random rand, BlockPos base) {
        final int r = 1 + rand.nextInt(2);   // 1..2
        final BlockPos center = base.add(0, r / 2, 0);
        final BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) {
            for (int dy = -r; dy <= r; dy++) {
                for (int dz = -r; dz <= r; dz++) {
                    final int d2 = dx * dx + dy * dy + dz * dz;
                    if (d2 > r * r + rand.nextInt(2)) {
                        continue;
                    }
                    p.setPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    final Block cur = world.getBlockState(p).getBlock();
                    if (cur != Blocks.AIR && cur != Blocks.GRASS && cur != Blocks.DIRT && cur != Blocks.SNOW_LAYER) {
                        continue;
                    }
                    world.setBlockState(p,
                        rand.nextInt(4) == 0 ? Blocks.MOSSY_COBBLESTONE.getDefaultState() : Blocks.COBBLESTONE.getDefaultState(),
                        2);
                }
            }
        }
    }

    private static void initBop() {
        bopInit = true;
        try {
            for (int page = 0; page < 4; page++) {
                final Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("biomesoplenty", "plant_" + page));
                if (block == null) {
                    continue;
                }
                for (IBlockState state : block.getBlockState().getValidStates()) {
                    for (Object value : state.getProperties().values()) {
                        final String name = String.valueOf(value).toLowerCase(Locale.ROOT);
                        if (!BOP_PLANTS.containsKey(name)) {
                            BOP_PLANTS.put(name, state);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
