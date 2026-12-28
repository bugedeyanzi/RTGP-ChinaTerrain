package rtgchinaterrain;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;

/**
 * RTGP-ChinaTerrain —— RTGP-SkyRailway 的中国地貌扩展 mod（独立仓库；不改 rtg 的源码）。
 */
@Mod(modid = RTGPChinaTerrain.MODID,
     name = RTGPChinaTerrain.NAME,
     version = RTGPChinaTerrain.VERSION,
     dependencies = "required-after:forge@[14.23.5.2847,);required-after:rtg;")
public class RTGPChinaTerrain {

    public static final String MODID = "rtgchinaterrain";
    public static final String NAME = "RTGP-ChinaTerrain";
    public static final String VERSION = "0.1.1";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ChinaBiomeInit.preInit();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ChinaBiomeInit.postInit();
    }
}
