# Litematica Printer — Hana

> **Minecraft 1.20.1 Fabric 移植版，由 OvOSSK 维护。** 本版跟进 [Hana 主分支 585f10a](https://github.com/Yur1Ca/litematica-printer/commit/585f10ad0055490239be60a2e7375285d4606bcf)，更新了水桶放置、海泡菜数量纠正、误挖保护和工作台。
> 原作者及许可见文末，修改记录见 [PORT-NOTICE.txt](PORT-NOTICE.txt)。

[English](README.md) | **简体中文**

[![GitHub release](https://img.shields.io/github/v/release/OvOSSK/litematica-printer?include_prereleases&label=GitHub)](https://github.com/OvOSSK/litematica-printer/releases)
[![License](https://img.shields.io/github/license/OvOSSK/litematica-printer)](LICENSE.md)

Litematica Printer — Hana 是一个客户端 Fabric 模组，为 Litematica 添加自动还原投影的能力。它会在玩家周围自动放置正确的方块，并提供填充、排流体、挖掘、破基岩、物品管理等辅助功能。

这是在多个 Litematica Printer 分支基础上继续维护的独立版本，包含重写的破基岩流程、扫描器与迭代器优化，以及更多建造功能。

## 下载与发布通道

- [GitHub Releases](https://github.com/OvOSSK/litematica-printer/releases) 提供本移植版独立 JAR、源码 JAR、完整源码与构建脚本 ZIP、校验文件。
- 安装不带 `sources` 的 JAR，不提供多版本 Wrapper。
- 上游 Modrinth 页面属于原项目发布渠道，不是本移植版。

## 支持的 Minecraft 版本

- **Minecraft 1.20.1 Fabric**

## 前置模组

必需：

- [Fabric Loader](https://fabricmc.net/) 0.16.14+
- [Fabric API](https://modrinth.com/mod/fabric-api) (1.20.1)
- [MaLiLib](https://modrinth.com/mod/malilib) 0.16.3（实测）
- [Litematica](https://modrinth.com/mod/litematica) 0.15.4

可选联动：

- [Tweakeroo](https://modrinth.com/mod/tweakeroo) 0.17.1（实测）
- [Quick Shulker](https://github.com/MoRanpcy/quickshulker)
- [Neko-Carpet-Addition](https://github.com/OvOSSK/Neko-Carpet-Addition)，服务端虚空仓库联动，本移植版已回移至 1.20.1

本版只支持 1.20.1。合成器、落叶堆等高版本方块不适用。余料回仓时会保留主手材料，收工后切换一下快捷栏即可。

## 快速上手

1. 用 Litematica 加载投影，准备好所需材料。
2. 按默认快捷键 `Z + Y` 打开设置，在「工作台」选择「单模式」和「打印」。
3. 靠近投影，按 `Caps Lock` 开启工作总开关。沿投影移动，打印机会自动放置范围内的方块。
4. 再按一次 `Caps Lock` 停止作业。

**工作台**用于切换作业模式。单模式下点击按钮即可切换任务，多模式下可以分别开启或关闭各项任务。左侧分类用于查看和调整对应功能的设置，窗口较窄时可通过下拉菜单切换分类。

查找具体选项时，可以在顶部搜索框输入名称或拼音，也可以点击左下角的「完整配置列表」。将鼠标悬停在选项上可查看说明。

## 功能

### 打印与性能

- 以玩家为中心、按距离排序执行放置。
- 面向大选区的扫描缓存与时间预算迭代。
- 数据包放置模式，降低幽灵方块并提高效率。
- 打印进度 HUD 与缺少材料 HUD。
- 服务器卡顿防护与方块同步，减少混合材料打印错位。
- 对方向和状态敏感方块提供更安全的放置处理。
- 打印机在开始或继续拆除错误方块前会重新核对投影和现场。如果其他玩家已经修正了目标，打印机会取消该次拆除。

### 建造工具

- 在活动投影或选区内填充。
- 自动移除水源和岩浆源。
- 在选区内自动挖掘。
- 使用铺盖模式在选区内铺设防刷怪方块。
- 分别控制多余方块和错误状态方块的处理。
- 带白名单的独立破基岩模式。
- 含水方块放置和破冰放水。水桶和熔岩桶打印默认关闭。水桶打印与破冰放水同时开启时，背包有水桶就优先用水桶。
- 使用活珊瑚替换投影中的死珊瑚。

### 物品联动

- 在热键设置中绑定“同步容器”，主手选空槽，指向模板箱子、木桶、潜影盒、漏斗、发射器或投掷器后按下热键。容器同步独立于工作总开关，在后台分批按模板槽位整理 Litematica 区域选区内同类型、同容量的其他容器，双箱按一个整体处理。需要走到目标容器的正常交互范围内。
- 同步使用背包材料，多余物品回收到背包。缺料或空间不足时暂停，处理后按热键重试。运行时再按一次热键可取消，当前搬运会先安全收尾。主手、护甲、副手及受保护的快捷栏不参与搬运，不依赖远程取物联动。
- 搬运中被服务器强制关箱时，会等待完整库存确认后暂停。鼠标物品由服务器处理，背包放不下时原版可能产生掉落物。

- Quick Shulker 自动取料与有序存回。
- 虚空仓库：缺料时从服务端仓库补货，并可将仓库库存计入材料列表的“已有数量”。需要服务端安装对应版本的 [Neko-Carpet-Addition](https://github.com/OvOSSK/Neko-Carpet-Addition)，同时开启 `voidWarehouse` 和 `voidWarehouseRestock` 两条 Carpet 规则。
- 虚空仓库余料返还：补货发的是整组材料，用不完的零头会整批退回仓库 —— 收工时退一次，打印途中空槽只剩 3 个或更少时也会退。只退仓库确实给过的那部分，玩家自己的存量一格不动。
- 虚空仓库直接放置：生存模式下，普通方块优先使用服务端仓库库存；服务端预扣一件材料并按原版流程放置，不用先向背包补一组，也不用预留背包空槽，玩家背包里已有的材料会保留。正常取消或放置失败会退料；进入放置后若第三方钩子抛异常、结果不明，会保守结算这一件材料。需要服务端安装配套的 Neko-Carpet-Addition，并同时开启 `voidWarehouse`、`voidWarehouseRestock` 和新增的 `voidWarehouseDirectPlace` 规则；新增服务端规则默认 `false`。
- 开启轻松放置协议时，精确仓库直放借助服务端 Servux 保留其支持的朝向与方块状态，并遵守 Servux 的轻松放置设置和玩家权限。打印机与 Neko-Carpet-Addition 均须更新到支持此功能的配套版本（R2），服务端安装 Servux 即可，客户端不需要增加依赖。旧服务端或未安装 Servux 时继续使用原有精确放置与补货流程，轻松放置协议可以一直保持开启。
- 桶、工具、重复点击，以及门、床、告示牌等特殊方块物品继续走原有放置与补货流程；服务端不支持、仓库候选材料已空或直接点击被拒绝时也会回退。直接放置以服务端方块更新确认结果，材料列表的库存快照不会作为扣料依据；每 5 秒重新协商服务端规则，中途开启可自动恢复。
- 在打印机设置中按需开启“虚空仓库补货”“虚空仓库直接放置”“材料列表计入虚空仓库库存”“余料退回虚空仓库”，四项客户端选项均默认关闭。直接放置有独立的客户端开关，回退流程是否向背包补货仍由“虚空仓库补货”控制。
- 切换材料时锁定放置，尽量避免使用上一个快捷栏物品错放。

打印机还包含大量原版方块的专用放置逻辑，包括楼梯、门、活版门、漏斗、箱子、拉杆、红石粉、藤蔓、垂落植物、砂轮和多种方向方块。

## 暂不完整支持的内容

以下内容可能会被跳过，或者无法可靠还原状态：

- 头颅、告示牌、旗帜以及其他具有复杂状态或数据的方块。
- 装有液体的炼药锅。
- 物品展示框、盔甲架、画等实体。
- 未明确适配的非原版内容。

如果原版方块在较保守的工作间隔下仍然放置错误，请提交[方块支持报告](https://github.com/OvOSSK/litematica-printer/issues)。

## 常见问题

### 开启打印机后没有工作

- 部分反作弊会拦截打印机的静默转向或放置交互。
- 工作间隔过短可能超过服务器放置速率限制。请提高间隔，或者在服务器支持时尝试数据包打印。
- 登录状态或会话异常偶尔会影响交互数据包，可以尝试重新登录账号或服务器。

### 放置出的方块状态错误

- 服务器反作弊或高延迟可能导致模拟朝向未被接受。
- 工作间隔过短时，服务器可能来不及确认材料切换和放置。
- 方块可能尚未实现对应放置规则。提交 Issue 时请提供方块 ID、目标状态、Minecraft 版本、打印机版本和稳定复现步骤。

### 快捷潜影盒无法使用

- 服务器需要支持所选模式对应的背包内潜影盒打开方式。
- 打印机设置中的模式必须与实际安装的模组或服务器功能一致。
- Litematica 的 `pickBlockableSlots` 必须包含可用快捷栏槽位，且不应全部放置潜影盒。

![推荐的快捷选择栏位](预设位置.png)

### 客户端调试日志

1. 在启动器里找到当前实例的 **JVM 参数**，添加 `-Dprint.debug=true`，然后重启游戏。
2. 复现问题，记下当时的操作和大致时间。
3. 在下次启动游戏前，把当前实例的 `logs/latest.log` 附到反馈中。搜索 `[PrinterDebug] client started` 可以确认调试已开启。其他带 `[PrinterDebug]` 的记录可以查到工作暂停的原因、材料取自哪里，以及放置、挖掘或容器搬运的结果。

调试日志默认关闭。同类高频事件会抽样记录，连续放很多方块或多次切换工具时，可能只看到其中一次。排查完后移除参数并重启即可关闭。如果还保留着旧的调试参数，改用 `-Dprint.debug=false` 并重启即可统一关闭。

## 反馈与交流

移植问题请向本 fork 的 Issues 反馈；以下 Discussions 与 QQ 群为上游社区。

- 安装帮助、配置问题、兼容性讨论和一般交流请使用 [GitHub Discussions](https://github.com/Yur1Ca/litematica-printer/discussions)。
- 可稳定复现的 Bug、方块支持问题和明确的功能建议请使用 [GitHub Issues](https://github.com/OvOSSK/litematica-printer/issues)。
- 提交前请搜索已有 Issues 和 Discussions。
- 每个 Issue 只提交一个可以独立复现的问题，并按情况附上 `latest.log`、崩溃报告、截图或短视频。

### 上游 QQ 群

不方便使用 GitHub 的中文用户，可以[点击这里加入 QQ 群](https://qm.qq.com/q/L8wglHf3GI)进行交流、反馈和获取帮助。

## 编译

使用 **JDK 17、Gradle 8.5**（wrapper 已固定），仅构建 1.20.1：

```bash
./gradlew build
```

Windows 使用 `gradlew.bat build`。产物位于 `build/libs/`；源码、资源、测试和构建脚本完整保存在本仓库。首次构建需要访问依赖 Maven 仓库。

本次测试见[验证记录](VALIDATION-2026-12-29.txt)。大型投影、多人服和 Servux 精确放置还没测全。

## 贡献者与致谢

- [@kripypastishka](https://github.com/kripypastishka) 改进了树叶放置、水桶使用和下界传送门点火逻辑，还为打印机添加了误挖保护，优化了扫描重试队列，并补全了俄语翻译。
- [bunny_i](https://github.com/bunnyi116) 为项目提供了广泛的支持和贡献。

感谢以下项目为本模组提供的基础和联动支持。

- [aleksilassila/litematica-printer](https://github.com/aleksilassila/litematica-printer)：原始项目。
- [zhaixianyu/litematica-printer](https://github.com/zhaixianyu/litematica-printer)：早期修复与功能改进。
- [MoRanpcy/quickshulker](https://github.com/MoRanpcy/quickshulker)：Quick Shulker 联动支持。
- [bunnyi116/fabric-bedrock-miner](https://github.com/bunnyi116/fabric-bedrock-miner)：破基岩功能基础。

也感谢所有参与测试、反馈问题、贡献代码和支持项目的朋友。

## 许可证

本项目使用 [GNU Affero General Public License v3.0](LICENSE.md) 许可证。
