package rtgchinaterrain.biome;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;

import rtg.api.config.BiomeConfig;
import rtg.api.util.noise.SimplexNoise;
import rtg.api.world.RTGWorld;
import rtg.api.world.biome.RealisticBiomeBase;
import rtg.api.world.deco.collection.DecoCollectionForest;
import rtg.api.world.deco.collection.trees.DecoCollectionForestTrees;
import rtg.api.world.surface.SurfaceBase;
import rtg.api.world.terrain.TerrainBase;
import rtgchinaterrain.ChinaBiomeInit;

/**
 * T02「川中丘陵」的 RTG 包装（RTGP-ChinaTerrain 0.2.0）。
 *
 * <p>四川盆地中部（南充/遂宁/资阳/内江/广安/自贡）：馒头山（顶圆坡缓，密而连片）
 * + 偶尔方山台地；相对高差 50~200 米。
 */
public class RealisticBiomeChinaSichuanHills extends RealisticBiomeBase {

    public RealisticBiomeChinaSichuanHills() {
        super(ChinaBiomeInit.SICHUAN_HILLS, BeachType.NORMAL);
    }

    @Override
    public void initConfig() {
        this.getConfig().ALLOW_RIVERS.set(false);
        this.getConfig().ALLOW_SCENIC_LAKES.set(false);
        this.getConfig().addProperty(this.getConfig().SURFACE_MIX_BLOCK).set("");
        this.getConfig().addProperty(this.getConfig().SURFACE_MIX_FILLER_BLOCK).set("");
    }

    @Override
    public TerrainBase initTerrain() {
        return new TerrainChinaSichuanHills();
    }

    @Override
    public SurfaceBase initSurface() {
        return new SurfaceChinaSichuanHills(getConfig(), ChinaBiomeInit.SICHUAN_HILLS.topBlock, ChinaBiomeInit.SICHUAN_HILLS.fillerBlock);
    }

    @Override
    public void initDecos() {
        // 0.2.3：照 RTG 的森林（RealisticBiomeVanillaForest）——
        // useTreeManager + DecoCollectionForestTrees（RTG 树）+ DecoCollectionForest（其它 deco）
        this.useTreeManager();
        this.treeGenerator = new DecoCollectionForestTrees(this.getConfig());
        this.addDecoCollection(new DecoCollectionForest(this.getConfig()));
    }

    @Override
    public boolean allowVanillaTrees() {
        return false;
    }

    /**
     * T02 川中丘陵地形（0.2.4）：小而纵深的群系（嵌在平原/森林里）——不做边缘打磨。
     * 山比较尖（不是刀片山）、<b>两层平地</b>（0.2.4 起，原来只有一层）：
     *
     * <p>剖面（丘陵噪声 n ∈ 0..1）：
     * <ul>
     *   <li>0.20~0.42：缓坡上升到<b>第一层平地</b>（prof 0.30）</li>
     *   <li>0.42~0.50：第一层平地（平台）</li>
     *   <li>0.50~0.66：上升到<b>第二层平地</b>（prof 0.65）</li>
     *   <li>0.66~0.72：第二层平地（平台）</li>
     *   <li>0.72~0.86：再上升到<b>尖峰</b>（smoothstep，非刀锋）</li>
     * </ul>
     * 幅度：raw 68 → ~105（放大后 83 → ~233 格）。
     */
    public static class TerrainChinaSichuanHills extends TerrainBase {

        /** 最大抬升幅度（raw） */
        private static final float AMP = 30f;

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // 丘陵噪声 0..1（一个丘 ~80 格宽）
            float n = 0.5f + 0.5f * sn.noise2f(x / 80f, y / 80f);
            n += 0.10f * rtgWorld.simplexInstance(1).noise2f(x / 26f, y / 26f);
            n = Math.min(1f, Math.max(0f, n));

            // 0.2.4：两层平地（台地）—— 山脚 → 第一层 → 第二层 → 尖峰
            //   a: 山脚 → 第一层平地（prof 0.30）；b: → 第二层（0.65）；c: → 尖峰（1.0）
            final float a = smoothstep(0.20f, 0.42f, n);
            final float b = smoothstep(0.50f, 0.66f, n);
            final float c = smoothstep(0.72f, 0.86f, n);
            final float prof = 0.30f * a + 0.35f * b + 0.35f * c;

            // 每座丘高度略有起伏（0.75..1.25）
            final float heightMod = 0.75f + 0.5f * (0.5f + 0.5f * rtgWorld.simplexInstance(3).noise2f(x / 160f, y / 160f));

            float h = 68f + prof * AMP * heightMod;

            // 细节
            h += blendedHillHeight(rtgWorld.simplexInstance(2).noise2f(x / 37f, y / 37f), 0.2f) * 2f;

            return riverized(h, river);
        }

        private static float smoothstep(float a, float b, float v) {
            if (v <= a) {
                return 0f;
            }
            if (v >= b) {
                return 1f;
            }
            final float s = (v - a) / (b - a);
            return s * s * (3f - 2f * s);
        }
    }

    /** T02 表面：草地/土；陡崖露岩石（同 T01，但没有雪）。 */
    public static class SurfaceChinaSichuanHills extends SurfaceBase {

        public SurfaceChinaSichuanHills(BiomeConfig config, IBlockState top, IBlockState filler) {
            super(config, top, filler);
        }

        @Override
        public void paintTerrain(ChunkPrimer primer, int i, int j, int x, int z, int depth, RTGWorld rtgWorld, float[] noise, float river, Biome[] base) {

            final Random rand = rtgWorld.rand();
            final float c = TerrainBase.calcCliff(x, z, noise, river);
            final boolean cliff = c > 1.4f;

            for (int k = 255; k > -1; k--) {
                final Block b = primer.getBlockState(x, k, z).getBlock();
                if (b == Blocks.AIR) {
                    depth = -1;
                } else if (b == Blocks.STONE) {
                    depth++;

                    if (cliff) {
                        if (depth > -1 && depth < 2) {
                            primer.setBlockState(x, k, z, rand.nextInt(3) == 0 ? hcCobble() : hcStone());
                        } else if (depth < 10) {
                            primer.setBlockState(x, k, z, hcStone());
                        }
                    } else {
                        if (depth == 0 && k > 61) {
                            primer.setBlockState(x, k, z, topBlock);
                        } else if (depth < 4) {
                            primer.setBlockState(x, k, z, fillerBlock);
                        }
                    }
                }
            }
        }
    }
}
