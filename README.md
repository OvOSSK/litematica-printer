# Litematica Printer — Hana

> **Minecraft 1.20.1 Fabric port by OvOSSK.** Updated to [Hana master 585f10a](https://github.com/Yur1Ca/litematica-printer/commit/585f10ad0055490239be60a2e7375285d4606bcf), with bucket placement, sea pickle corrections, mining safeguards and workbench changes.
> See [PORT-NOTICE.txt](PORT-NOTICE.txt) for changes. Original credits and license are below.

**English** | [简体中文](README.zh-CN.md)

[![GitHub release](https://img.shields.io/github/v/release/OvOSSK/litematica-printer?include_prereleases&label=GitHub)](https://github.com/OvOSSK/litematica-printer/releases)
[![License](https://img.shields.io/github/license/OvOSSK/litematica-printer)](LICENSE.md)

Litematica Printer — Hana is a client-side Fabric mod that adds automated schematic building to Litematica. It restores a schematic by placing the correct blocks around the player and also provides filling, fluid removal, mining, bedrock breaking, inventory assistance, and related utilities.

This repository is an independently maintained continuation of earlier Litematica Printer forks, with a rewritten bedrock-breaking workflow, scanner and iterator improvements, and additional building features.

## Download and release channels

- [GitHub Releases](https://github.com/OvOSSK/litematica-printer/releases) provides this port's standalone JAR, sources JAR, complete source/build ZIP and checksums.
- Replace the previous printer with the JAR without `sources` in its name.
- Upstream Modrinth releases belong to the original project, not this port.

## Supported Minecraft versions

- **Minecraft 1.20.1 Fabric**

## Requirements

Required:

- [Fabric Loader](https://fabricmc.net/) 0.16.14+
- [Fabric API](https://modrinth.com/mod/fabric-api) (1.20.1)
- [MaLiLib](https://modrinth.com/mod/malilib) 0.16.3 (tested)
- [Litematica](https://modrinth.com/mod/litematica) 0.15.4

Optional integrations:

- [Tweakeroo](https://modrinth.com/mod/tweakeroo) 0.17.1 (tested)
- [Quick Shulker](https://github.com/MoRanpcy/quickshulker)
- [Neko-Carpet-Addition](https://github.com/OvOSSK/Neko-Carpet-Addition), a server-side Void Warehouse integration backported to 1.20.1 in this fork

This port targets 1.20.1. Later blocks such as crafters and leaf litter are unavailable. Leftover returns protect the selected stack. Switch slots after stopping to return it.

## Quick start

1. Load a schematic in Litematica and gather the materials you need.
2. Press the default shortcut `Z + Y` to open settings. On the **Workbench**, select **Single Mode** and **Printing**.
3. Move close to the schematic and press `Caps Lock` to start. Walk through the build to bring more blocks within reach.
4. Press `Caps Lock` again to stop.

Use the **Workbench** to choose what runs. In **Single Mode**, click a task to switch to it. In **Multi Mode**, toggle each task independently. Use the sidebar to adjust settings for each task. On narrow screens, a drop-down menu replaces the sidebar.

Search by name or pinyin at the top of the screen, or select **All settings** in the lower left. Hover over an option to read its description.

## Features

### Printing and performance

- Player-centered placement ordered by distance.
- Scanner caching and time-budgeted iteration for large schematic areas.
- Packet-based placement for faster operation without client-side ghost blocks.
- Placement progress and missing-material HUDs.
- Server-lag and round-trip-time safeguards for mixed-material printing.
- Safer handling for directional and state-sensitive blocks.
- Before starting or resuming a queued block removal, the printer checks the schematic and the world again. If another player has already fixed the block, the printer cancels that removal.

### Building tools

- Fill within the active schematic or selection area.
- Drain water and lava source blocks.
- Mine blocks within the selected area.
- Use Covering mode to spawn-proof surfaces in the selected area.
- Independent handling of extra blocks and wrong-state blocks.
- Bedrock-breaking mode with an allowlist.
- Waterlogged block placement and ice-breaking water placement.
- Replacement of dead coral in the schematic using live coral.

### Inventory integrations

- Bind **Sync Containers**, select an empty main-hand slot, point at a template chest, barrel, shulker box, hopper, dispenser or dropper, then press the hotkey. Container sync runs independently of the master work switch. It fills the template slots in batches in the background, keeping the world view open. It processes containers of the same type and capacity within the Litematica area selection. Double chests count as one container. Move within normal interaction range of each target.
- Materials come from your inventory and surplus returns there. Missing items or storage space pauses the task. Press the hotkey to retry after resolving it. Press it while running to cancel once the current transfer settles. Main hand, armor, offhand and protected hotbar slots are excluded. Remote retrieval integrations are not required.
- If the server forcibly closes a container during transfer, synchronization waits for a full inventory confirmation before pausing. The server handles the carried stack; vanilla may drop items that cannot fit in your inventory.

- Quick Shulker material retrieval and ordered return.
- Void Warehouse: retrieve missing materials from the server warehouse and optionally include its stock in the material list's available counts. The server needs a matching version of [Neko-Carpet-Addition](https://github.com/OvOSSK/Neko-Carpet-Addition), with both the `voidWarehouse` and `voidWarehouseRestock` Carpet rules enabled.
- Void Warehouse leftovers: restocking hands out whole stacks, so unused remainders are returned to the warehouse in bulk - once printing stops, and while printing whenever 3 or fewer inventory slots are free. Only items the warehouse actually supplied are returned; your own stacks are never touched.
- Void Warehouse direct placement: in survival mode, ordinary block placements prefer stock held by the server warehouse. The server reserves one item for vanilla placement, without sending a stack through your inventory; carried materials remain available. Cancelled or failed attempts normally refund it. If a third-party hook throws after placement starts and the outcome is uncertain, that one item is charged conservatively. Requires a matching Neko-Carpet-Addition server with `voidWarehouse`, `voidWarehouseRestock` and the new `voidWarehouseDirectPlace` rule enabled. The new server rule defaults to `false`.
- With Easy Place enabled, precise warehouse placement uses server-side Servux to preserve supported facing and block-state properties, respecting its Easy Place settings and permissions. Update both the printer and Neko-Carpet-Addition to matching versions with this support (R2), and install Servux on the server; no additional client dependency is needed. Older servers or servers without Servux keep the usual precise placement and restock path. Easy Place can stay enabled throughout.
- Buckets, tools, repeated clicks and specialized block items such as doors, beds and signs keep the usual placement and restock path. Unsupported servers, empty warehouse candidates and rejected direct clicks also fall back to that path. Direct placement uses server-confirmed block updates; material list stock snapshots are never used to authorize consumption. Server rules are renegotiated every 5 seconds.
- Enable `voidWarehouseRestock`, `voidWarehouseDirectPlace`, `voidWarehouseMaterialList` and `voidWarehouseReturn` in the printer settings as needed. All four client options are disabled by default. Direct placement has its own client switch; the separate restock switch controls inventory restocking during fallback.
- Material switching safeguards intended to prevent placement with the previous hotbar item.

The printer also contains special placement logic for many vanilla blocks, including stairs, doors, trapdoors, hoppers, chests, levers, redstone wire, vines, hanging plants, grindstones, and other directional blocks.

## Known unsupported content

Some content cannot currently be printed reliably and may be skipped or placed with an incorrect state:

- Skulls, signs, banners, and other blocks with unusually complex state or data handling.
- Cauldrons containing fluids.
- Entities such as item frames, armor stands, and paintings.
- Non-vanilla content unless it is explicitly supported.

If a vanilla block is placed incorrectly even at a conservative work interval, submit a [block support report](https://github.com/OvOSSK/litematica-printer/issues).

## Troubleshooting

### The printer does not work after being enabled

- Some anti-cheat systems reject the printer's silent rotation or placement interaction.
- A very short work interval can exceed a server's placement-rate limit. Increase the interval or try packet-based printing when the server supports it.
- Account or session state can occasionally interfere with interaction packets. Reconnecting the account or server may help.

### Blocks are placed with the wrong state

- Server anti-cheat or high latency may prevent the simulated rotation from being accepted.
- The work interval may be too short for the server to acknowledge material switching and placement.
- The block may require placement logic that is not implemented yet. Please include its block ID, target state, Minecraft version, printer version, and a reproducible example in the issue.

### Quick Shulker does not work

- The server must support opening shulker boxes from the inventory for the selected integration mode.
- The configured mode must match the mod or server behavior actually available.
- Litematica's `pickBlockableSlots` must contain usable hotbar slots and should not be filled entirely with shulker boxes.

![Recommended pick-block slots](预设位置.png)

### Client debug logging

1. In your launcher's **JVM arguments** for this Minecraft instance, add `-Dprint.debug=true` and restart the game.
2. Reproduce the issue and note what you were doing and the approximate time.
3. Before starting the game again, attach the instance's `logs/latest.log` to your report. Search for `[PrinterDebug] client started` to check that logging was enabled. Other `[PrinterDebug]` entries show why work paused, which source supplied materials, and what happened during placement, mining or container transfers.

Logging is off by default. Repeated events of the same kind are sampled, so a log line can represent one of many placements or tool changes. To turn logging off, remove the argument and restart. If you still use an older debug flag, set `-Dprint.debug=false` and restart to override it.

## Support and contributing

Report port-specific problems to this fork's Issues; the Discussions link below is the upstream community.

- Use [GitHub Discussions](https://github.com/Yur1Ca/litematica-printer/discussions) for installation help, configuration questions, compatibility discussions, and general feedback.
- Use [GitHub Issues](https://github.com/OvOSSK/litematica-printer/issues) only for reproducible bugs, block support problems, and concrete feature requests.
- Search existing Issues and Discussions before opening a new report.
- Keep one independently reproducible problem per Issue and attach `latest.log`, crash reports, screenshots, or short recordings where relevant.

## Building

Use **JDK 17 and Gradle 8.5** (included wrapper), targeting only 1.20.1:

```bash
./gradlew build
```

On Windows use `gradlew.bat build`. Outputs are in `build/libs/`. Full source, resources, tests and build scripts are included. The first build requires access to dependency Maven repositories.

See [validation notes](VALIDATION-2026-12-29.txt) for test coverage. Large builds, remote servers and Servux placement still need broader testing.

## Contributors and acknowledgements

- [@kripypastishka](https://github.com/kripypastishka) improved leaf placement, bucket use, and Nether portal ignition. They also added safeguards against breaking blocks that players have already fixed, optimized the scan retry queue, and completed the Russian translation.
- [bunny_i](https://github.com/bunnyi116) provided extensive support and contributed to the project.

Thanks to the following projects for the foundations and integrations used in this mod.

- [aleksilassila/litematica-printer](https://github.com/aleksilassila/litematica-printer) for the original project.
- [zhaixianyu/litematica-printer](https://github.com/zhaixianyu/litematica-printer) for earlier fixes and features.
- [MoRanpcy/quickshulker](https://github.com/MoRanpcy/quickshulker) for Quick Shulker integration.
- [bunnyi116/fabric-bedrock-miner](https://github.com/bunnyi116/fabric-bedrock-miner) for the bedrock-breaking foundation.

Thank you to everyone who tests the mod, reports issues, contributes code, or supports the project.

## License

This project is licensed under the [GNU Affero General Public License v3.0](LICENSE.md).
