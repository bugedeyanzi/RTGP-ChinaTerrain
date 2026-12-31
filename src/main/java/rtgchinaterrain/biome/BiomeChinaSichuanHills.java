package rtgchinaterrain.biome;

import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;

/**
 * T02「川中丘陵」群系本体。
 *
 * <p>注册名同样用 minecraft: 命名空间（原因同 T01：RTG 的 RealisticBiomeBase.getConfigFile()
 * 只认 ModCompat.Mods 枚举里的命名空间）。
 * 亚热带湿润（温度 0.8 / 降雨 0.6）；小而纵深的群系（嵌在平原/森林里），
 * 山较尖 + 半山腰平地。
 * 0.2.5：树由 DecoChinaSichuanTrees 按权重混种（原版森林树 30 + BOP 树/竹 70）；
 * 花/草还是 vanilla BiomeDecorator（treesPerChunk=0 → 原版树不放）。
 */
public class BiomeChinaSichuanHills extends Biome {

    public BiomeChinaSichuanHills() {
        super(new Biome.BiomeProperties("Sichuan Hills")
            .setTemperature(0.8F)
            .setRainfall(0.6F)
            .setBaseHeight(0.1F)
            .setHeightVariation(0.3F));

        this.setRegistryName(new ResourceLocation("minecraft", "sichuan_hills"));

        this.topBlock = Blocks.GRASS.getDefaultState();
        this.fillerBlock = Blocks.DIRT.getDefaultState();

        // 0.2.5：树交给 DecoChinaSichuanTrees 自己按权重放；这里只留花 / 草
        this.decorator.treesPerChunk = 0;
        this.decorator.extraTreeChance = 0.0F;
        this.decorator.flowersPerChunk = 4;     // 同平原
        this.decorator.grassPerChunk = 10;      // 同平原
        this.decorator.deadBushPerChunk = 0;
        this.decorator.cactiPerChunk = 0;
        this.spawnableCreatureList.clear();
    }
}
