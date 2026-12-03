# 禁忌魔法:涅槃重生 / Forbidden Magic Reborn

![Forge](https://img.shields.io/badge/Forge-1.12.2--14.23.5.2860-blue) ![License](https://img.shields.io/badge/License-WTFPL-green) ![MC](https://img.shields.io/badge/Minecraft-1.12.2-red)

---

## 项目介绍 / Introduction

禁忌魔法:涅槃重生（Forbidden Magic Reborn）是将 SpitefulFox 的经典模组 **禁忌魔法（Forbidden Magic）** 移植到 **Minecraft 1.12.2** 的重生版本。原作基于神秘时代 4（Thaumcraft 4 / 1.7.10），本移植以 **FOREVA**（Thaumcraft 4 的 1.12.2 移植版）为主模组，将禁忌魔法的物品、方块、附魔、研究、植物魔法（Botania）联动等内容逐项按原作者源码核对移植。

Forbidden Magic Reborn is a revival port of SpitefulFox's classic mod **Forbidden Magic** to **Minecraft 1.12.2**. The original was built on Thaumcraft 4 (1.7.10); this port targets **FOREVA** (the 1.12.2 Thaumcraft 4 port) as its host mod, and every item, block, enchantment, research entry and Botania crossover was ported line-by-line against the original author's source code.

核心内容 / Highlights:

- 七宗罪黑暗要素与七宗罪碎片（Seven deadly sin aspects and shards）
- 八个黑暗附魔，经渗透祭坛获取（Eight dark enchantments, applied via the Infusion Altar）
- 炼狱 / 腐化 / 亵渎杖芯，腐化之树等腐化生态（Infernal / Tainted / Profane wand rods, tainted tree line）
- 暴怒之笼、奥法蛋糕、下界之星方块等方块（Wrath cage, Arcane cake, Nether star block, etc.）
- 植物魔法联动：活木 / 梦之木杖部件与三朵功能花（Botania crossover: livingwood / dreamwood wand parts and three mystery flowers）
- 完整的魔导手册研究树，含 26 项研究（Full thaumonomicon research tree with 26 entries）

---

## 项目图片 / Screenshots

### 物品图鉴 / Item gallery

![创造物品栏物品总览 Creative inventory overview](pictrue/item1.png)

![快捷栏 Hotbar](pictrue/item2.png)

### 游戏实拍 / In-game shots

![暴怒之笼 Wrath Cage](pictrue/item3.png)

![腐化之树与暗影玫瑰 Tainted tree and umbral roses](pictrue/item4.png)

---

## 已实现物品 / Implemented Items

以下为创造物品栏中全部物品与方块 / All items and blocks available in the creative inventory:

### 材料 / Materials

| 名字 Name | 用途 Purpose | 获取途径 Obtainment |
|---|---|---|
| 暴怒碎片 Wrath Shard | 附魔与合成材料（暴怒之笼、炼狱杖柄等） Enchanting & crafting | 下界击杀敌对生物概率掉落，概率随攻击力与锋利 / 亡灵杀手提升 Chance drop on Nether hostiles, scaled by attack damage, Sharpness / Smite |
| 妒忌碎片 Envy Shard | 合成材料 Crafting material | 击杀僵尸猪人概率掉落 Chance drop from zombified piglins |
| 腐化碎片 Taint Shard | 合成腐化装备 Crafting tainted gear | 净化铲挖掘腐化方块概率结晶 Crystallization when the Purifying Shovel digs tainted blocks |
| 傲慢碎片 Pride Shard | 合成材料 Crafting material | 下界任意 Boss 死亡概率掉落 Chance drop when a boss dies in the Nether |
| 欲望碎片 Lust Shard | 合成材料 Crafting material | 下界受到其他玩家伤害时概率掉落（攻击者持马鞭概率更高） Chance drop while hurt by another player in the Nether (riding crop boosts it) |
| 怠惰碎片 Sloth Shard | 合成材料 Crafting material | 下界中被非玩家来源杀死的敌对生物概率掉落 Chance drop from Nether hostiles killed by non-player sources |
| 贪婪碎片 Greed Shard | 合成材料 Crafting material | 下界用抢夺武器击杀敌对生物概率掉落 Chance drop from Nether hostiles killed with a Looting weapon |
| 饕餮碎片 Gluttony Shard | 可食用；进食繁殖 Edible; eating breeds more | 进食任意食物时概率获得 Chance drop when eating any food |
| 绿宝石碎片 Emerald Fragment | 合成材料 Crafting material | 极限丘陵击杀蠹虫高概率掉落（其他生物群系低概率） Silverfish kill drop, frequent in Extreme Hills, rare elsewhere |
| 暗影墨水 Umbral Ink | 书写 / 染色材料，含 Tenebrae 要素 Scribing / dye material, carries Tenebrae | 暗影玫瑰合成 Crafted from the Umbral Rose |
| 腐血碎片 Tainted Blood Chunk | 合成材料 Crafting material | 虚弱 III 下击杀腐化生物概率掉落 Chance drop on killing a tainted mob under Weakness III |
| 魔钢粒 Manasteel Nugget | 合成惰性魔钢杖端 Crafting inert manasteel caps | 奥术工作台 / Botania Arcane crafting / Botania |
| 元素钢粒 Elementium Nugget | 合成惰性元素钢杖端 Crafting inert elementium caps | 奥术工作台 / Botania Arcane crafting / Botania |

### 法杖部件 / Wand Parts

| 名字 Name | 用途 Purpose | 获取途径 Obtainment |
|---|---|---|
| 腐化杖柄 Tainted Rod | 法杖杖柄，智能回复 Vis Wand rod, self-recharging vis | 注魔台合成 Infusion crafting |
| 炼狱杖柄 Infernal Rod | 法杖杖柄，自带充能 Wand rod, self-charging | 注魔台合成 Infusion crafting |
| 渎神杖柄 Profane Rod | 法杖杖柄，契约机制 Wand rod with a contract mechanic | 注魔台合成（需 Lust 研究） Infusion crafting (Lust research) |
| 活木杖柄 / 休眠活木杖柄 Livingwood Rod / Dormant Livingwood Rod | 消耗背包 Botania 魔力自我充能（容量 100） Drains Botania mana from your inventory (100 vis) | 注魔（惰性版）→ 魔力池 10000 mana 激活 Infusion (inert) → awakened in a Mana Pool for 10,000 mana |
| 梦之木杖柄 / 休眠梦之木杖柄 Dreamwood Rod / Silent Dreamwood Rod | 同上，容量 100 Same, 100 vis | 同上（梦之木） Same (dreamwood) |
| 梦之木杖芯 Dreamwood Staff Core | 法杖（staff）杖芯，容量 250，可镶符文 Staff core, 250 vis, accepts runes | 奥术工作台合成 Arcane crafting |
| 泰拉钢 / 魔钢 / 惰性魔钢 / 元素钢 / 惰性元素钢杖端 Terrasteel / Manasteel / Inert Manasteel / Elementium / Inert Elementium Cap | 法杖杖端（减耗 / 增耗不同） Wand caps (varying cost modifiers) | 魔钢 / 元素钢：奥术合成 → 魔力池或注魔激活；泰拉钢：普通合成 Manasteel / elementium: arcane craft → pool / infusion; terrasteel: normal crafting |
| 镶嵌奥利哈康杖端宇宙中子权杖 Orichalcum-Studded Cosmic Neutronium Sceptre | 创造专属：容量 13501，每 tick 六要素回满，90% Vis 减免 Creative-only: 13,501 vis, refills every tick, 90% vis discount | 仅创造物品栏（神秘时代分页） Creative inventory only (thaumcraft tab) |

### 工具与饰品 / Tools & Trinkets

| 名字 Name | 用途 Purpose | 获取途径 Obtainment |
|---|---|---|
| 净化铲 Shovel of the Purifier | 挖掘腐化方块，右键净化咒波（概率掉腐化碎片） Digs tainted blocks, right-click cleanses flux (chance of taint shards) | 注魔台合成 Infusion crafting |
| 畸变镐 Pickaxe of Distortion | 挖掘等级 5（可采黑曜石），材质速度仅作用于镐类方块 Harvest level 5 (obsidian+), material speed only on pickaxe-tier blocks | 注魔台合成 Infusion crafting |
| 啄颅斧 Axe of the Skulltaker | 攻击附带斩首效果（掉生物头颅） Beheading bonus (drops mob heads) | 注魔台合成 Infusion crafting |
| 避役镐 / 铲 / 斧 / 剑 Chameleon Pickaxe / Shovel / Axe / Sword | 潜行右键四形态切换，可附黑暗附魔 Sneak-right-click to morph between four forms; accepts dark enchantments | 注魔台合成（四种注魔） Infusion crafting (four recipes) |
| 妖魔之叉 Diabolist Fork | 调校暴怒之笼、印刻留影水晶、切换笼子燃料 Calibrates the wrath cage, imprints mob crystals, cycles cage fuel | 注魔台合成 Infusion crafting |
| 马鞭 Riding Crop | 鞭策生物；配合苦痛项圈提升欲望碎片掉率 Whips mobs; boosts Lust shard drops with the Collar of Pain | 普通合成 Normal crafting |
| 空白 / 印刻留影水晶 Blank / Imprinted Mob Crystal | 印刻生物物种（42 种），用于调校暴怒之笼 Imprints a species (42 accepted) for the wrath cage | 坩埚合成（钻石 + 心智 / 能量要素）→ 手持妖魔之叉击杀对应生物印刻 Crucible crafting → imprint by killing a mob with the fork |
| 水晶笔与墨 Crystal Scribing Tools | 水晶书写工具（研究用） Crystal scribing tools (for research) | 奥术工作台合成 Arcane crafting |
| 元始笔与墨 Primal Scribing Tools | 元始书写工具（研究用） Primal scribing tools (for research) | 奥术工作台合成（元始珍珠） Arcane crafting (primal pearl) |
| 法杖核心：闪烁 Wand Focus: Blink | 瞬移 128 格，支持地狱火 / 潘多魔尼姆升级 Teleport up to 128 blocks; hellfire / pandemonium upgrades | 注魔台合成 Infusion crafting |
| 滋养指环 Ring of Nutrition | 佩戴时每餐额外回复 2 点饥饿值与 2 点饱和度 Each meal grants 2 extra hunger and 2 saturation | 奥术工作台合成 Arcane crafting |
| 苦痛项圈 Collar of Pain | 项链栏：受伤害充能六要素（每点伤害 3 次随机 +1 vis），自动喂养法杖 Amulet slot: damage charges random aspects (3 rolls per point), feeds carried wands | 注魔台合成 Infusion crafting |

### 方块 / Blocks

| 名字 Name | 用途 Purpose | 获取途径 Obtainment |
|---|---|---|
| 暴怒之笼 Wrath Cage | 玩家版刷怪笼：留影水晶调校物种，持续生成，红石暂停，笼内生物可见 Player-built spawner: calibrate with a mob crystal, redstone pauses it, caged mob visible inside | 注魔台合成 Infusion crafting |
| 奥法蛋糕 Arcane Cake | 12 片可食用，放置后随时间自我修复 Edible in 12 slices, self-repairs over time | 注魔台合成 Infusion crafting |
| 下界之星方块 Nether Star Block | 信标基座，合成材料 Beacon base, crafting material | 普通合成（下界之星） Normal crafting |
| 腐化木头 / 木板 / 树叶 / 树苗 Tainted Log / Planks / Leaves / Sapling | 腐化树系：木板可烧六重煤炭 Tainted tree: planks smelt into sixfold coal | 树苗种植生长（坩埚合成树苗） Grow from saplings (crucible-crafted sapling) |
| 腐化石头 / 腐化石砖 Tainted Stone / Brick | 建筑材料（砖 = 石 × 4） Building blocks (bricks = stone × 4) | 奥术工作台（8 石 + 腐化产物 = 9） Arcane crafting |
| 暗影玫瑰丛 / 暗影玫瑰 Umbral Rose Bush / Umbral Rose | 装饰与暗影墨水原料 Decoration and umbral ink source | 坩埚合成（牡丹） Crucible crafting (peony) |
| 墨花 Ink Flower | 产出暗影墨水 Yields umbral ink | 坩埚合成，作物式生长 Crucible crafting, grows like a crop |

### 附魔 / Enchantments

八个黑暗附魔**只能通过渗透祭坛施加**（与原作一致，附魔台 / 铁砧均不可用），需解锁对应研究：

The eight dark enchantments are applied **only via the Infusion Altar** (as the original — no enchanting table / anvil path), gated behind their research entries:

| 名字 Name | 作用对象 Applies to | 效果 Effect |
|---|---|---|
| 挥霍 Consuming | 镐 / 铲 Pickaxe / Shovel | 挖掘掉落匹配名单的物品直接销毁 Destroys worthless drops while mining |
| 炽心 Fiery Core | 避役镐 Chameleon pickaxe | 无时运时按概率转化特殊掉落 Special mining results without Fortune |
| 教育 Educational | 武器 Weapons | 击杀经验 = 3 × 基础经验 × 等级 Multiplies kill XP |
| 堕落 Corrupting | 镐 Pickaxe | 挖蕴魔石概率将要素碎片扭曲为七宗罪碎片 Ore fragments morph into sin shards |
| 剥削 Capitalist | 武器 Weapons | 击杀掉落绿宝石 / 绿宝石碎片 Emerald drops from kills |
| 虚空之触 Voidtouched | 避役四件 Chameleon tools | 每 10 tick 自我修复 1 点（+1 扭曲） Self-repair every 10 ticks (+1 warp) |
| 冲击 Impact | 避役镐 / 铲 Chameleon pickaxe / shovel | 3×3 连锁挖掘 3×3 tunnel excavation |
| 暴怒 Wrath | 武器 / 斧 Weapons / Axes | 攻击伤害 +1.25 / 级 +1.25 damage per level |

---

## 测试用的 Forge 版本 / Tested Forge Version

| 项 / Item | 版本 / Version |
|---|---|
| Minecraft | 1.12.2 |
| Forge | 14.23.5.2860 |
| 主模组 / Host mod | FOREVA（Thaumcraft-1.0.0-universal.jar） |
| 前置 / Dependency | Baubles（实测 / tested: BaublesEX-1.12.2-2.3.7）、MixinBooter 12.5 |
| 可选联动 / Optional | Botania r1.10-364.4 |
| Java | **8**（必须 / required） |

---

## 安装方法 / Installation

1. 安装 Minecraft 1.12.2 与对应版本的 Forge（Install Minecraft 1.12.2 and matching Forge）
2. 将 FOREVA（Thaumcraft）、Baubles 和 MixinBooter 的 jar 放入 `mods` 文件夹（Put the FOREVA, Baubles and MixinBooter jars into your `mods` folder）
3. 将本模组的 `ForbiddenMagicReborn-1.1.0.jar` 放入同一 `mods` 文件夹（Drop `ForbiddenMagicReborn-1.1.0.jar` into the same `mods` folder）
4. （可选）安装 Botania 以启用植物魔法联动（Optionally add Botania for the crossover content）
5. 启动游戏，在魔导手册中解锁「禁忌魔法」研究分页（Launch the game and unlock the FORBIDDEN research tab in your thaumonomicon）

---

## 自行构建 / Building from Source

设置 `JAVA_HOME` 指向 JDK 8。首次构建需要网络，Gradle Wrapper 会下载 Gradle 5.6.4、Forge 和编译依赖。

Set `JAVA_HOME` to a JDK 8 installation. The first build downloads Gradle 5.6.4, Forge and the mod dependencies.

```powershell
.\gradlew.bat build
```

```bash
bash build.sh
```

产物 / Output: `build/libs/ForbiddenMagicReborn-1.1.0.jar`。依赖已缓存时可添加 `--offline`。

Use `--offline` for subsequent builds with cached dependencies.

若 JDK 8 访问 GitHub 时出现 TLS 错误，可将 [FOREVA release-20261129-c91e683](https://github.com/0FL01/Thaumcraft-4.2-FOREVA/releases/tag/release-20261129-c91e683) 的 `Thaumcraft-1.0.0-universal.jar` 放入 `libs/` 后重试。
If JDK 8 cannot download the GitHub release, place that jar in `libs/` and rerun the wrapper. SHA-256: `2a59aabbbc75eeac2a8f66aed01283bf0924a00b2637e22600e2f4d30777cd0f`.

---

## 代码语言比例及代码类型 / Language Breakdown

| 语言 / Language | 占比 Share | 类型 Type | 规模 Size |
|---|---|---|---|
| Java | ~91% | 模组逻辑：物品 / 方块 / 附魔 / 研究注册，TileEntity，事件处理器，Botania subtile Mod logic: registration, tile entities, event handlers, Botania subtiles | 70 文件，约 7800 行 70 files, ~7,800 lines |
| JSON | ~9% | 资源描述：物品 / 方块模型、blockstate、mcmod.info Resource descriptors: models, blockstates, mcmod.info | 95 文件，约 780 行 95 files, ~780 lines |
| .lang | 本地化 | 简体中文 / English（US）Localization: zh_CN / en_US | 2 文件，约 590 行 2 files, ~590 lines |
| PNG | 贴图 | 物品、方块、要素、研究图标 Textures: items, blocks, aspects, icons | 109 文件 109 files |

代码风格 / Code style: Java 8，面向 1.12.2 MCP stable_39 映射，服务端逻辑与客户端渲染通过 `@SideOnly` 严格分离（Java 8, targeting 1.12.2 MCP stable_39 mappings, with clean server / client separation via `@SideOnly`）。

---

## 协议相关 / Licensing

- 本项目遵循 **WTFPL**（Do What The Fuck You Want To Public License），与原作 Forbidden Magic 的授权一致（This project is licensed under the **WTFPL**, same as the original Forbidden Magic by SpitefulFox）
- 物品贴图移植自原作 Forbidden Magic 资源（Item textures ported from the original Forbidden Magic assets）
- 运行时依赖 FOREVA（Thaumcraft 4 的 1.12.2 移植）、Baubles、Botania，各自授权适用于对应模组（Runtime dependencies FOREVA, Baubles and Botania retain their own licenses）
- 原作仓库 / Original repo: [SpitefulFox/ForbiddenMagic](https://github.com/SpitefulFox/ForbiddenMagic)

---

## 模组归属与开发者 / Ownership & Developers

- **SpitefulFox** — 原模组 **Forbidden Magic** 的拥有者（Owner of the original **Forbidden Magic**）：[MC百科作者页](https://www.mcmod.cn/author/21674.html)
- **Eternal__love** — 本模组（Forbidden Magic Reborn）的开发者（Developer of this mod, Forbidden Magic Reborn）：[MC百科用户中心](https://center.mcmod.cn/836358/)

本模组允许被任何人搬运至其他平台，如 MC百科、CurseForge、Modrinth 等（This mod may be reposted by anyone to other platforms such as MC百科 / mcmod.cn, CurseForge, Modrinth, etc.）

现已给予授权搬运至 MC百科的账号 ID 为 **836358**，开发者资质邮箱认证 **2330940045@qq.com**（Reposting authorization on MC百科 / mcmod.cn has been granted to account ID **836358**, with developer identity verified via email **2330940045@qq.com**）

---

*禁忌魔法:涅槃重生 / Forbidden Magic Reborn — 禁忌知识的钥匙，交给你了。/ The key to forbidden knowledge is yours.*
