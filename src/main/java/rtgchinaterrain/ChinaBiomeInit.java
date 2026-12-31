package rtgchinaterrain;

import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import rtg.api.RTGAPI;
import rtgchinaterrain.biome.BiomeChinaHengduan;
import rtgchinaterrain.biome.RealisticBiomeChinaHengduan;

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

    private ChinaBiomeInit() {
    }

    public static void preInit() {

        HENGDUAN = new BiomeChinaHengduan();
        ForgeRegistries.BIOMES.register(HENGDUAN);

        final int id = Biome.getIdForBiome(HENGDUAN);

        // 进 GenLayerBiome 的抽签池（Outlands 的 GenLayerBiome 读 BiomeManager.getBiomes(type)）
        BiomeManager.addBiome(BiomeManager.BiomeType.COOL, new BiomeManager.BiomeEntry(HENGDUAN, 15)); // 0.1.14: 50→15（原版 COOL 池 forest/extremeHills/taiga/plains 各 10 → 15 占 ~27%，不再独霸）

        // BiomeAnalyzer 的 flag 系统（LAND 等）按 BiomeDictionary 类型判断
        BiomeDictionary.addTypes(HENGDUAN,
            BiomeDictionary.Type.MOUNTAIN,
            BiomeDictionary.Type.HILLS,
            BiomeDictionary.Type.COLD);

        LOGGER.info("[RTGP-ChinaTerrain] registered biome {} (id={})", HENGDUAN.getRegistryName(), id);
    }

    public static void postInit() {
        if (HENGDUAN != null) {
            RTGAPI.addRTGBiomes(new RealisticBiomeChinaHengduan());
            LOGGER.info("[RTGP-ChinaTerrain] added RealisticBiome for {}", HENGDUAN.getRegistryName());
        }
    }
}
