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
     * T01 横断地形（0.1.7 重做）：主岭 + 分叉支脉（ridged 骨架连成网）、宽脊缓坡、谷底有河。
     *
     * <p>0.1.6 的横向三角波太窄太陡（「刀片山」），谷也没了。0.1.7 改回 2D ridged 骨架
     * （{@code 1-|n|} 的零线天然连成网 = 主岭 + 分叉支脉，互相连），但用**分段剖面**：
     * 脊顶一段平台（宽脊，约 90 格宽）、两侧 smoothstep 缓坡、谷底压到海平面以下（河谷有水）。
     * 群系边缘用 border（本群系权重 0..1）把高度拉回平地 68 —— 不再出现「半截山」。
     */
    public static class TerrainChinaHengduan extends TerrainBase {

        /** ridged 骨架的尺度（格）—— 约 = 岭间距 */
        private static final float RIDGE_SPAN = 450f;
        /** 南北向拉伸（让岭大致南北走向） */
        private static final float NS_STRETCH = 2.4f;
        /** 走向摆动幅度（格） */
        private static final float SWAY = 120f;

        /** 脊顶平台：|n| <= 0.10 的部分都是宽脊（约 45 格半边） */
        private static final float CREST_R0 = 0.10f;
        /** 坡脚：|n| >= 0.62 → 谷底 */
        private static final float CREST_R1 = 0.62f;

        /** 谷底 raw：放大后 ≈ 43 格（低于海平面 63 → 河谷有水） */
        private static final float VALLEY_H = 58f;
        /** 脊顶 base + peak 起伏 → raw 114..134 → 放大后约 270~367 格 */
        private static final float CREST_H0 = 114f;
        private static final float CREST_H1 = 20f;

        public TerrainChinaHengduan() {
        }

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // 走向摆动 + 南北拉长
            final float sway = sn.noise2f(x / 1200f, y / 1200f) * SWAY;
            final float u = (x + sway) / RIDGE_SPAN;
            final float v = y / (RIDGE_SPAN * NS_STRETCH);

            // ridged 骨架：|n| = 0 处是脊线（零线连成网 → 主岭 + 分叉支脉相连）
            final float r = Math.abs(sn.noise2f(u, v));

            // 分段剖面：1 = 宽脊平台，0 = 谷底；中间 smoothstep 缓坡
            final float prof;
            if (r <= CREST_R0) {
                prof = 1f;
            } else if (r >= CREST_R1) {
                prof = 0f;
            } else {
                final float s = (r - CREST_R0) / (CREST_R1 - CREST_R0);
                final float ss = s * s * (3f - 2f * s);
                prof = 1f - ss;
            }

            // 沿脊线的峰谷起伏（0..1）
            final float peak = 0.5f + 0.5f * rtgWorld.simplexInstance(3).noise2f(x / 300f, y / 300f);

            final float crest = CREST_H0 + CREST_H1 * peak;

            // 谷底 58 → 脊顶 114..134（raw）
            float h = VALLEY_H + (crest - VALLEY_H) * prof;

            // 中频 / 高频细节
            h += blendedHillHeight(rtgWorld.simplexInstance(1).noise2f(x / 90f, y / 90f), 0.2f) * 3f;
            h += blendedHillHeight(rtgWorld.simplexInstance(2).noise2f(x / 37f, y / 37f), 0.2f) * 2f;

            // 群系边缘：border（本群系权重 0..1）→ 高度缓坡拉回平地 68
            float edge = Math.min(1f, Math.max(0f, border * 2f));
            edge = edge * edge * (3f - 2f * edge);
            h = 68f + (h - 68f) * edge;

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
