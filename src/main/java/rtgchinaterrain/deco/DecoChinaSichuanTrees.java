package rtgchinaterrain.deco;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

import rtg.api.util.ChunkInfo;
import rtg.api.world.RTGWorld;
import rtg.api.world.biome.IRealisticBiome;
import rtg.api.world.deco.DecoBase;

/**
 * T02 川中丘陵 · 0.2.5 树种混交 deco。
 *
 * <p>按权重混：原版森林树（橡树 / 白桦 / 大橡树）30，BOP 树 70：
 * pine 15 / fir 5 / maple 10 / cherry 8 / willow 7 / eucalyptus 8 / jacaranda 5 / redwood 2 / bamboo 10。
 *
 * <p>BOP 是软联动：没装 BOP 就全部退回原版森林树。
 * BOP 的树直接调用它树苗方块的 public generateTree(...)（反射），不用把树苗放进世界。
 */
public class DecoChinaSichuanTrees extends DecoBase {

    /** 每区块尝试放几棵树 */
    private static final int ATTEMPTS = 10;

    /** 原版森林树权重（合计 30） */
    private static final int VANILLA_WEIGHT = 30;

    /** BOP 树种 + 权重（合计 70） */
    private static final String[] BOP_SPECIES = {"pine", "fir", "maple", "cherry", "willow", "eucalyptus", "jacaranda", "redwood", "bamboo"};
    private static final int[] BOP_WEIGHTS = {15, 5, 10, 8, 7, 8, 5, 2, 10};

    /** BOP 树苗 state（lazy） */
    private static volatile boolean bopInit = false;
    private static final Map<String, IBlockState> SAPLING_STATES = new HashMap<String, IBlockState>();
    private static Method generateTreeMethod;

    @Override
    public void generate(final IRealisticBiome biome, final RTGWorld rtgWorld, final Random rand, final ChunkPos chunkPos,
                         final float river, final boolean hasVillage, final ChunkInfo chunkInfo) {

        final World world = rtgWorld.world();
        final boolean bop = Loader.isModLoaded("biomesoplenty");
        if (bop && !bopInit) {
            initBop();
        }

        for (int i = 0; i < ATTEMPTS; i++) {

            final int x = chunkPos.x * 16 + rand.nextInt(16);
            final int z = chunkPos.z * 16 + rand.nextInt(16);
            final BlockPos pos = world.getHeight(new BlockPos(x, 0, z));

            if (pos.getY() < 62) {
                continue;
            }
            final IBlockState ground = world.getBlockState(pos.down());
            if (ground.getBlock() != Blocks.GRASS && ground.getBlock() != Blocks.DIRT) {
                continue;
            }
            if (!world.isAirBlock(pos)) {
                continue;
            }

            final int roll = rand.nextInt(100);

            if (roll < VANILLA_WEIGHT || !bop) {
                placeVanillaTree(world, rand, pos);
            } else {
                placeBopTree(world, rand, pos, pickBopSpecies(rand, roll - VANILLA_WEIGHT));
            }
        }
    }

    private static String pickBopSpecies(Random rand, int r) {
        int acc = 0;
        for (int i = 0; i < BOP_WEIGHTS.length; i++) {
            acc += BOP_WEIGHTS[i];
            if (r < acc) {
                final String s = BOP_SPECIES[i];
                if ("cherry".equals(s)) {
                    return rand.nextBoolean() ? "pink_cherry" : "white_cherry";
                }
                return s;
            }
        }
        return "pine";
    }

    /** 原版森林同款：Biomes.FOREST.getRandomTreeFeature → 橡树 / 白桦 / 偶尔大橡树 */
    private static boolean placeVanillaTree(World world, Random rand, BlockPos pos) {
        final WorldGenAbstractTree tree = Biomes.FOREST.getRandomTreeFeature(rand);
        tree.setDecorationDefaults();
        return tree.generate(world, rand, pos);
    }

    /** 反射取 BOP 树苗方块的所有 variant state，建 species → state 表。 */
    private static void initBop() {
        bopInit = true;
        try {
            for (int page = 0; page < 8; page++) {
                final Block block = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("biomesoplenty", "sapling_" + page));
                if (block == null) {
                    continue;
                }
                for (IBlockState state : block.getBlockState().getValidStates()) {
                    for (Object value : state.getProperties().values()) {
                        final String name = String.valueOf(value).toLowerCase(Locale.ROOT);
                        if (!SAPLING_STATES.containsKey(name)) {
                            SAPLING_STATES.put(name, state);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
            // BOP 结构不符预期 → SAPLING_STATES 可能为空 → 退回原版树
        }
    }

    private static boolean placeBopTree(World world, Random rand, BlockPos pos, String species) {
        final IBlockState state = SAPLING_STATES.get(species);
        if (state == null) {
            return false;
        }
        try {
            Method m = generateTreeMethod;
            if (m == null) {
                m = state.getBlock().getClass().getMethod("generateTree", World.class, BlockPos.class, IBlockState.class, Random.class);
                generateTreeMethod = m;
            }
            final Object result = m.invoke(state.getBlock(), world, pos, state, rand);
            return Boolean.TRUE.equals(result);
        } catch (Throwable t) {
            return false;
        }
    }
}
