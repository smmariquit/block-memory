# BlockMemory

When you mine a diamond block you named at an anvil, you get the named block back. BlockMemory keeps the item's lore and enchantments too. Plugins can store data on the item without losing it on placement.

## Installation

BlockMemory targets Paper 1.21.4 and Java 21. Download `BlockMemory-1.0.0.jar` from [GitHub Releases](https://github.com/smmariquit/block-memory/releases). Place the jar in `plugins/` and restart the server. There's no configuration.

## Which blocks work?

BlockMemory tracks a single block when Paper considers its material occluding. It skips block entities such as chests and shulker boxes. It also skips items with stored block state and placements that change multiple blocks.

The player must get one plain item of the same material from the break. Mining stone without Silk Touch gives you cobblestone. Breaking a block in Creative gives you nothing. If another plugin suppresses the drop or supplies its own custom item, BlockMemory leaves that result alone.

Fire and explosions follow vanilla rules. They don't restore the saved item. Pistons can't move tracked blocks. BlockMemory also prevents entities from changing them.

BlockMemory stores each saved item in the chunk at the block's coordinates. World editors and other plugins can replace blocks without firing placement or break events. If that happens, the saved data may no longer match the world.

## Building

Run `./gradlew clean build` with JDK 21. Gradle writes the plugin to `build/libs/BlockMemory-1.0.0.jar`.

If you [report a bug](https://github.com/smmariquit/block-memory/issues), include the Paper build and your steps. Mention the tool you used and what dropped.
