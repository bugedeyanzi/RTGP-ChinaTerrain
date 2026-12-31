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
import rtgchinaterrain.deco.DecoChinaHengduanDecor;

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
        this.getConfig().ALLOW_RIVERS.set(true);   // 0.1.10: 打开 RTG 河流系统 → riverized 在谷底切河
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

        // 0.1.15：山上装饰（点缀）—— BOP 灌木 + 巨石 + 随机灰化土单块
        this.addDeco(new DecoChinaHengduanDecor());
    }

    @Override
    public boolean allowVanillaTrees() {
        return false;
    }

    /**
     * 0.1.13：不让 RTG 在 generateNoise 之后再切一刀。
     *
     * <p>newrNoise 会在 generateNoise 返回后调 erodedNoise(river, border, terrainNoise)，
     * 它不看我们在 generateNoise 里按 prof 加权的「只在谷底切河」限制 → 会把山再次劈开
     * （0.1.12 的垂直大峡谷、底下还没河，就是它干的）。这里直接原样返回：
     * 河只由我们自己的 riverized（按 prof 加权、只在谷底）来切。
     */
    @Override
    public float erodedNoise(RTGWorld rtgWorld, int x, int y, float river, float border, float biomeHeight) {
        return biomeHeight;
    }

    /**
     * T01 横断地形（0.1.10）：
     * <ul>
     *   <li><b>主岭</b>：南北长轴（NS 拉伸 3.6）的 ridged 骨架；</li>
     *   <li><b>支脉</b>：旋转 ~35° 的第二套 ridged 骨架（尺度小一号）；</li>
     *   <li>取两者较小值 → 主岭与支脉<b>相交成角</b>、连成网；</li>
     *   <li>山/谷 ≈ 对半（R1=0.60，≈54% 面积 prof>0.5）；</li>
     *   <li>谷底用 RTG 河流系统（ALLOW_RIVERS=true → riverized；0.1.11 起按 prof 加权，只在谷底切、不切山）；</li>
     *   <li>去掉 border 边缘 fade —— 边缘也是岭谷。</li>
     * </ul>
     */
    public static class TerrainChinaHengduan extends TerrainBase {

        /** 主岭骨架尺度（格） */
        private static final float RIDGE_SPAN = 450f;
        /** 南北向拉伸（主岭长轴） */
        private static final float NS_STRETCH = 3.6f;
        /** 走向摆动幅度（格） */
        private static final float SWAY = 120f;

        /** 支脉：与主岭夹角 ~35° */
        private static final float BRANCH_ANGLE = 0.62f;
        private static final float BRANCH_COS = (float) Math.cos(BRANCH_ANGLE);
        private static final float BRANCH_SIN = (float) Math.sin(BRANCH_ANGLE);
        private static final float BRANCH_SPAN = 260f;   // 0.1.12: 320→260（支脉更密）
        private static final float BRANCH_STRETCH = 2.6f;

        /** 第二条支脉：-35°（0.1.12：三套脊线一起织成网 → 分支多又连上） */
        private static final float BRANCH2_ANGLE = -0.62f;
        private static final float BRANCH2_COS = (float) Math.cos(BRANCH2_ANGLE);
        private static final float BRANCH2_SIN = (float) Math.sin(BRANCH2_ANGLE);
        private static final float BRANCH2_SPAN = 300f;
        private static final float BRANCH2_STRETCH = 2.6f;

        /** 0.1.12：额外河网（cellular 格距，越小河越多；RTG 河 ~975） */
        private static final double EXTRA_RIVER_SEP = 700d;
        /** 额外河网的河宽阈值（borderDistance） */
        private static final float EXTRA_RIVER_WIDTH = 0.032f;

        /** 窄平台：|n| ≤ 0.02 */
        private static final float CREST_R0 = 0.02f;
        /** 坡脚：|n| ≥ 0.60 → 谷底 */
        private static final float CREST_R1 = 0.60f;

        public TerrainChinaHengduan() {
        }

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // ---- 主岭：南北长轴 ----
            final float sway = sn.noise2f(x / 1200f, y / 1200f) * SWAY;
            final float rMain = Math.abs(sn.noise2f(
                (x + sway) / RIDGE_SPAN,
                y / (RIDGE_SPAN * NS_STRETCH)));

            // ---- 支脉：旋转 35° 的 ridged 骨架 ----
            final float bx = x * BRANCH_COS + y * BRANCH_SIN;
            final float by = -x * BRANCH_SIN + y * BRANCH_COS;
            final float rBranch = Math.abs(rtgWorld.simplexInstance(5).noise2f(
                bx / BRANCH_SPAN,
                by / (BRANCH_SPAN * BRANCH_STRETCH)));

            // ---- 第二条支脉：-35° 的 ridged 骨架（0.1.12）----
            final float cx = x * BRANCH2_COS + y * BRANCH2_SIN;
            final float cy = -x * BRANCH2_SIN + y * BRANCH2_COS;
            final float rBranch2 = Math.abs(rtgWorld.simplexInstance(6).noise2f(
                cx / BRANCH2_SPAN,
                cy / (BRANCH2_SPAN * BRANCH2_STRETCH)));

            // ---- 并：取较小值 → 三套脊线相交成角、连成网 ----
            final float r = Math.min(Math.min(rMain, rBranch), rBranch2);

            // 剖面：窄平台 → 0.1.5 同款平方坡 → 谷底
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

            // 谷底 68 → 脊顶 98..130（raw）
            float h = 68f + prof * (30f + 32f * peak);

            // 第二层小脊（更碎），给山体加锯齿
            final float ridge2 = 1f - Math.abs(rtgWorld.simplexInstance(4).noise2f(x / 130f, y / 230f));
            h += ridge2 * ridge2 * 6f * (0.4f + 0.6f * peak);

            // 中频 / 高频细节（0.1.5 同款）
            h += blendedHillHeight(rtgWorld.simplexInstance(1).noise2f(x / 90f, y / 90f), 0.2f) * 4f;
            h += blendedHillHeight(rtgWorld.simplexInstance(2).noise2f(x / 37f, y / 37f), 0.2f) * 2f;

            // 0.1.10: 去掉 border 边缘 fade —— 边缘也是岭谷

            // 0.1.12: 额外河网（T01 专用）—— 用 RTGWorld 的 cellular 噪声（1 号实例；RTG 自己的河用 0 号）
            // 格距 700（RTG 河 ~975）→ 河更多、分支更多；仍然只在谷底切（下面 riverW 管着）
            final double bd = rtgWorld.cellularInstance(1).eval2D(x / EXTRA_RIVER_SEP, y / EXTRA_RIVER_SEP).borderDistance();
            float riverEff = river;
            if (bd < EXTRA_RIVER_WIDTH) {
                final float extraRiver = (float) (bd / EXTRA_RIVER_WIDTH);   // 0=河心 → 1=河边
                riverEff = Math.min(riverEff, extraRiver);
            }

            // 0.1.11: 河只在谷底切 —— 按 prof 加权：
            // 谷底（prof≤0.02）全量 riverized，prof≥0.20 完全不切（不许切山）
            final float riverH = riverized(h, riverEff);
            final float riverW = 1f - smoothstep(0.02f, 0.20f, prof);
            return h + (riverH - h) * riverW;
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
