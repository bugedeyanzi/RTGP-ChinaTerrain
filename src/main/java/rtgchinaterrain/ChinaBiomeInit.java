package rtgchinaterrain;

import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import rtg.api.RTGAPI;
import rtgchinaterrain.biome.BiomeChinaChuandong;
import rtgchinaterrain.biome.BiomeChinaHengduan;
import rtgchinaterrain.biome.BiomeChinaSichuanHills;
import rtgchinaterrain.biome.RealisticBiomeChinaChuandong;
import rtgchinaterrain.biome.RealisticBiomeChinaHengduan;
import rtgchinaterrain.biome.RealisticBiomeChinaSichuanHills;

/**
 * RTGP-ChinaTerrain 的群系注册入口。
 *
 * <p>preInit：注册 Biome 本体 + BiomeManager + BiomeDictionary；
 * postInit：造 RealisticBiome 包装并 {@link RTGAPI#addRTGBiomes}（放在 rtg 自己的 postInit 之后）。
 */
public final class ChinaBiomeInit {

    public static final Logger LOGGER = LogManager.getLogger("RTGP-ChinaTerrain");

    /** T01 横断山脉。 */
    public static Biome HENGDUAN;

    /** T02 川中丘陵。 */
    public static Biome SICHUAN_HILLS;

    /** T03 川东平行岭谷。 */
    public static Biome CHUANDONG;

    private ChinaBiomeInit() {
    }

    public static void preInit() {

        HENGDUAN = new BiomeChinaHengduan();
        ForgeRegistries.BIOMES.register(HENGDUAN);

        final int id = Biome.getIdForBiome(HENGDUAN);

        // 进 GenLayerBiome 的抽签池（Outlands 的 GenLayerBiome 读 BiomeManager.getBiomes(type)）
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(HENGDUAN, 15)); // 0.2.7: 50→15（并入 0.1.15；原版 COOL 池 4×10 → 15 占 ~27%）

        // BiomeAnalyzer 的 flag 系统（LAND 等）按 BiomeDictionary 类型判断
        BiomeDictionary.addTypes(HENGDUAN,
            BiomeDictionary.Type.MOUNTAIN,
            BiomeDictionary.Type.HILLS,
            BiomeDictionary.Type.COLD);

        LOGGER.info("[RTGP-ChinaTerrain] registered biome {} (id={})", HENGDUAN.getRegistryName(), id);

        // ---- T02 川中丘陵 ----
        SICHUAN_HILLS = new BiomeChinaSichuanHills();
        ForgeRegistries.BIOMES.register(SICHUAN_HILLS);

        final int id2 = Biome.getIdForBiome(SICHUAN_HILLS);

        // 亚热带湿润 → WARM 池；0.2.1: weight 40→2 —— 小群系（80x80 / 80x160 那种），嵌在平原/森林里
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(SICHUAN_HILLS, 2));

        BiomeDictionary.addTypes(SICHUAN_HILLS,
            BiomeDictionary.Type.HILLS,
            BiomeDictionary.Type.PLAINS);
        // 0.2.0: T02 川中丘陵
        LOGGER.info("[RTGP-ChinaTerrain] registered biome {} (id={})", SICHUAN_HILLS.getRegistryName(), id2);

        // ---- T03 川东平行岭谷 ----
        CHUANDONG = new BiomeChinaChuandong();
        ForgeRegistries.BIOMES.register(CHUANDONG);

        final int id3 = Biome.getIdForBiome(CHUANDONG);

        // 亚热带湿润 → WARM 池；0.3.0: weight 10（中等大小）
        BiomeManager.addBiome(BiomeManager.BiomeType.WARM, new BiomeManager.BiomeEntry(CHUANDONG, 10));

        BiomeDictionary.addTypes(CHUANDONG,
            BiomeDictionary.Type.MOUNTAIN,
            BiomeDictionary.Type.HILLS);

        LOGGER.info("[RTGP-ChinaTerrain] registered biome {} (id={})", CHUANDONG.getRegistryName(), id3);
    }

    public static void postInit() {
        if (HENGDUAN != null) {
            RTGAPI.addRTGBiomes(new RealisticBiomeChinaHengduan());
            LOGGER.info("[RTGP-ChinaTerrain] added RealisticBiome for {}", HENGDUAN.getRegistryName());
        }
        if (SICHUAN_HILLS != null) {
            RTGAPI.addRTGBiomes(new RealisticBiomeChinaSichuanHills());
            LOGGER.info("[RTGP-ChinaTerrain] added RealisticBiome for {}", SICHUAN_HILLS.getRegistryName());
        }
        if (CHUANDONG != null) {
            RTGAPI.addRTGBiomes(new RealisticBiomeChinaChuandong());
            LOGGER.info("[RTGP-ChinaTerrain] added RealisticBiome for {}", CHUANDONG.getRegistryName());
        }
    }
}
