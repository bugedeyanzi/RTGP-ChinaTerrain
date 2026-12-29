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
0.1.7：T01 地形 v4——ridged 骨架（主岭 + 分叉支脉相连）+ 宽脊平台 + smoothstep 缓坡 + 谷底低于海平面（河谷有水）+ 群系边缘缓坡回平地 68；weight 50。见 [docs/china-terrain-plan.md](docs/china-terrain-plan.md)。

## 许可证
**RTGP-ChinaTerrain License 1.1（RTGPCT-1.1）** —— GPL-3.0 骨架 + Section 2a Excluded Parties。
详见 [LICENSE.txt](LICENSE.txt)。
