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

## 状态
0.1.15：T01 山上装饰（DecoChinaHengduanDecor：BOP 灌木 + 巨石 + 随机灰化土单块）。0.1.14：T01 weight 50→15（不再独霸 COOL 池）。0.1.13：T01 覆盖 erodedNoise → 不让 RTG 二次切山（修 0.1.12 大峡谷）。0.1.12：T01 三套脊线成网（主岭 + ±35° 两条支脉，支脉更密）+ 额外河网（cellular 1 号实例，格距 700）。0.1.11：T01 河流只在谷底切（riverized 按 prof 加权，prof≥0.20 不切山）。0.1.10：T01 双 ridged 骨架（南北主岭 + 35° 支脉成角）+ 山水各半 + RTG 河流 + 去 border fade。0.1.9：T01 树换成 RTG Taiga 那套（DecoCollectionTaigaTrees + DecoCollectionTaiga，allowVanillaTrees=false）；边缘 border fade 收窄（2→5）。0.1.8：T01 地形 v5——450 格 ridged 骨架（主岭 + 分叉支脉）+ 0.1.5 平方剖面 + 窄平台（~18 格）+ 更宽谷底（68→~83，不低海平面）+ 边缘 border 缓坡；weight 50。见 [docs/china-terrain-plan.md](docs/china-terrain-plan.md)。

## 许可证
**RTGP-ChinaTerrain License 1.1（RTGPCT-1.1）** —— GPL-3.0 骨架 + Section 2a Excluded Parties。
详见 [LICENSE.txt](LICENSE.txt)。
