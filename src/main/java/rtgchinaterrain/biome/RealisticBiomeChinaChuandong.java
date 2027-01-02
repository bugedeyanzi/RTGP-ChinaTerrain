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
import rtg.api.world.surface.SurfaceBase;
import rtg.api.world.terrain.TerrainBase;
import rtgchinaterrain.ChinaBiomeInit;
import rtgchinaterrain.deco.DecoChinaSichuanTrees;

/**
 * T03「川东平行岭谷」的 RTG 包装（RTGP-ChinaTerrain 0.3.0）。
 *
 * <p>川东（重庆一带）的背斜岭：窄、长、<b>平行</b>的条状山岭 + 宽谷（「一山一槽」），
 * 走向 NNE（~17°），不像 T01 那样分叉成网。
 */
public class RealisticBiomeChinaChuandong extends RealisticBiomeBase {

    public RealisticBiomeChinaChuandong() {
        super(ChinaBiomeInit.CHUANDONG, BeachType.NORMAL);
    }

    @Override
    public void initConfig() {
        this.getConfig().ALLOW_RIVERS.set(true);   // 谷底河（按 prof 加权切，见 Terrain）
        this.getConfig().ALLOW_SCENIC_LAKES.set(false);
        this.getConfig().addProperty(this.getConfig().SURFACE_MIX_BLOCK).set("");
        this.getConfig().addProperty(this.getConfig().SURFACE_MIX_FILLER_BLOCK).set("");
    }

    @Override
    public TerrainBase initTerrain() {
        return new TerrainChinaChuandong();
    }

    @Override
    public SurfaceBase initSurface() {
        return new SurfaceChinaChuandong(getConfig(), ChinaBiomeInit.CHUANDONG.topBlock, ChinaBiomeInit.CHUANDONG.fillerBlock);
    }

    @Override
    public void initDecos() {
        // 0.3.0：树/花照 T02 0.2.6 —— DecoChinaSichuanTrees（原版森林 52 + 枫 17 + 樱花 14 + 竹 17）+ 花
        this.addDeco(new DecoChinaSichuanTrees());
        this.addDecoCollection(new DecoCollectionForest(this.getConfig()));
    }

    @Override
    public boolean allowVanillaTrees() {
        return false;
    }

    /** 0.3.0：同 T01 —— 不让 RTG 的 erodedNoise 绕过 prof 门再切一刀。 */
    @Override
    public float erodedNoise(RTGWorld rtgWorld, int x, int y, float river, float border, float biomeHeight) {
        return biomeHeight;
    }

    /**
     * T03 川东平行岭谷地形（0.3.0）：准一维 ridged —— 窄岭 + 宽谷。
     *
     * <ul>
     *   <li>转向：θ ≈ 17°（NNE）→ s = 横岭、t = 沿岭</li>
     *   <li>n = simplex(s/550, t/(550×7)) → 沿岭拉长 7 倍 → 准 1D</li>
     *   <li>|n| &lt; 0.15 才是岭（窄岭），prof = (1 − |n|/0.15)²</li>
     *   <li>山高：raw 68 → 79..87 → 放大后 83 → 127..159（~160）</li>
     *   <li>河：同 T01 —— 只在谷底（prof 加权）切，erodedNoise 已覆盖</li>
     * </ul>
     */
    public static class TerrainChinaChuandong extends TerrainBase {

        /** 走向：NNE ~17°（rad） */
        private static final float AXIS_ANGLE = 0.30f;
        private static final float AXIS_COS = (float) Math.cos(AXIS_ANGLE);
        private static final float AXIS_SIN = (float) Math.sin(AXIS_ANGLE);

        /** 岭间距尺度（格） */
        private static final float SPAN = 550f;
        /** 沿岭方向拉伸（准 1D 噪声） */
        private static final float STRETCH = 7f;
        /** 岭线摆动幅度（格） */
        private static final float SWAY = 120f;
        /** 窄岭阈值：|n| < RIDGE_W 才是岭 */
        private static final float RIDGE_W = 0.15f;

        @Override
        public float generateNoise(RTGWorld rtgWorld, int x, int y, float border, float river) {

            final SimplexNoise sn = rtgWorld.simplexInstance(0);

            // ---- 转坐标：s = 横岭，t = 沿岭 ----
            float s = x * AXIS_COS - y * AXIS_SIN;
            final float t = x * AXIS_SIN + y * AXIS_COS;

            // 岭线摆动
            s += sn.noise2f(x / 1300f, y / 1300f) * SWAY;

            // ---- 准一维 ridged：t 拉伸 7 倍 → |n| 的零线 = 一条条平行岭线 ----
            final float n = sn.noise2f(s / SPAN, t / (SPAN * STRETCH));
            final float a = Math.abs(n);

            // 窄岭 + 宽谷
            final float prof;
            if (a >= RIDGE_W) {
                prof = 0f;
            } else {
                final float u = 1f - a / RIDGE_W;
                prof = u * u;
            }

            // 沿岭峰谷起伏（0..1）
            final float peak = 0.5f + 0.5f * rtgWorld.simplexInstance(3).noise2f(x / 300f, y / 300f);

            // 谷底 68 → 岭顶 79..87（raw）→ 放大后 83 → 127..159（~160）
            float h = 68f + prof * (11f + 8f * peak);

            // 小细节
            final float ridge2 = 1f - Math.abs(rtgWorld.simplexInstance(4).noise2f(x / 130f, y / 230f));
            h += ridge2 * ridge2 * 1.5f * (0.4f + 0.6f * peak);
            h += blendedHillHeight(rtgWorld.simplexInstance(1).noise2f(x / 90f, y / 90f), 0.2f) * 1.2f;

            // 0.3.0：河只在谷底切（同 T01 0.1.11）—— prof>=0.20 不切
            final float riverH = riverized(h, river);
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

    /** T03 表面：草地/土；陡崖露岩石（同 T02，无雪）。 */
    public static class SurfaceChinaChuandong extends SurfaceBase {

        public SurfaceChinaChuandong(BiomeConfig config, IBlockState top, IBlockState filler) {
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
