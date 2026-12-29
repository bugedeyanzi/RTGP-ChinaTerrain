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
     * T01 横断地形：南北走向的平行岭谷（ridged 噪声）。
     *
     * <p>0.1.4 调整（玩家反馈「山顶像高原 ~390 平整」「没有绵延感」）：
     * <ul>
     *   <li>整条脊线 ridge=1 处处等高 → 加「沿脊线峰谷」噪声（peak）→ 峰与鞍交替，不再平顶；</li>
     *   <li>峰顶 raw 压到 ≤~142（×4 放大 ≤379，低于 SkyRailwaySupport 的 softCap=380）→ 不再被软上限压平；</li>
     *   <li>RIDGE_SPAN 420→260、ALONG_SPAN 2600→800：一片群系里能看到多条平行岭、脊线成串起伏；</li>
     *   <li>第二层小脊（ridge2）给山体加锯齿。</li>
     * </ul>
     */
    public static class TerrainChinaHengduan extends TerrainBase {

        /** 两条山脊的间距（横跨山岭方向，格）—— 变小，让小片群系里也能见到多条平行岭 */
        private static final float RIDGE_SPAN = 260f;
        /** 沿山岭走向的波长（格）—— 800 而不是 2600：脊线会起伏、成串，不是一条无限长的直线 */
        private static final float ALONG_SPAN = 800f;
        /** 走向摆动幅度（格） */
        private static final float SWAY = 90f;

        public TerrainChinaHengduan() {
        }

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // 岭谷走向轻微摆动（低频噪声）
            final float sway = sn.noise2f(x / 900f, y / 900f) * SWAY;
            final float u = (x + sway) / RIDGE_SPAN;
            final float v = y / ALONG_SPAN;

            // ridged 噪声：脊线处 = 1，谷地 = 0
            float ridge = 1f - Math.abs(sn.noise2f(u, v));
            ridge = ridge * ridge; // 收尖脊线

            // 沿脊线的峰谷起伏（0..1）—— 没有它，整条脊线 ridge=1 处处等高 → 像高原
            final float peak = 0.5f + 0.5f * rtgWorld.simplexInstance(3).noise2f(x / 300f, y / 300f);

            // 谷底 ~68 → 峰顶最高 ~130（raw；×4 放大后 <380，不撞 softCap，不被压平）
            float h = 68f + ridge * (30f + 32f * peak);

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
