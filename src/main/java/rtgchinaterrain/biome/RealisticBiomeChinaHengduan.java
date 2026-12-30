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
import rtg.api.world.deco.collection.DecoCollectionTaiga;
import rtg.api.world.deco.collection.trees.DecoCollectionTaigaTrees;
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
        // 0.1.9：树换成 RTG 的 Taiga 那套（照 RealisticBiomeVanillaTaiga）——
        // useTreeManager + DecoCollectionTaigaTrees（RTG 云杉树）+ DecoCollectionTaiga（其它 deco）
        this.useTreeManager();
        this.treeGenerator = new DecoCollectionTaigaTrees(this.getConfig());
        this.addDecoCollection(new DecoCollectionTaiga(this.getConfig(), 10f));

        // 0.1.5：云杉林下「铺点雪」—— WorldGenLayers 从空中往下丢雪层（只落在草/土上，scatter=4 → 约 25%）
        final WorldGenLayers snow = new WorldGenLayers(
            Blocks.SNOW_LAYER.getDefaultState(),
            BlockSnow.LAYERS,
            /* dropHeight */ 8,
            /* layerRange */ 3,
            /* scatter */ 4);
        this.addDeco(new DecoWorldGen(snow).setLoops(2).setChance(1));
    }

    @Override
    public boolean allowVanillaTrees() {
        return false;
    }

    /**
     * T01 横断地形（0.1.8）：0.1.7 的 ridged 骨架（450 格）+ 0.1.5 的「平方」剖面，
     * 改窄平台（10~20 格）+ 更宽的谷底。
     *
     * <p>玩家反馈 0.1.7：山体太大可以留（450 格不还），但 90 格宽的脊顶平台又成平地了，
     * 只要 0.1.5 那种山形。0.1.8：脊顶平台压到 ~18 格（|n|≤0.02），
     * 剖面改回 0.1.5 的平方形状（坡度同 0.1.5），坡脚提前到 |n|≥0.60 → 谷底比 0.1.5 宽；
     * 谷底 68（放大后 ~83，不再压到海平面以下）；高度/细节/边缘缓坡同前。
     */
    public static class TerrainChinaHengduan extends TerrainBase {

        /** ridged 骨架的尺度（格）—— 0.1.7 的 450，不变 */
        private static final float RIDGE_SPAN = 450f;
        /** 南北向拉伸（让岭大致南北走向） */
        private static final float NS_STRETCH = 2.4f;
        /** 走向摆动幅度（格） */
        private static final float SWAY = 120f;

        /** 窄平台：|n| ≤ 0.02 的部分（约 18 格宽） */
        private static final float CREST_R0 = 0.02f;
        /** 坡脚：|n| ≥ 0.60 → 谷底（比 0.1.5 宽） */
        private static final float CREST_R1 = 0.60f;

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

            // 剖面：窄平台 → 0.1.5 同款平方坡 → 谷底（0）
            final float prof;
            if (r <= CREST_R0) {
                prof = 1f;
            } else if (r >= CREST_R1) {
                prof = 0f;
            } else {
                final float s = (r - CREST_R0) / (CREST_R1 - CREST_R0);
                prof = (1f - s) * (1f - s);
            }

            // 沿脊线的峰谷起伏（0..1）
            final float peak = 0.5f + 0.5f * rtgWorld.simplexInstance(3).noise2f(x / 300f, y / 300f);

            // 0.1.5 同款：谷底 68 → 脊顶 98..130（raw）
            float h = 68f + prof * (30f + 32f * peak);

            // 第二层小脊（更碎），给山体加锯齿
            final float ridge2 = 1f - Math.abs(rtgWorld.simplexInstance(4).noise2f(x / 130f, y / 230f));
            h += ridge2 * ridge2 * 6f * (0.4f + 0.6f * peak);

            // 中频 / 高频细节（0.1.5 同款）
            h += blendedHillHeight(rtgWorld.simplexInstance(1).noise2f(x / 90f, y / 90f), 0.2f) * 4f;
            h += blendedHillHeight(rtgWorld.simplexInstance(2).noise2f(x / 37f, y / 37f), 0.2f) * 2f;

            // 群系边缘：border（本群系权重 0..1）→ 高度缓坡拉回平地 68
            // 0.1.9：系数 2→5，边缘 fade 收窄（只在最靠边的地方淡出，不再出现一大片平云杉林）
            float edge = Math.min(1f, Math.max(0f, border * 5f));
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
