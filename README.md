# Forbidden Magic: Reborn

Thaumcraft 4 附属模组，把 1.7.10 的 Forbidden Magic 的核心机制移植到
Minecraft 1.12.2，宿主为本仓库同目录下的 `Thaumcraft-1.0.0-universal.jar`
（0FL01 的 Thaumcraft 4.2 FOREVA 移植）。

## 前置

| 项 | 版本 |
|---|---|
| Minecraft | 1.12.2 |
| Forge | 14.23.5.2860 |
| Thaumcraft | 1.0.0 (FOREVA, TC 4.2.3.5) |
| Java | **8**（必须） |
| Gradle | 4.10.3 |
| ForgeGradle | 3.0.197 |

## 构建

**只用一条命令：**

```bash
./build.sh
```

已实测通过：`BUILD SUCCESSFUL in 1m 02s`（clean 全量），产物
`build/libs/ForbiddenMagicReborn-1.0.0.jar`（390 KB，221 个条目）。

脚本做四件事：定位自带的 Zulu 8 JDK → 校验它确实是 JDK（存在 `bin/javac.exe`）
→ 命令行传 `-Dorg.gradle.java.home` → 带 `--offline --console=plain` 调 Gradle
4.10.3，最后打印 jar 路径、大小与 sha256。

其它用法：

```bash
./build.sh compileJava     # 只编译，快速验证
./build.sh clean build     # 干净全量
RESET=1 ./build.sh         # 先 --stop 掉旧 daemon，构建卡住时用
```

### 为什么不能直接敲 `gradle`

本机有三处坑，脚本都绕开了：

1. **`~/.gradle/gradle.properties` 曾把 `org.gradle.java.home` 指向
   `Desktop/build-tools/jdk17/...`，该目录早已随项目搬移消失。** 于是每次需要新起
   Gradle 进程的构建（尤其 `--no-daemon`）都会失败并报
   `Could not dispatch a message to the daemon`。该行已注释掉。
   之前 daemon 模式“看起来正常”只是因为它复用了已启动的旧进程，不是它更稳。
2. **`JAVA_HOME` 指向 JRE（`jre1.8.0_511`，没有 javac），PATH 上的 `javac` 是 25。**
   两者都编不了 1.8 源码，所以 JDK 必须在命令行显式指定。
3. **项目路径含中文，而 `gradle.properties` 按 ISO-8859-1 解析**，把 JDK 路径写进去
   会变成 `.../??????/...` 并报 `Java home supplied is invalid`。所以
   `org.gradle.java.home` 只放在脚本的命令行参数里，配置文件里绝不写。

诊断信息被强制成英文（`-Duser.language=en`）：JDK 8 的 javac 在中文 Windows 上
输出 GBK，在 UTF-8 终端里显示为乱码；而 `sun.stdout.encoding` 会被 java 启动器
覆盖，设了无效。代价是报错行里的路径前缀仍会乱码，不影响定位到具体文件。

几点说明：

- **必须用 FG3，不是 FG2.3。** 本机缓存的是 `ForgeGradle:3.0.197`，
  1.12.2 的 userdev 产物也落在 FG3 的 `minecraft_user_repo` 结构里。
  FG2.3 需要另外下载插件和整套 2.3 缓存。
- **必须加 `--offline`。** FG3 的 `MCPRepo.findVersion()` 会去远程校验
  etag，本机到 `libraries.minecraft.net` 不通会直接超时失败；加 `--offline`
  后它改用 `~/.gradle/caches/forge_gradle` 里的本地文件。
- **`fg.deobf(files(...))` 会告警 `Cannot deobfuscate ... using obfuscated
  version!`，可以忽略。** FOREVA 的 `thaumcraft.api.*` 方法名本身就是原始名
  （它是 clean-room 重写，不是反编译改名），所以不需要重映射也能编译。
  只有它内部调用 MC 的部分是 SRG 名，而我的代码不直接引用那些。
- 构建目标用 2860 而非 2847，因为本机缓存里只有 2860。两者都是 1.12.2，
  对模组无行为差异。

产物已做 reobf：反编译 `DarkAspects.class` 可见 `func_190926_b`
（`ItemStack.isEmpty` 的 SRG 名），class 主版本 52（Java 8），可直接放入
`mods/`。

## 已实现

**要素（7 个）** — 通过 `Aspect` 的公开构造器注册，配色与组成对齐原模组：

| tag | 名称 | 组成 | 色值 |
|---|---|---|---|
| `infernus` | 下界 | Ignis + Praecantatio | `0xFF0000` |
| `ira` | 暴怒 | Telum + Ignis | `0x870404` |
| `invidia` | 妒忌 | Sensus + Fames | `0x00BA00` |
| `superbia` | 傲慢 | Volatus + Vacuos | `0x9639FF` |
| `gula` | 饕餮 | Fames + Vacuos | `0xD59C46` |
| `desidia` | 怠惰 | Vinculum + Spiritus | `0x6E6E6E` |
| `luxuria` | 欲望 | Corpus + Fames | `0xFFC1CE` |

**物品** — 名称与 MC百科条目一致

- 罪孽碎片 `deadly_shard`，7 个 meta：暴怒/妒忌/腐化/傲慢/欲望/怠惰/贪婪
- 饕餮碎片 `gluttony_shard`
- 资源 `resource`：绿宝石碎片 / 暗影墨水 / 腐血碎片
- 杖柄 `wand_core`：腐化杖柄 / 炼狱杖柄 / 渎神杖柄
- 留影水晶 `mob_crystal`：空白（meta 0）+ 已烙印（meta 1），物种存在 NBT 里。
  **沿用原模组机制**：手持妖魔之叉（主手或副手）击杀受支持的生物，背包（快捷栏优先）
  第一个空白水晶会变成该生物的水晶；右键空白水晶没有任何效果。
  受支持物种固定为 42 种 —— 原版 24 种 + 神秘时代 18 种（详见 `MobSpecies`），
  岩精只接受强盗职业（`getPechType()==0`），法师与猎手被排除；
  boss（凋零、末影龙、`thaumcraft:TaintacleGiant`、`EntityThaumcraftBoss` 子类）
  永不接受。`config/forbiddenmagicreborn.cfg` 的 `crystals.allowAllMobs`
  默认 false，改为 true 后接受所有模组的非 boss 生物（原作者警告可能损坏区块或存档）
- 材料：腐化果实（腐化树叶 1/20 掉落）、六重煤炭（腐化木头烧制，燃烧时间 1-2400 tick 随机）
- 工具：净化铲（挖腐化方块同速、4.53% 掉腐化碎片、右键净化 11x9x11 的咒波粘浆/瓦斯，上限 15 耐久）、
  畸变镐（硬度反转：黑曜石类硬块快、泥土石头慢，基岩类仍挖不动）、
  避役镐/铲/斧/剑（潜行右击轮换三个独立镜像：附魔表存 `ench`、当前镜像的存进 `enchantsN`，
  名称同理存 `display.NameN`；代价 5 耐久 + `thaumcraft:wandfail` 音效；
  宝石颜色随 `phase` 切换——按原作者仓库的双层渲染移植：底层 `chameleon*` 原版
  绿色贴图 + 上层灰度 `eye*` 眼睛贴图，客户端 `IItemColor` 按 NBT phase 染成
  红 0x980000 / 蓝 0x0010CC / 黄 0xE5DA00（与 1.7.10 的 getColorFromItemStack 一致）、
  啄颅斧（实为剑：可格挡、吃剑附魔、不加速破坏；击杀掉头颅，凋灵骷髅 25.6%）、
  妖魔之叉、马鞭（坐骑 8 秒速度 II、玩家 3 秒速度 II+急迫 II、攻击 +4）、
  水晶笔与墨（100 点墨，耗尽后带附魔光效，右击换取各要素 1-4 点研究点并变回普通笔与墨）、
  元始笔与墨（耐久锁 0，永不耗尽；元始珍珠作催化剂，合成后回到工作台）
  两者都能像普通笔与墨那样把相邻两个台桌变成研究台（直接调用 `ItemInkwell#onItemUseFirst`）
- 饰品：
  - 滋养指环（`ring_nutrition`，戒指槽）：每次进食额外 +1 饥饿，与食物种类无关；
    3% 几率获得 5 秒反胃；佩戴时下界掉饕餮碎片的几率从 20% 提到 40%
  - 苦痛项圈（`collar_pain`，护符槽）：继承神秘时代的魔力存储护身符，每个要素可存 250 vis；
    每点伤害转化 2 vis（`/kill`、`/suicide` 的虚空伤害会一次填满）；每 20 tick 把魔力
    优先灌进背包里的法杖/权杖/手杖

**方块**
- 暴怒之笼 `wrath_cage`：**注魔**获得。放入怪物留影水晶后每 **3 秒（60 tick）** 一轮、
  每轮 2-3 只生成，附近同类超过 12 只时停手；被打碎时掉出水晶。
  - **生成前置**：以笼子为中心的 3×3、从笼子层到上方两层（共 27 格）必须保持空旷，
    只放行红石元件（拉杆、按钮、红石线、红石火把、中继器/比较器）。不再要求脚下有地面。
  - **要素燃料**：每个物种有三种可选要素（主要素 + 暴怒 Ira + 怠惰 Desidia），
    **任意一种**即可驱动，不需要凑齐；羊是例外，它同时接受布匹与野兽，共 4 个候选。
    手持妖魔之叉右击笼子循环切换，切换结果会以动作栏提示显示；每生成 1 只消耗
    `blocks.wrathCageEssentiaPerSpawn`（默认 1）点。
  - **供料**：优先直接吸取笼子正下方的 `IAspectContainer`（源质罐无需接管道），
    否则向六个邻面的 `IEssentiaTransport` 抽取。缺料时每 10 秒向 8 格内玩家提示一次。
  - **红石**：由 `blocks.wrathCageRedstoneMode` 控制 —— `0` 忽略红石（默认，放上水晶和要素就跑）、
    `1` 需要红石信号才工作、`2` 红石信号暂停（原版刷怪笼风格）。之前默认是 `2`，插个拉杆
    打开反而停工，正是"没反应"的元凶。
  - 要素对照：布匹=蜘蛛/羊，下界=恶魂，贪婪=村民/僵尸猪人/岩精强盗/蠹虫，
    腐化=全部腐化生物与神秘史莱姆，火=烈焰人/爬行者/岩浆怪/九狱炎蝠，飞行=蝙蝠/鸡，
    异域=末影人/邪术守卫/邪术爪牙/血腥教徒/血腥骑士/行尸走肉，野兽=猪/牛/马/豹猫/狼/羊，
    粘液=史莱姆，魔法=女巫，死亡=骷髅，感知=鱿鱼，剧毒=洞穴蜘蛛，植物=哞菇，
    灵气=精灵，肉体=僵尸，思维=红眼僵尸/红眼僵尸巨人
- 奥法蛋糕 `arcane_cake`：12 片，每片回复 1 格饥饿（`addStats(2, 1.0F)`）。
  被咬后每 20 tick 自动补回 1 片——用 `world.scheduleUpdate` 链式调度，补满即停，
  没人动过的蛋糕不跑刻；**最后一片永远吃不到**，所以只要不破坏就能一直吃。
  挖掘、精准采集都不掉落（`quantityDropped` 0 + `canSilkHarvest` false），
  只能用方块替换类手段（神秘时代的法杖核心：更替）或搬方块工具移走；
  12 个状态按原版 7 段蛋糕外形映射（`arcane_cake_slice1..6`）
- 下界之星方块 `star_block`：9 颗下界之星压缩而成，可反向分解回 9 颗；
  覆写 `Block#isBeaconBase` 返回 true，可当信标基座（原版信标只认铁/金/钻石/绿宝石块，
  不覆写这个方法就会判定失败）
- 腐化木头 / 腐化木板：材质为 `WOOD`，而神秘时代的腐化纤维只转化
  草/土/沙/黏土等土壤材质（`BlockTaintFibres.isTaintSoilTarget`），所以用它盖的东西
  不会被腐化纤维吞掉，可以当阻隔墙用
- 腐化树苗 / 腐化石头 / 腐化石砖（树苗会长出歪斜的腐化树）
- 腐化树叶：固定为**不衰减**状态（`decayable=false`，旧存档的四种 meta 全部收敛到这一态），
  破坏音效在 postInit 时直接复制 `ConfigBlocks.blockFluxGoo` 的 `SoundType`（咒波黏浆）；
  1/20 掉腐化果实、1/40 掉腐化树苗；**剪刀不保底掉树叶**（`isShearable` 返回 false），
  用剪刀破坏只走同样的概率掉落
- 腐化果实：4 点饥饿 / 6 点饱和（`ItemFood(4, 0.75F)`），附赠 30 秒饥饿、30 秒腐毒、
  1 点永久扭曲，40% 概率再送 30 秒秘学腐化
- 六重煤炭 `taint_coal`：腐化木头烧炼得到；也可用 7 个腐化木头 + 任意煤炭/木炭合成 7 个
  （原作还要一颗贤者之石，本整合包没有等价交换，故省略该催化剂）；作燃料时每次
  随机 1–2400 tick（`FuelHandler`）
- 绿宝石碎片 `resource:0`：1 颗绿宝石 ⇄ 9 个碎片；蠹虫必掉 1 个，带抢夺的武器击杀敌对生物
  按每级 8% 掉（原作绑定的是"剥削"附魔，本移植没有附魔系统，用抢夺代替）
- 腐血碎片 `resource:2`：击杀**带虚弱 III** 的腐化生物掉落（判定实体注册名或类名含 taint）
- 暗影玫瑰丛 `rose_bush`：两格高，仅下半掉落；随机刻会在 5×5 范围内缓慢播撒暗影玫瑰，
  不需要骨粉；**对它使用骨粉**会立刻在周围催生 1–3 朵暗影玫瑰
- 暗影玫瑰 `ink_flower`：单格花，1 朵可研磨成 2 份暗影墨水；自身也会缓慢向外扩散
- 暗影墨水 `resource:1`：注册为 `ore:dyeBlack`，可替代墨囊与各模组黑色染料；
  要素标记为 `Tenebrae`（`Aspect.DARKNESS`）1 点，**不含** `Sensus`，可作黑暗源质来源

**杖柄与核心行为**
- 炼狱杖柄：每 100 tick 自充能，下界补满五种源质要素，任意维度补火焰；持有者免疫燃烧与凋零
- 腐化杖柄：站在 taint 生物群系时缓慢积累混沌要素
- 渎神杖柄：25000 vis 契约，每秒补足缺口；每补 1 点有 1/2500 概率换来 1 点永久扭曲
- 法杖核心:闪烁：看向方块后传送到该方块表面，消耗 3 熵 vis（`wands.blinkRange`
  默认 128 格，与 1.7.10 源码一致；百科写的 50 不采用）；视线射线在第一个方块处
  停下，不会穿墙，落点需要两格空间
  - **升级（核心镶饰台，5 级槽位）**：1 级只给朴素；2 级给地狱火 / 尘嚣 / 朴素；
    3–5 级按已选升级分化——带地狱火时给潜能 / 朴素 / 增广，带尘嚣时给朴素 / 增广，
    都没有则只给朴素
  - **地狱火**：落点 `3 + 1.5×增广` 格内生物受 `3 + 3×潜能` 火焰伤害并被点燃，
    额外消耗 1 点火 vis
  - **尘嚣**：落点同范围内的敌对生物被送回施法者原来的位置，额外消耗 1 点秩序 vis
  - **朴素**：由杖本体结算，每级把消耗系数降低 0.1（`getConsumptionModifier`），
    百科写的“每级 20%”与原版实现不符，原版同样走这套 10%

**创造栏** — 两个：`禁忌魔法：重生`（图标为暴怒之笼，全部非水晶物品）、
`留影水晶`（图标为已烙印的留影水晶，只放水晶；第一格是空白水晶，之后按
原模组列表顺序排列 42 种受支持生物）。列表在 `ItemMobCrystal#getSubItems`
里展开，物种表由 `MobSpecies` 缓存，postInit 时重建一次。

**附魔** — 八个黑暗附魔（`enchants/`），数值与冲突规则逐条对齐原作者 `enchantments/` 包。
与原作一致：附魔台/铁砧一律不可用（`canApplyAtEnchantingTable` 固定返回 false），
唯一获取途径是**渗透祭坛**（把要附魔的物品放上渗透矩阵，基座空置即可，反复渗透逐级提升）。
各附魔每次渗透消耗的要素逐条抄自原作者向 Thaumic Tinkerer 注册的成本表（`DarkEnchantments#hex`）：

| 附魔 | 等级 | 每次渗透要素成本 | 作用对象 | 效果 | 冲突 |
|---|---|---|---|---|---|
| 挥霍 Consuming | 1 | 腐化 10 | 镐/铲 | 挖掘掉落匹配 `enchantments.garbageBlocks` ore dict 名单（默认 dirt;sand;gravel;cobblestone;netherrack）的物品直接销毁 | 精准采集 |
| 炽心 Fiery Core | 4 | 火 5 + 地 5 + 秩序 5 | 避役镐 | 手持无时运时，掉落按 20%+7.5%/级 转化为 `Utils.findSpecialMiningResult` 的特殊产物 | 与时运互斥 |
| 教育 Educational | 5 | 气 10 + 火 10 + 水 10 + 地 10 + 秩序 15 + 腐化 15 | 武器 | 击杀经验 = 3 × 基础经验 × 等级（原作公式，非百科固定值表）；无抢夺时生效 | 与抢夺/剥削互斥 |
| 堕落 Corrupting | 1 | 腐化 20 + 火 15 + 地 10 | 镐 | 挖蕴魔石（`blockCustomOre`）1/3 概率，每颗要素碎片变成随机七宗罪碎片 | — |
| 剥削 Capitalist | 1 | 腐化 50 + 地 30 + 秩序 20 | 武器 | 击杀村民掉绿宝石；击杀敌对生物 3/35 掉绿宝石碎片；目标带抢夺时不触发 | 与抢夺/教育互斥 |
| 虚空之触 Voidtouched | 1 | 腐化 70 | 避役四件 | 每 10 tick 修 1 点耐久；持有时扭曲 +1（`IWarpingGear.getWarp`） | 与耐久不冲突 |
| 冲击 Impact | 1 | 腐化 30 + 地 30 | 避役镐/铲 | 破坏时以打击面为准挖 3×3 同类可挖方块，每格扣 1 耐久 | — |
| 暴怒 Wrath | 5 | 腐化 6 + 火 6 | 武器/斧 | 攻击伤害 +1.25/级 | 与锋利/亡灵杀手/节肢杀手共存 |

**魔导透镜扫描** — 要素表逐条抄自原作者 `DarkAspects`，只注册原作者定义过的：

- 可扫描：七宗罪碎片 ×7（下界 1 + 对应罪孽 2 + 晶体 1，腐化碎片是 腐化 3 + 晶体 1）、
  饕餮碎片（下界 1 + 饕餮 2 + 晶体 1）、绿宝石碎片（晶体 1）、暗影墨水（黑暗 1）、
  腐化果实（腐化 2 + 毒素 1）、六重煤炭（腐化 2 + 混沌 2）、马鞭（树木 2 + 布 2 + 野兽 1 +
  武器 1 + 淫欲 1）、腐化树叶（腐化 1 + 植物 1）、腐化木头（腐化 1 + 树木 3）、
  腐化木板（树木 1）、腐化石砖（大地 1，对应原作腐化石 meta1）、暗影玫瑰
  （植物 1 + 生命 1 + 感官 1 + 黑暗 1）
- 不可扫描（原作者未给要素，与原版行为一致）：全部工具与武器（净化铲、畸变镐、
  避役四件、啄颅斧、妖魔之叉、水晶/元始笔与墨）、饰品（滋养指环、苦痛项圈）、
  留影水晶、闪烁核心、杖柄，以及暴怒之笼、奥法蛋糕、下界之星块、腐化树苗/石头、
  暗影玫瑰丛、腐血碎片

**研究** — 新增 `FORBIDDEN`（伪经）分类，6 个条目，坐标沿用原模组

**配方** — 坩埚、注魔、奥术合成、原版合成共计 25 条

**掉落** — 按原模组规则逐项实现（不再是"下界怪物随机掉任意碎片"）：

| 碎片 | 获取途径 |
|---|---|
| 暴怒 | 玩家击杀下界敌对生物；攻击力 / 锋利 / 亡灵杀手提高几率 |
| 妒忌 | 玩家击杀僵尸猪人 |
| 傲慢 | 下界有 BOSS 死亡（必掉） |
| 怠惰 | 下界敌对生物被玩家以外的方式杀死（摔死等） |
| 贪婪 | 抢夺武器击杀下界敌对生物，或时运镐挖下界石英 |
| 饕餮 | 下界吃饱（饥饿值满）后再进食；碎片本身可食用，恢复 1 点饥饿 |
| 欲望 | 下界用马鞭抽打生物（每次抽打判定，不必杀死） |
| 腐化 | 净化铲挖掘腐化泥土 / 腐化草丛等腐化方块 |

`drops.shardDropRate` 现在只作为总开关（0 = 全部关闭）。

## 未实现

对照原模组 76 个物品/方块、10 个附魔，以下部分未包含：

- 10 个附魔（Consuming / Educational / Wrath / Greedy / Corrupting / Cluster / Impact / Voidtouched 等）
- 法杖帽（DarkWandCap 系列）
- 血腥笔与墨、绑定笔与墨（Blood Magic 联动）
- 水晶笔与墨的"占卜"变体、留影水晶工具组
- 跨模组联动（Botania / Blood Magic / AM2 / 暮色森林 / Psi）
- 村民异端职业、血魔法仪式「理智之辩」

原因见下节。

## 实现约束（重要）

1. **FOREVA 的 API 面比 TC4 窄。** `thaumcraft.api` 只暴露了 `ItemsTC`
   （amber/brain/chunks/ingots/nuggets/plate/primordialPearl/voidSeed 等）和
   `BlocksTC`（植物与晶体），没有工作台、奥术工作台、注魔祭坛、银木法杖核心。
   因此配方只能用原版材料 + 自身物品，不能引用 TC 的方块做催化剂。
2. **`ItemWandCasting` 是 static API，不是实例方法。** 原模组写的
   `((ItemWandCasting)stack.getItem()).getVis(...)` 在 FOREVA 中不存在；
   FOREVA 提供的是 `ItemWandCasting.getVis(stack, aspect)` /
   `setVis(stack, aspect, amount)` / `getMaxVis(stack)`，单位是 centivis（1 vis = 100）。
3. **刷怪笼没有复用 `MobSpawnerBaseLogic`。** 那个类要求配套 TESR 与包同步，
   对一个附属模组来说成本过高，这里用普通 `TileEntity + ITickable` 直接
   `world.spawnEntity`。

## 目录

```
src/main/java/com/reborn/forbidden/
  ForbiddenReborn.java      @Mod 入口，注册顺序：aspects → rods → tags/recipes → research
  Config.java               配置项
  DarkAspects.java          七宗罪要素 + 原版对象要素挂载
  registry/                 ModItems / ModBlocks / ModWands / ModCreativeTab / MobSpecies
  items/                    ItemVariants / ItemShard / ItemMobCrystal
  blocks/                   BlockWrathCage
  tiles/                    TileWrathCage（生成逻辑）
  wands/                    InfernalWandUpdate / TaintedWandUpdate
  research/                 ModResearch
  recipes/                  ModRecipes
  handler/                  MobDropHandler / ImprintHandler（妖魔之叉击杀烙印）
  client/                   ModelBakery（meta 物品模型绑定）
tools/gen_assets.py         模型 JSON 与占位贴图生成脚本
```

## 协议

WTFPL v2，与原模组一致。原始概念与设计归 SpitefulFox，Thaumcraft 归 Azanor。

**贴图直接复用原模组**（`SpitefulFox/ForbiddenMagic` 的
`assets/forbidden/textures/**`，WTFPL 允许任意复制与再分发），命名映射到本模组
的资源路径。其中 4 张在原模组中是 1.7.10 的竖向动画条
（wrath/pride/taint 碎片、tainted_blood_shard），已裁为第一帧 16x16 以适配
1.12.2 的物品模型管线。

Java 代码全部重写，未复制原模组任何 `.java` 文件。
