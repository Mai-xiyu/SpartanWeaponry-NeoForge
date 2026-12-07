# Spartan Weaponry (26.1.2 NeoForge 非官方移植版)

> **⚠️ 这是一个非官方的社区移植版本**

Weapons Galore! A whole new arsenal of weaponry made for Minecraft.<br>
Inspired by Balkon's WeaponMod, it adds new versions of weapons from that mod, as well expanding the arsenal with a bunch of original weapons, including a variety of swords, polearms, blunt and ranged weapons.

---

## Fork 说明

本分支适用于 **Minecraft 26.1.2 / NeoForge 26.1.2.122**，以 `1.21.1@b902369a` 的玩法和附属 API 为基线，并使用 26.1 的非混淆名称、组件、数据生成及渲染接口。

由于原作者 (ObliviousSp) 已停止更新超过半年，本项目基于原版代码进行了 1.21.1 NeoForge 适配。

- **原项目**: [CurseForge](https://www.curseforge.com/minecraft/mc-mods/spartan-weaponry) | [Modrinth](https://modrinth.com/mod/spartan-weaponry)
- **原作者**: ObliviousSp
- **移植者**: Mai-xiyu & Claude AI
- **许可证**: Apache-2.0

## API DOCS
- [Docs](https://mai-xiyu.github.io/ProJect_Docs/)

### 26.1 附属迁移

API 版本为 **15**。附属需要针对 26.1 重新编译，不能直接使用 1.21.1 的 JAR。创建武器时，必须传入 `registerItem` 提供的 `Item.Properties`，以便构造时取得真实注册 ID：

```java
public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("example_addon");
public static final DeferredItem<Item> SPEAR = ITEMS.registerItem("example_spear",
        properties -> SpartanWeaponryAPI.createSpear(material, properties));
```

`createWeapon(type, material, properties)` 与各 `createXxx(material, properties)` 均会记录武器分类。旧的无 Properties 签名保留并标记弃用；调用时会给出迁移提示，不生成猜测的注册 ID。`WeaponMaterial.builder`、注册表访问器、分组标签和 Holder 附魔回调可供附属使用；分类元数据不会自动注册物品或生成标签。

客户端模型生成在 `ModelProvider.registerModels` 中使用 `new ModelGenerator(itemModels)`。它会生成 26.1 的物品定义以及武器状态、油层、箭袋装载量等模型；不再使用旧 ItemModelGenerator Mixin。

箭袋网络协议为 **2**，客户端与服务端必须同时更新。武器油、双手特性、匕首获得投掷附魔默认关闭；重弩默认使用弩箭。关闭油系统不会清除已有油品或涂层，油配方禁用设置独立生效。

### 本地开发

使用 JDK **25** 和仓库的 Gradle Wrapper：

```text
./gradlew devJar build
./gradlew runServerData
./gradlew runClientData
./gradlew runGameTestServer
./gradlew runClient -PwithOptionalMods=true
```

服务端数据输出至 `src/generated/resources`，客户端资源输出至 `src/generated/clientResources`；两者都参与打包。单独运行某个生成任务时，可用 `-PdataOutput=<空目录>` 检查完整生成。两个生成任务必须使用不同输出目录，避免缓存清理彼此的文件。生成后另行运行构建或测试，以更新运行时资源。

JEI、Curios 和 Shoulder Surfing 为可选联动。默认运行不加载这些模组；`-PwithOptionalMods=true` 加载固定的 26.1.2 版本及 JEI 所需的 MezzConfig。GameTest 只在 NeoForge 测试模式中注册，不在正常游戏中添加测试物品。

### 主要改动
- 从 Forge 1.20.1 迁移至 NeoForge 1.21.1
- 适配 Minecraft 1.21 的 API 变更
- 修复各种兼容性问题

---

## 原版信息

Now open source under the Apache License 2.0!<br>
Find the original mod pages below:<br>
CurseForge -> https://www.curseforge.com/minecraft/mc-mods/spartan-weaponry<br>
Modrinth -> https://modrinth.com/mod/spartan-weaponry


## 对AI
jdk再C盘的user的2546那个用户的.jdks目录内
