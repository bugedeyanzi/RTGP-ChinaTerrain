package rtgchinaterrain;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;

/**
 * RTGP-ChinaTerrain —— RTGP-SkyRailway 的中国地貌扩展 mod（独立仓库；不改 rtg 的源码）。
 *
 * <p>要求 RTGP-SkyRailway ≥ 0.6.6（0.6.6 起才带 >255 群系 id 的修复）。
 * @Mod 的 dependencies 字符串先让 FML 拦一道；preInit 里再手动查一次版本
 * （旧命名 9.1.0-0.6.x 这类版本号会被这一步拦住）。
 */
@Mod(modid = RTGPChinaTerrain.MODID,
     name = RTGPChinaTerrain.NAME,
     version = RTGPChinaTerrain.VERSION,
     dependencies = "required-after:forge@[14.23.5.2847,);required-after:rtg@[0.6.6,);")
public class RTGPChinaTerrain {

    public static final String MODID = "rtgchinaterrain";
    public static final String NAME = "RTGP-ChinaTerrain";
    public static final String VERSION = "0.1.13";

    /** 需要的最低 RTGP-SkyRailway 版本。 */
    public static final String MIN_RTG_VERSION = "0.6.6";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        requireRtgVersion();
        ChinaBiomeInit.preInit();
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        ChinaBiomeInit.postInit();
    }

    /** 运行期版本检测：RTGP-SkyRailway 必须 ≥ 0.6.6，低于就抛错。 */
    private static void requireRtgVersion() {

        final ModContainer rtg = Loader.instance().getIndexedModList().get("rtg");
        final String version = (rtg != null) ? rtg.getVersion() : null;

        if (!isAtLeast(version, MIN_RTG_VERSION)) {
            throw new RuntimeException(
                "RTGP-ChinaTerrain requires RTGP-SkyRailway " + MIN_RTG_VERSION + " or newer (found: " + version + "). "
                    + "0.6.6 起才有 >255 群系 id 的修复，旧版请先升级 RTGP-SkyRailway。");
        }

        ChinaBiomeInit.LOGGER.info("[RTGP-ChinaTerrain] RTGP-SkyRailway {} >= {} OK", version, MIN_RTG_VERSION);
    }

    /**
     * 简易版本比较（major.minor.patch）：version ≥ minimum 返回 true。
     * 旧命名（以 "9.1.0-" 开头，如 9.1.0-0.6.4）一律视为过旧 —— 那时还没有 >255 修复。
     */
    private static boolean isAtLeast(String version, String minimum) {

        if (version == null) {
            return false;
        }
        final String v = version.trim();
        if (v.isEmpty() || v.startsWith("9.1.0-")) {
            return false;
        }

        final int[] a = parse(v);
        final int[] b = parse(minimum);
        for (int i = 0; i < 3; i++) {
            if (a[i] != b[i]) {
                return a[i] > b[i];
            }
        }
        return true;
    }

    private static int[] parse(String version) {
        final int[] n = new int[3];
        final String[] parts = version.split("[^0-9]+");
        for (int i = 0; i < 3 && i < parts.length; i++) {
            try {
                n[i] = Integer.parseInt(parts[i]);
            } catch (NumberFormatException ignored) {
                n[i] = 0;
            }
        }
        return n;
    }
}
