package rtgchinaterrain.biome;

import java.util.Random;

import net.minecraft.init.Biomes;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

/**
 * T02「川中丘陵」群系本体。
 *
 * <p>注册名同样用 minecraft: 命名空间（原因同 T01：RTG 的 RealisticBiomeBase.getConfigFile()
 * 只认 ModCompat.Mods 枚举里的命名空间）。
 * 亚热带湿润（温度 0.8 / 降雨 0.6）；小而纵深的群系（嵌在平原/森林里），
 * 山较尖 + 半山腰平地。0.2.2：装饰直接借原版森林群系（Biomes.FOREST.decorate）——
 * 树=森林同款（橡树 / 白桦 / 偶尔大橡树）+ 花 + 草。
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

        // 0.2.1：植物照平原/森林的自然装饰（vanilla BiomeDecorator）
        this.decorator.treesPerChunk = 4;       // 森林 10 / 平原 0 之间
        this.decorator.extraTreeChance = 0.05F; // 同平原
        this.decorator.flowersPerChunk = 4;     // 同平原
        this.decorator.grassPerChunk = 10;      // 同平原
        this.decorator.deadBushPerChunk = 0;
        this.decorator.cactiPerChunk = 0;
        this.spawnableCreatureList.clear();
    }

    /**
     * 0.2.2：装饰直接借原版森林群系（Biomes.FOREST.decorate）。
     *
     * <p>玩家反馈：T02 的树太单一（只有橡树/大橡树）、太小太稀、没有花 ——
     * 直接调森林的 decorate()，树用森林的 getRandomTreeFeature（橡树/白桦/大橡树混搭），
     * 花、草、双植也和森林一样。
     */
    @Override
    public void decorate(World worldIn, Random rand, BlockPos pos) {
        Biomes.FOREST.decorate(worldIn, rand, pos);
    }
}
