package rtgchinaterrain.biome;

import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;

/**
 * T03「川东平行岭谷」群系本体（0.3.0）。
 *
 * <p>注册名用 minecraft: 命名空间（原因同 T01/T02：RTG 的 RealisticBiomeBase.getConfigFile()
 * 只认 ModCompat.Mods 枚举里的命名空间）。
 * 亚热带湿润（温度 0.8 / 降雨 0.6）；一山一槽（窄条状平行岭 + 宽谷）。
 * 树/花草照 T02 0.2.6：DecoChinaSichuanTrees（原版森林 52 + 枫 17 + 樱花 14 + 竹 17）+ 花。
 */
public class BiomeChinaChuandong extends Biome {

    public BiomeChinaChuandong() {
        super(new Biome.BiomeProperties("Chuandong Parallel Ridges")
            .setTemperature(0.8F)
            .setRainfall(0.6F)
            .setBaseHeight(0.1F)
            .setHeightVariation(0.3F));

        this.setRegistryName(new ResourceLocation("minecraft", "chuandong_ridges"));

        this.topBlock = Blocks.GRASS.getDefaultState();
        this.fillerBlock = Blocks.DIRT.getDefaultState();

        this.decorator.treesPerChunk = 0;
        this.decorator.extraTreeChance = 0.0F;
        this.decorator.flowersPerChunk = 4;
        this.decorator.grassPerChunk = 10;
        this.decorator.deadBushPerChunk = 0;
        this.decorator.cactiPerChunk = 0;
        this.spawnableCreatureList.clear();
    }
}
