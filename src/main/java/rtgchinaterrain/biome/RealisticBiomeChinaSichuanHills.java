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
        // T02 第一版：先看地形（装饰待定）。
    }

    /**
     * T02 川中丘陵地形：低振幅中频圆丘（馒头山）+ 偶尔方山台地。
     */
    public static class TerrainChinaSichuanHills extends TerrainBase {

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // 馒头山：两层圆滑噪声（低频大丘 + 中频小丘）
            final float h1 = 0.5f + 0.5f * sn.noise2f(x / 180f, y / 180f);
            final float h2 = 0.5f + 0.5f * rtgWorld.simplexInstance(1).noise2f(x / 70f, y / 70f);

            // 谷底 68 → 丘顶 92（raw；放大后 ~83 → ~179）
            float h = 68f + 18f * h1 + 6f * h2;

            // 偶尔方山台地：低频噪声过阈值 → smoothstep 切出平顶 + 陡坎
            final float mesa = rtgWorld.simplexInstance(3).noise2f(x / 360f, y / 360f);
            final float m = smoothstep(0.42f, 0.50f, mesa);
            h += m * (10f + 4f * rtgWorld.simplexInstance(4).noise2f(x / 90f, y / 90f));

            // 群系边缘：border（本群系权重 0..1）→ 高度缓坡拉回平地 68
            float edge = Math.min(1f, Math.max(0f, border * 2f));
            edge = edge * edge * (3f - 2f * edge);
            h = 68f + (h - 68f) * edge;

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
