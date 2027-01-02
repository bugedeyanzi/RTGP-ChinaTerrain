# 中国地理 · 更新计划

RTGP-ChinaTerrain = RTGP-SkyRailway 的**扩展 mod**（独立仓库、独立 modid；不改 RTGP-SkyRailway 源码）。
每个 T 号 = 一个（或一组）新群系。

> 群系 id 超过 255 时需要 **REID**（Roughly Enough IDs，modid `jeid`）；id 在 256 以内时不需要。

## 编号表（T01–T16）

| 编号 | 地貌 | 代表地区 | 特征 | 游戏里怎么做 |
|---|---|---|---|---|
| **T01** | 横断岭谷 | 川西、滇西北 | 相对高差 2000~3000+，山脊尖、V 形深谷、南北平行、雪峰 | **ridged 噪声** + 方向场做「平行」+ 大振幅 |
| T02 | 川中丘陵 | 四川盆地中部 | 馒头山、相对高差 50~200、坡缓顶圆/顶平、密而连片 | 低振幅中频圆丘 + 偶尔方山台地 |
| **T03** | 川东平行岭谷 | 重庆—川东 | 一山一槽、窄条状平行岭 + 宽谷 | 定向一维 ridged 波 |
| ~~T04~~ | 云贵喀斯特 | 桂林、石林、贵州 | 峰林峰丛、洼地、天坑、溶洞 | Worley/Voronoi：F1 → 峰、空处 → 洼（不做） |
| ~~T05~~ | 黄土高原 | 陕甘宁 | 塬梁峁、台面被深沟切碎 | 高台面 + 反向 ridge 冲沟 + 陡坎（不做） |
| ~~T06~~ | 青藏高原 | 藏北、珠峰 | 大面积 4000+ 高原面 + 雪峰 | 大 base + 低频缓噪声 + 少量尖峰（不做） |
| ~~T07~~ | 西北沙丘 | 塔克拉玛干 | 沙垄、新月丘 | 定向 sin 波 + 噪声（不做） |
| ~~T08~~ | 雅丹 | 敦煌 | 垄槽相间、走向一致 | 定向拉长 ridge（不做） |
| ~~T09~~ | 丹霞 | 张掖、丹霞山 | 红色陡壁方山、石柱 | 台地平滑切平 + 陡坎（smoothstep）（不做） |
| T10 | 张家界峰林 | 张家界 | 石英砂岩细柱、近乎垂直 | Worley 细柱 + 陡直峰壁 |
| T11 | 东部平原 | 长江中下游、华北 | 低平、河网、残丘 | 低 base + 低起伏 |
| T12 | 河流峡谷 | 长江三峡、虎跳峡 | 河流深切、两壁陡立 | terrainCanyon 强化 + river 切谷 |
| T13 | 冰川雪峰 | 珠峰、各雪山 | 雪线以上冰雪带 | 高度雪线 + 峰顶 |
| T14 | 火山 | 五大连池、长白山 | 锥形山 + 火山口湖 | 径向锥 + 顶坑 |
| T15 | 盆地 | 四川盆地、塔里木 | 四周高、中间低平 | 大尺度低频负噪声 |
| T16 | 海岸地貌 | 东南沿海 | 岬角、海湾、沙滩、岩岸 | beach 逻辑 + 岩岸 |

## 进度

- [x] 仓库起步：LICENSE（RTGP-ChinaTerrain License 1.1 / RTGPCT-1.1）、README、本计划
- [x] 扩展 mod 骨架（RetroFuturaGradle，依赖 RTGP-SkyRailway ≥ 0.6.6 / `rtg`（0.6.6 起含 >255 修复；启动时检查版本），modid `rtgchinaterrain`）
- [x] T01 横断岭谷（0.1.15 / 0.2.7 并入主线，`minecraft:hengduan_mountains`）
- [x] T02 川中丘陵（0.2.6，`minecraft:sichuan_hills`）
- [x] T03 川东平行岭谷（0.3.0，`minecraft:chuandong_ridges`）
- ~~T04–T09~~ **不做**（详见下方「T04–T09 为什么不做了」）
- [ ] T10 …T16

## T04–T09 为什么不做了

| 编号 | 为什么不做 |
|---|---|
| T04 云贵喀斯特 | 原 RTGP 就能做到 |
| T05 黄土高原 | 恶地（Badlands）群系就是（可经 RTGP 微调，或干脆不调） |
| T06 青藏高原 | 得做得很大 → 不好做（不做） |
| T07 西北沙丘 | 恶地（Badlands）群系就是（可经 RTGP 微调，或干脆不调） |
| T08 雅丹 | 恶地（Badlands）群系就是（可经 RTGP 微调，或干脆不调） |
| T09 丹霞 | 恶地（Badlands）群系就是（可经 RTGP 微调，或干脆不调） |

## 做法（待细化）

4 个噪声原语：`ridged()`、定向拉伸、`worley()`、台地 smoothstep → 组合成各 T 号地形；
新群系注册流程：`Biome` → `ForgeRegistries.BIOMES` → `BiomeManager.addBiome` → `BiomeDictionary.addTypes` → RTG 的 `RealisticBiomeBase` 包装。
