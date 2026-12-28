package rtgchinaterrain.biome;

import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;

/**
 * T01「横断山脉」群系本体。
 *
 * <p>注册名用 minecraft: 命名空间 —— 因为 RTG 的 RealisticBiomeBase.getConfigFile() 只认
 * ModCompat.Mods 枚举里的命名空间（没有 rtg / rtgchinaterrain），用别的命名空间会在构造时报 NPE。
 * 显示名仍然是 "Hengduan Mountains"。
 *
 * <p>温度用 0.25F —— 原版 BiomeProperties.setTemperature 禁止 0.1~0.2 区间（"because of snow"，会直接抛 IllegalArgumentException）。
 */
public class BiomeChinaHengduan extends Biome {

    public BiomeChinaHengduan() {
        super(new Biome.BiomeProperties("Hengduan Mountains")
            .setTemperature(0.25F)
            .setRainfall(0.4F)
            .setBaseHeight(1.3F)
            .setHeightVariation(0.5F));

        this.setRegistryName(new ResourceLocation("minecraft", "hengduan_mountains"));

        this.topBlock = Blocks.GRASS.getDefaultState();
        this.fillerBlock = Blocks.DIRT.getDefaultState();

        this.decorator.treesPerChunk = 0;
        this.decorator.flowersPerChunk = 0;
        this.decorator.grassPerChunk = 0;
        this.decorator.deadBushPerChunk = 0;
        this.decorator.cactiPerChunk = 0;
        this.spawnableCreatureList.clear();
    }
}
