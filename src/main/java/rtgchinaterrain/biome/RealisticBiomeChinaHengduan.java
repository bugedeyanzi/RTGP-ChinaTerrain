package rtgchinaterrain.biome;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockSnow;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkPrimer;

import rtg.api.config.BiomeConfig;
import rtg.api.util.noise.SimplexNoise;
import rtg.api.world.RTGWorld;
import rtg.api.world.biome.RealisticBiomeBase;
import rtg.api.world.deco.DecoWorldGen;
import rtg.api.world.gen.feature.WorldGenLayers;
import rtg.api.world.surface.SurfaceBase;
import rtg.api.world.terrain.TerrainBase;
import rtgchinaterrain.ChinaBiomeInit;

/**
 * T01「横断山脉」的 RTG 包装（RTGP-ChinaTerrain 0.1.0）。
 *
 * <p>特征：南北向的平行岭谷 —— 高耸山脊夹深谷（高差大、脊线尖）。
 * 地形：ridged 噪声 {@code 1 - |simplex(x/420, y/2600)|} 三次方 → 南北走向平行山脊；
 * 山脊处 raw ~165（经 SkyRailwaySupport 的 scale≈4 放大到 400+ 格），谷底 raw ~68。
 */
public class RealisticBiomeChinaHengduan extends RealisticBiomeBase {

    public RealisticBiomeChinaHengduan() {
        super(ChinaBiomeInit.HENGDUAN, BeachType.STONE);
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
        return new TerrainChinaHengduan();
    }

    @Override
    public SurfaceBase initSurface() {
        return new SurfaceChinaHengduan(getConfig(), ChinaBiomeInit.HENGDUAN.topBlock, ChinaBiomeInit.HENGDUAN.fillerBlock);
    }

    @Override
    public void initDecos() {
        // 0.1.5：云杉林下「铺点雪」—— WorldGenLayers 从空中往下丢雪层（只落在草/土上，scatter=4 → 约 25%）
        final WorldGenLayers snow = new WorldGenLayers(
            Blocks.SNOW_LAYER.getDefaultState(),
            BlockSnow.LAYERS,
            /* dropHeight */ 8,
            /* layerRange */ 3,
            /* scatter */ 4);
        this.addDeco(new DecoWorldGen(snow).setLoops(2).setChance(1));
    }

    /**
     * T01 横断地形（0.1.6 重做）：多条平行岭谷（波浪式）+ V 形深谷。
     *
     * <p>0.1.4/0.1.5 的 {@code 1 - |噪声|} 脊线在一片群系里往往只看到一条岭 + 大片平谷底
     *（玩家反馈「还没做出 V 形深谷和波浪式结构，只像一条山脉 + 山脚平原」）。
     *
     * <p>0.1.6 改成：横向**三角波**（一个周期 = 一条岭 + 一条 V 形谷），相位加噪声扰动让岭线弯曲、
     * 不等距；脊顶再乘「沿脊线峰谷」噪声 → 岭—谷—岭—谷 波浪式起伏，谷底是尖 V（不再是平底）。
     */
    public static class TerrainChinaHengduan extends TerrainBase {

        /** 岭谷周期（横跨山岭方向，格）：1 个周期 = 一条岭 + 一条 V 形谷 */
        private static final float RIDGE_SPAN = 110f;
        /** 走向摆动幅度（格） */
        private static final float SWAY = 60f;

        public TerrainChinaHengduan() {
        }

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // 岭谷走向轻微摆动（低频噪声）
            final float sway = sn.noise2f(x / 700f, y / 700f) * SWAY;
            float phase = (x + sway) / RIDGE_SPAN;

            // 相位扰动：岭线弯曲、岭距不等（噪声在 0.30 个周期内晃）
            phase += rtgWorld.simplexInstance(5).noise2f(x / 500f, y / 900f) * 0.30f;

            // 三角波：1 = 脊线（尖），0 = 谷底（直线斜坡 → V 形谷）
            final float t = phase - (float) Math.floor(phase);
            final float tri = 1f - Math.abs(2f * t - 1f);

            // 沿脊线的峰谷起伏（0..1）
            final float peak = 0.5f + 0.5f * rtgWorld.simplexInstance(3).noise2f(x / 300f, y / 300f);

            // 谷底 68 → 脊顶 ~130（raw；×4 → 63..331），峰顶最高 ~142 → 379，仍在 softCap 380 以下
            float h = 68f + tri * (30f + 32f * peak);

            // 第二层小脊（更碎），给山体加锯齿
            final float ridge2 = 1f - Math.abs(rtgWorld.simplexInstance(4).noise2f(x / 130f, y / 230f));
            h += ridge2 * ridge2 * 6f * (0.4f + 0.6f * peak);

            // 中频 / 高频细节
            h += blendedHillHeight(rtgWorld.simplexInstance(1).noise2f(x / 90f, y / 90f), 0.2f) * 4f;
            h += blendedHillHeight(rtgWorld.simplexInstance(2).noise2f(x / 37f, y / 37f), 0.2f) * 2f;

            return riverized(h, river);
        }
    }

    /** T01 表面：草地；陡崖露岩石；k >= 150 以上是雪方块（山上）；山脚平原的雪层由 deco 铺（WorldGenLayers）。 */
    public static class SurfaceChinaHengduan extends SurfaceBase {

        public SurfaceChinaHengduan(BiomeConfig config, IBlockState top, IBlockState filler) {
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
                            if (k >= 150) {
                                primer.setBlockState(x, k, z, Blocks.SNOW.getDefaultState()); // 0.1.5: 山上=雪方块（维持原样）
                            } else {
                                primer.setBlockState(x, k, z, topBlock);
                            }
                        } else if (depth < 4) {
                            primer.setBlockState(x, k, z, fillerBlock);
                        }
                    }
                }
            }
        }
    }
}
