# RTGP-ChinaTerrain（RTGP-中国地形 / RTGP-CT）

把**中国地貌原型**做成 [RTGP-SkyRailway](https://github.com/bugedeyanzi/RTGP-SkyRailway) 的扩展群系：
横断岭谷、川中丘陵、喀斯特峰林、黄土高原、沙丘、雅丹、丹霞……（编号表 T01–T16 见 [docs/china-terrain-plan.md](docs/china-terrain-plan.md)）。

- Minecraft 1.12.2 · Forge · Outlands / Cleanroom
- 依赖：RTGP-SkyRailway **≥ 0.6.6**（`rtg`；启动时会检查版本，低于 0.6.6 直接报错）
- 群系 id 超过 255 时需要 **REID**（Roughly Enough IDs，modid `jeid`）

## 群系

| 编号 | 群系 | 注册名 |
|---|---|---|
| T01 | 横断山脉 | `minecraft:hengduan_mountains` |
| T02 | 川中丘陵 | `minecraft:sichuan_hills` |

## 状态
0.3.0：T03 川东平行岭谷（WARM weight 10、准 1D ridged 窄岭+宽谷（走向 ~17° NNE）、山高 ~160、谷底河、树照 T02）。0.2.7：T01 并入 0.1.15（RTG Taiga 树、无 border fade、双/三脊线网、谷底河（erodedNoise 覆盖）、weight 15、山上装饰 DecoChinaHengduanDecor）。0.2.6：T02 树种精简到 4 种——原版森林 52 + 枫 17 + 樱花 14 + 竹 17（删掉 pine/fir/willow/eucalyptus/jacaranda/redwood）。0.2.5：T02 树种混交——原版森林树 30（橡树/白桦/大橡树）+ BOP 70（pine 15 / fir 5 / maple 10 / cherry 8 / willow 7 / eucalyptus 8 / jacaranda 5 / redwood 2 / bamboo 10），DecoChinaSichuanTrees 按权重放（BOP 软联动，没装则退回原版树）；0.2.4：T02 地形改成两层平地（台地）—— 山脚 → 第一层 → 第二层 → 尖峰；0.2.3：T02 装饰改用 RTG 森林那套（useTreeManager + DecoCollectionForestTrees + DecoCollectionForest + Biomes.FOREST.decorate）；0.2.2：0.2.1：T02 川中丘陵改成「小而纵深、嵌在平原/森林里」（weight 2）——尖丘 + 半山腰平地；0.2.0：0.1.8：T01 地形 v5——450 格 ridged 骨架（主岭 + 分叉支脉）+ 0.1.5 平方剖面 + 窄平台（~18 格）+ 更宽谷底（68→~83，不低海平面）+ 边缘 border 缓坡；weight 50。见 [docs/china-terrain-plan.md](docs/china-terrain-plan.md)。

## 许可证
**RTGP-ChinaTerrain License 1.1（RTGPCT-1.1）** —— GPL-3.0 骨架 + Section 2a Excluded Parties。
详见 [LICENSE.txt](LICENSE.txt)。
